import {
    DisconnectReason,
    fetchLatestBaileysVersion,
    makeWASocket,
    migrateAuthState,
    useMultiFileAuthState,
    useSqliteAuthState,
    type WASocket,
} from "@whiskeysockets/baileys";
import pino from "pino";
import qrcode from "qrcode-terminal";
import {existsSync, mkdirSync, rmSync} from "node:fs";
import {readFile} from "node:fs/promises";
import {dirname} from "node:path";
import {reportError, serverInfo} from "@agendafacil/core";

const AUTH_DATABASE_PATH = "./data/session.sqlite";
const ALLOWED_USERS_PATH = "./data/allowed-users.txt";
const ALLOWED_GROUPS_PATH = "./data/allowed-groups.txt";
const LEGACY_AUTH_DIRECTORY = "./session";

const RECENT_HISTORY_SYNC_TYPE = 3;

export type WhatsAppConnectionStatus =
    | "connecting"
    | "qr"
    | "synchronizing"
    | "ready"
    | "disconnected"
    | "error";

export interface WhatsAppIncomingMessage {
    body: string;
    from: string;
    sender: string;
}

export interface LegacyWhatsAppClientOptions {
    allowGroupMessages?: boolean;
}

export class LegacyWhatsAppClient {
    tenant: string | undefined;

    private messageHandler?: (
        message: WhatsAppIncomingMessage,
    ) => Promise<void>;

    private closeAuthState?: () => void;
    private ready: Promise<void>;
    private resolveReady?: () => void;
    private rejectReady?: (error: Error) => void;
    private socket?: WASocket;

    private qrCode?: string;
    private qrVersion = 0;

    private connectionStatus: WhatsAppConnectionStatus = "connecting";

    private readonly allowGroupMessages: boolean;

    constructor(options: LegacyWhatsAppClientOptions = {}) {
        this.tenant = undefined;
        this.messageHandler = undefined;
        this.allowGroupMessages = options.allowGroupMessages ?? false;

        this.resetReady();

        this.log("Inicializando cliente WhatsApp.", {
            allowGroupMessages: this.allowGroupMessages,
            authDatabase: AUTH_DATABASE_PATH,
        });

        void this.initialize().catch((error) => {
            this.setConnectionStatus("error");
            this.failReady(error);

            this.logError("Falha ao inicializar cliente WhatsApp.", error);
            reportError(error, "initialize-whatsapp-client");
        });
    }

    onMessage(
        callback: (message: WhatsAppIncomingMessage) => Promise<void>,
    ): void {
        this.messageHandler = callback;
        this.log("Handler de mensagens registrado.");
    }

    getQrCode(): string | undefined {
        return this.qrCode;
    }

    getConnectionStatus(): WhatsAppConnectionStatus {
        return this.connectionStatus;
    }

    getQrVersion(): number {
        return this.qrVersion;
    }

    resetAuthentication(close: () => void): void {
        this.log("Iniciando limpeza da autenticação.");

        this.setConnectionStatus("connecting");
        this.clearQrCode();

        this.failReady(
            new Error(
                "A sessão WhatsApp foi encerrada; aguardando nova autenticação.",
            ),
        );

        close();

        this.closeAuthState = undefined;
        this.socket = undefined;

        rmSync(AUTH_DATABASE_PATH, {force: true});
        rmSync(`${AUTH_DATABASE_PATH}-shm`, {force: true});
        rmSync(`${AUTH_DATABASE_PATH}-wal`, {force: true});

        this.log("Arquivos da sessão removidos.");

        this.resetReady();

        console.warn(
            "[WhatsApp] Sessão encerrada no celular. Um novo QR Code será solicitado.",
        );

        void this.initialize().catch((error) => {
            this.setConnectionStatus("error");
            this.failReady(error);

            this.logError("Falha ao reinicializar autenticação.", error);
            reportError(error, "reinitialize-whatsapp-client");
        });
    }

    async initialize(): Promise<void> {
        this.setConnectionStatus("connecting");
        this.clearQrCode();

        this.log("Iniciando processo de conexão.");

        let isConnectionOpen = false;
        let requiresInitialHistorySync = true;
        let recentHistoryStatusCompleted = false;
        let recentHistoryProgressCompleted = false;
        let hasShownConnected = false;

        const updateReadyStatus = (origin: string): void => {
            const recentHistorySyncCompleted =
                recentHistoryStatusCompleted &&
                recentHistoryProgressCompleted;

            const canBecomeReady =
                isConnectionOpen &&
                (
                    !requiresInitialHistorySync ||
                    recentHistorySyncCompleted
                );

            if (!canBecomeReady) {


                return;
            }

            this.markReady();
        };

        mkdirSync(dirname(AUTH_DATABASE_PATH), {recursive: true});

        this.log("Abrindo armazenamento SQLite de autenticação.", {
            path: AUTH_DATABASE_PATH,
        });

        const sqliteAuth = await useSqliteAuthState({
            dbPath: AUTH_DATABASE_PATH,
        });

        const {state, saveCreds, close} = sqliteAuth;

        this.closeAuthState = close;

        this.log("Armazenamento SQLite de autenticação aberto.");

        if (existsSync(LEGACY_AUTH_DIRECTORY)) {
            this.log("Sessão legada encontrada. Iniciando migração.");

            const legacyAuth = await useMultiFileAuthState(
                LEGACY_AUTH_DIRECTORY,
            );

            const migration = await migrateAuthState({
                from: legacyAuth.state,
                to: state,
                verify: true,
            });

            this.log("Resultado da migração da sessão.", {
                verified: migration.verified,
            });

            if (!migration.verified) {
                throw new Error(
                    "Falha ao validar migração da sessão WhatsApp",
                );
            }

            await saveCreds();

            this.log("Credenciais migradas e persistidas.");
        } else {
            this.log("Nenhuma sessão legada encontrada.");
        }

        // Captura o estado persistido antes de o Baileys atualizar as credenciais.
        const initialAccountSyncCounter =
            state.creds.accountSyncCounter ?? 0;

        requiresInitialHistorySync = initialAccountSyncCounter === 0;

        this.log("Estado inicial da sincronização identificado.", {
            accountSyncCounter: initialAccountSyncCounter,
            requiresInitialHistorySync,
        });

        this.log("Consultando versão do WhatsApp.");

        const {version} = await fetchLatestBaileysVersion();

        this.log("Versão do WhatsApp obtida.", {
            version,
        });

        this.socket = makeWASocket({
            auth: state,
            logger: pino({level: "silent"}),
            version,
        });

        this.log("Socket Baileys criado. Aguardando eventos.");

        this.socket.ev.on("creds.update", async (credentials) => {
            const changedFields = Object.keys(credentials);

            this.log("Evento creds.update recebido.", {
                changedFields,
            });

            try {
                await saveCreds();

                this.log("Credenciais persistidas com sucesso.");
            } catch (error) {
                this.logError(
                    "Falha ao persistir credenciais.",
                    error,
                );

                reportError(error, "save-whatsapp-credentials");
            }
        });

        this.socket.ev.on(
            "messages.upsert",
            async ({messages, type, requestId}) => {
                this.log("Evento messages.upsert recebido.", {
                    type,
                    messageCount: messages.length,
                    requestId: requestId ?? null,
                });

                if (type !== "notify" || !this.messageHandler) {
                    return;
                }

                let allowedUsers: Set<string> | null = null;
                let allowedGroups: Set<string> | null = null;

                if (this.allowGroupMessages) {
                    allowedUsers = await this.loadAllowedUsers();
                    allowedGroups = await this.loadAllowedGroups();

                    if (!allowedUsers || !allowedGroups) {
                        this.log(
                            "Mensagens bloqueadas: falha ao carregar listas de autorização.",
                        );

                        return;
                    }
                }

                for (const message of messages) {
                    const remoteJid = message.key.remoteJid;

                    if (
                        message.key.fromMe ||
                        !message.message ||
                        !remoteJid
                    ) {
                        continue;
                    }

                    const groupMessage = isGroupMessage(remoteJid);

                    if (groupMessage !== this.allowGroupMessages) {
                        continue;
                    }

                    let sender: string;

                    if (groupMessage) {
                        if (
                            !isAuthorizedGroupMessage({
                                groupJid: remoteJid,
                                participant: message.key.participant,
                                participantAlt: message.key.participantAlt,
                                allowedGroups: allowedGroups!,
                                allowedUsers: allowedUsers!,
                            })
                        ) {
                            continue;
                        }

                        sender = resolveGroupSender(
                            message.key.participant,
                            message.key.participantAlt,
                        );
                    } else {
                        if (!isPrivateMessage(remoteJid)) {
                            continue;
                        }

                        sender = resolvePrivateSender(
                            remoteJid,
                            message.key.remoteJidAlt,
                        );

                        if (!sender.endsWith("@s.whatsapp.net")) {
                            continue;
                        }
                    }

                    const body =
                        message.message.conversation ??
                        message.message.extendedTextMessage?.text ??
                        "";

                    await this.messageHandler({
                        body,
                        from: remoteJid,
                        sender,
                    }).catch((error) => {
                        reportError(error, "process-whatsapp-message");
                    });
                }
            },
        );

        // O progresso é registrado para diagnóstico, mas não determina ready.
        this.socket.ev.on(
            "messaging-history.set",
            ({
                 chats,
                 contacts,
                 messages,
                 syncType,
                 progress,
                 chunkOrder,
             }) => {
                if (syncType !== RECENT_HISTORY_SYNC_TYPE) {
                    return;
                }

                if (progress !== undefined && progress >= 100) {
                    recentHistoryProgressCompleted = true;
                }

                updateReadyStatus("messaging-history.set");
            },
        );

        this.socket.ev.on(
            "messaging-history.status",
            ({syncType, status, explicit}) => {

                if (
                    syncType !== RECENT_HISTORY_SYNC_TYPE ||
                    status !== "complete"
                ) {
                    return;
                }

                recentHistoryStatusCompleted = true;

                updateReadyStatus("messaging-history.status");
            },
        );
        this.socket.ev.on(
            "connection.update",
            ({
                 connection,
                 lastDisconnect,
                 qr,
                 receivedPendingNotifications,
                 isOnline,
                 isNewLogin,
             }) => {
                const disconnectError = lastDisconnect?.error;

                this.log("Evento connection.update recebido.", {
                    connection: connection ?? null,
                    isOnline: isOnline ?? null,
                    receivedPendingNotifications:
                        receivedPendingNotifications ?? null,
                    isNewLogin: isNewLogin ?? null,
                    hasQrCode: Boolean(qr),
                    disconnectStatusCode:
                        getDisconnectStatusCode(disconnectError) ?? null,
                    disconnectError: disconnectError instanceof Error
                        ? disconnectError.message
                        : null,
                    disconnectDate:
                        lastDisconnect?.date?.toISOString() ?? null,
                });

                if (qr) {
                    this.qrCode = qr;
                    this.qrVersion++;

                    this.setConnectionStatus("qr");

                    this.log("Novo QR Code recebido.", {
                        qrVersion: this.qrVersion,
                    });

                    displayStatus("Aguardando autenticação", qr);
                }

                if (connection === "connecting") {
                    this.setConnectionStatus("connecting");
                }

                if (connection === "open") {
                    isConnectionOpen = true;
                    this.clearQrCode();

                    this.setConnectionStatus("synchronizing");

                    if (!hasShownConnected) {
                        hasShownConnected = true;

                        if (process.stdout.isTTY) {
                            console.clear();
                        }

                        info();
                        this.logMessageMode();

                        this.log(
                            requiresInitialHistorySync
                                ? "Socket aberto. Aguardando sincronização do histórico."
                                : "Socket aberto. Sessão previamente sincronizada.",
                        );
                    }

                    updateReadyStatus("connection.update");
                }

                if (receivedPendingNotifications !== undefined) {
                    this.log(
                        "Indicador de notificações pendentes atualizado.",
                        {
                            receivedPendingNotifications,
                        },
                    );
                }

                if (isOnline !== undefined) {
                    this.log("Indicador de presença online atualizado.", {
                        isOnline,
                    });
                }

                if (connection === "close") {
                    this.log(
                        "Conexão encerrada. Preparando tratamento de desconexão.",
                    );

                    isConnectionOpen = false;
                    recentHistoryStatusCompleted = false;
                    recentHistoryProgressCompleted = false;
                    hasShownConnected = false;

                    this.clearQrCode();

                    this.setConnectionStatus("connecting");

                    this.handleConnectionClose(
                        disconnectError,
                        close,
                    );
                }
            },
        );
    }

    async sendText(chatId: string, text: string) {
        this.log("Envio de mensagem solicitado.", {
            chatId,
            currentStatus: this.connectionStatus,
        });

        await this.ready;

        if (!this.socket) {
            throw new Error("WhatsApp client is not initialized");
        }

        return this.socket.sendMessage(chatId, {text}).catch((error) => {
            throw reportError(error, "send-whatsapp-message");
        });
    }

    private log(
        message: string,
        details?: Record<string, unknown>,
    ): void {
        const prefix = "[WhatsApp]";

        if (details) {
            console.log(prefix, message, JSON.stringify(details));
            return;
        }

        console.log(prefix, message);
    }

    private logError(message: string, error: unknown): void {
        const details = {
            error: error instanceof Error
                ? error.message
                : String(error),
            stack: error instanceof Error ? error.stack : undefined,
            statusCode: getDisconnectStatusCode(error),
        };

        console.error("[WhatsApp]", message, JSON.stringify(details));
    }

    private setConnectionStatus(
        status: WhatsAppConnectionStatus,
    ): void {
        if (this.connectionStatus === status) {
            return;
        }

        const previousStatus = this.connectionStatus;

        this.connectionStatus = status;

        this.log("Estado da conexão alterado.", {
            previousStatus,
            currentStatus: status,
        });
    }

    private resetReady(): void {
        this.ready = new Promise((resolve, reject) => {
            this.resolveReady = resolve;
            this.rejectReady = reject;
        });

        void this.ready.catch(() => undefined);

        this.log("Promise de disponibilidade reiniciada.");
    }

    private failReady(error: unknown): void {
        const reason = error instanceof Error
            ? error
            : new Error(String(error));

        this.log("Disponibilidade do cliente rejeitada.", {
            reason: reason.message,
        });

        this.rejectReady?.(reason);
        this.rejectReady = undefined;
        this.resolveReady = undefined;
    }

    private markReady(): void {
        if (this.connectionStatus !== "synchronizing") {
            return;
        }

        this.setConnectionStatus("ready");

        this.resolveReady?.();
        this.resolveReady = undefined;
        this.rejectReady = undefined;

        this.log("WhatsApp conectado e pronto para uso.");
    }

    private clearQrCode(): void {
        this.qrCode = undefined;
    }

    private logMessageMode(): void {
        this.log(
            `Modo de mensagens: ${this.allowGroupMessages ? "grupos autorizados" : "conversas privadas"}`,
            {
                argument: "--allow-group-messages",
                value: this.allowGroupMessages,
            },
        );
    }

    private handleConnectionClose(
        error: unknown,
        close: () => void,
    ): void {
        const statusCode = getDisconnectStatusCode(error);

        this.log("Analisando motivo da desconexão.", {
            statusCode: statusCode ?? null,
            error: error instanceof Error ? error.message : String(error),
        });

        if (statusCode === DisconnectReason.loggedOut) {
            this.log(
                "Sessão encerrada pelo WhatsApp. Nova autenticação necessária.",
            );

            this.resetAuthentication(close);
            return;
        }

        if (statusCode === DisconnectReason.connectionReplaced) {
            this.log("Conexão substituída por outro dispositivo.");

            close();

            this.closeAuthState = undefined;
            this.socket = undefined;

            this.setConnectionStatus("disconnected");

            this.failReady(
                new Error(
                    "A sessão WhatsApp foi substituída por outro dispositivo.",
                ),
            );

            console.error(
                "A sessão WhatsApp foi substituída por outro dispositivo.",
            );

            return;
        }

        this.failReady(
            new Error(
                "Conexão WhatsApp encerrada; tentando reconectar.",
            ),
        );

        close();

        this.closeAuthState = undefined;

        const reconnectDelay =
            statusCode === DisconnectReason.restartRequired
                ? 0
                : 3000;

        this.log("Agendando reconexão.", {
            statusCode: statusCode ?? null,
            delayMs: reconnectDelay,
        });

        this.resetReady();

        setTimeout(() => {
            this.log("Iniciando nova tentativa de conexão.");

            void this.initialize().catch((error) => {
                this.setConnectionStatus("error");
                this.failReady(error);

                this.logError("Falha durante reconexão.", error);
                reportError(error, "reconnect-whatsapp-client");
            });
        }, reconnectDelay);
    }

    /**
     * Carrega a lista de remetentes autorizados.
     *
     * Aceita números de telefone ou JIDs individuais.
     * Retorna null quando não for possível ler o arquivo.
     */
    private async loadAllowedUsers(): Promise<Set<string> | null> {
        try {
            const content = await readFile(
                ALLOWED_USERS_PATH,
                "utf-8",
            );

            const allowedUsers = new Set<string>();

            for (const line of content.split(/\r?\n/)) {
                const identifier = line.split("#")[0].trim();

                if (!identifier) {
                    continue;
                }

                const normalizedId = normalizeWhatsAppId(identifier);

                if (/^\d{8,15}$/.test(normalizedId)) {
                    allowedUsers.add(normalizedId);
                }
            }

            return allowedUsers;
        } catch (error) {
            reportError(error, "load-whatsapp-allowed-users");
            return null;
        }
    }

    /**
     * Carrega a lista de grupos autorizados.
     *
     * Aceita somente JIDs de grupo terminados em @g.us.
     * Retorna null quando não for possível ler o arquivo.
     */
    private async loadAllowedGroups(): Promise<Set<string> | null> {
        try {
            const content = await readFile(
                ALLOWED_GROUPS_PATH,
                "utf-8",
            );

            const allowedGroups = new Set<string>();

            for (const line of content.split(/\r?\n/)) {
                const groupJid = line.split("#")[0].trim();

                if (/^\d+@g\.us$/.test(groupJid)) {
                    allowedGroups.add(groupJid);
                }
            }

            return allowedGroups;
        } catch (error) {
            reportError(error, "load-whatsapp-allowed-groups");
            return null;
        }
    }
}

/**
 * Normaliza números e JIDs individuais para comparação.
 */
function normalizeWhatsAppId(identifier: string): string {
    const value = identifier.trim().toLowerCase();

    if (!value) {
        return "";
    }

    const userId = value.split("@")[0];

    return userId.replace(/\D/g, "");
}

/**
 * Identifica mensagens recebidas de grupos.
 */
function isGroupMessage(remoteJid?: string | null): boolean {
    return remoteJid?.endsWith("@g.us") ?? false;
}

/**
 * Identifica conversas privadas.
 */
function isPrivateMessage(remoteJid?: string | null): boolean {
    return (
        remoteJid?.endsWith("@s.whatsapp.net") === true ||
        remoteJid?.endsWith("@lid") === true
    );
}

/**
 * Resolve o telefone de uma conversa privada.
 */
function resolvePrivateSender(
    remoteJid: string,
    remoteJidAlt?: string | null,
): string {
    if (remoteJidAlt?.endsWith("@s.whatsapp.net")) {
        return remoteJidAlt;
    }

    if (remoteJid.endsWith("@s.whatsapp.net")) {
        return remoteJid;
    }

    return remoteJidAlt ?? remoteJid;
}

/**
 * Resolve o identificador telefônico do participante.
 */
function resolveGroupSender(
    participant?: string | null,
    participantAlt?: string | null,
): string {
    if (participantAlt) {
        return participantAlt;
    }

    if (participant?.endsWith("@s.whatsapp.net")) {
        return participant;
    }

    return "";
}

/**
 * Verifica as duas condições de autorização:
 * - grupo cadastrado em allowed-groups.txt;
 * - participante cadastrado em allowed-users.txt.
 */
function isAuthorizedGroupMessage({
                                      groupJid,
                                      participant,
                                      participantAlt,
                                      allowedGroups,
                                      allowedUsers,
                                  }: {
    groupJid: string;
    participant?: string | null;
    participantAlt?: string | null;
    allowedGroups: Set<string>;
    allowedUsers: Set<string>;
}): boolean {
    if (!allowedGroups.has(groupJid)) {
        return false;
    }

    const sender = resolveGroupSender(participant, participantAlt);

    if (!sender) {
        return false;
    }

    const normalizedSender = normalizeWhatsAppId(sender);

    return (
        normalizedSender.length > 0 &&
        allowedUsers.has(normalizedSender)
    );
}

/**
 * Extrai o código HTTP de desconexão retornado pelo Baileys.
 */
function getDisconnectStatusCode(error: unknown): number | undefined {
    if (
        !error ||
        typeof error !== "object" ||
        !("output" in error) ||
        typeof error.output !== "object" ||
        error.output === null ||
        !("statusCode" in error.output)
    ) {
        return undefined;
    }

    return typeof error.output.statusCode === "number"
        ? error.output.statusCode
        : undefined;
}

/**
 * Exibe informações de conexão e QR Code.
 */
function displayStatus(status: string, qr?: string): void {
    if (process.stdout.isTTY) {
        console.clear();
    }

    info();

    console.log(`WhatsApp: ${status}`);

    if (qr) {
        console.log("");
        console.log("Escaneie o QR Code abaixo no WhatsApp:");
        console.log("");

        qrcode.generate(qr, {small: true});
    }
}

function info(): void {
    serverInfo();
}
