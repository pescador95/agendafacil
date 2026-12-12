import QRCode from "qrcode";

import {bot, enviarMensagem,} from "../bot/venomBot.js";

import {appendServerInfo, bodyParser, moment, reportError, serverInfo,} from "@agendafacil/core/index.js";

import {endpoints, promClient,} from "@agendafacil/core";

const data = moment().format("DD/MM/YYYY HH:mm:ss");

export const app = bodyParser();

const port = process.env.WHATSAPP_PORT || 4000;

app.use(bodyParser.json());
app.use(bodyParser.urlencoded({extended: true}));

const collectDefaultMetrics = promClient.collectDefaultMetrics;

collectDefaultMetrics();

/**
 * Página HTML para autenticação do WhatsApp.
 *
 * O HTML é servido diretamente pelo Express, sem framework frontend.
 */
app.get("/qrcode", (_request, response) => {
    response.setHeader(
        "Cache-Control",
        "no-store, no-cache, must-revalidate, proxy-revalidate",
    );

    response.type("html").send(`<!DOCTYPE html>
<html lang="pt-BR">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">

    <title>Agenda Fácil - Conectar WhatsApp</title>

    <style>
        * {
            box-sizing: border-box;
        }

        body {
            font-family: Arial, sans-serif;
            display: flex;
            align-items: center;
            justify-content: center;
            min-height: 100vh;
            margin: 0;
            padding: 20px;
            background: #f4f6f8;
            color: #252525;
        }

        main {
            width: 100%;
            max-width: 420px;
            padding: 32px 24px;
            text-align: center;
            background: white;
            border-radius: 12px;
            box-shadow: 0 4px 20px rgba(0, 0, 0, 0.08);
        }

        h1 {
            font-size: 22px;
            margin: 0 0 12px;
        }

        p {
            color: #666;
            line-height: 1.5;
        }

        #qrcode-container {
            display: none;
            margin: 24px auto;
        }

        #qrcode {
            width: 280px;
            max-width: 100%;
            height: auto;
        }

        #status {
            margin-top: 20px;
            font-weight: bold;
        }

        .instructions {
            font-size: 14px;
        }

        .connected {
            color: #16803c;
        }

        .waiting {
            color: #666;
        }

        .error {
            color: #c62828;
        }
    </style>
</head>

<body>
    <main>
        <h1>Conectar WhatsApp</h1>

        <p id="instructions" class="instructions">
            Abra o WhatsApp no celular, acesse Dispositivos conectados
            e escaneie o QR Code abaixo.
        </p>

        <div id="qrcode-container">
            <img
                id="qrcode"
                alt="QR Code de autenticação do WhatsApp"
            >
        </div>

        <p id="status" class="waiting">
            Aguardando conexão...
        </p>
    </main>

    <script>
        const qrContainer = document.getElementById("qrcode-container");
        const qrImage = document.getElementById("qrcode");
        const statusElement = document.getElementById("status");
        const instructionsElement = document.getElementById("instructions");

        let lastQrVersion = -1;

        function updateStatus(status) {
            statusElement.className = "";

            switch (status) {
                case "qr":
                    instructionsElement.style.display = "block";
                    statusElement.textContent =
                        "Escaneie o QR Code com seu WhatsApp.";
                    statusElement.classList.add("waiting");
                    break;

                case "synchronizing":
                    instructionsElement.style.display = "none";
                    statusElement.textContent =
                        "WhatsApp conectado. Sincronizando mensagens...";
                    statusElement.classList.add("waiting");
                    break;

                case "ready":
                    instructionsElement.style.display = "none";
                    statusElement.textContent =
                        "WhatsApp conectado e pronto para uso!";
                    statusElement.classList.add("connected");
                    break;

                case "disconnected":
                    instructionsElement.style.display = "none";
                    statusElement.textContent =
                        "Sessão desconectada. Verifique o serviço.";
                    statusElement.classList.add("error");
                    break;

                case "error":
                    instructionsElement.style.display = "none";
                    statusElement.textContent =
                        "Erro ao inicializar a conexão WhatsApp.";
                    statusElement.classList.add("error");
                    break;

                default:
                    instructionsElement.style.display = "none";
                    statusElement.textContent =
                        "Aguardando conexão com o WhatsApp...";
                    statusElement.classList.add("waiting");
            }
        }

        async function updateQRCode() {
            try {
                const response = await fetch("/qrcode/status", {
                    cache: "no-store"
                });

                if (!response.ok) {
                    throw new Error("Falha ao consultar o estado.");
                }

                const data = await response.json();

                updateStatus(data.status);

                if (data.status === "qr") {
                    qrContainer.style.display = "block";

                    if (lastQrVersion !== data.qrVersion) {
                        lastQrVersion = data.qrVersion;

                        qrImage.src =
                            "/qrcode/image?v=" +
                            encodeURIComponent(data.qrVersion);
                    }

                    return;
                }

                qrContainer.style.display = "none";
                qrImage.removeAttribute("src");
                lastQrVersion = -1;

            } catch (error) {
                statusElement.textContent =
                    "Não foi possível consultar o serviço WhatsApp.";

                statusElement.className = "error";
                qrContainer.style.display = "none";
            }
        }

        updateQRCode();

        setInterval(updateQRCode, 2000);
    </script>
</body>
</html>`);
});

/**
 * Retorna somente o estado da conexão.
 * O conteúdo bruto do QR Code não é exposto neste endpoint.
 */
app.get("/qrcode/status", (_request, response) => {
    response.setHeader("Cache-Control", "no-store");

    response.json({
        status: bot.getConnectionStatus(),
        qrVersion: bot.getQrVersion(),
    });
});

/**
 * Converte o QR Code recebido do Baileys em PNG.
 */
app.get("/qrcode/image", async (_request, response) => {
    response.setHeader("Cache-Control", "no-store");

    const qrCode = bot.getQrCode();

    if (!qrCode) {
        response.status(404).json({
            error: "QR Code não disponível.",
        });

        return;
    }

    try {
        const image = await QRCode.toBuffer(qrCode, {
            type: "png",
            width: 320,
            margin: 2,
        });

        response.type("png").send(image);
    } catch (error) {
        reportError(error, "generate-whatsapp-qrcode");

        response.status(500).json({
            error: "Erro ao gerar imagem do QR Code.",
        });
    }
});

/**
 * Métricas Prometheus.
 */
app.get("/metrics", async (_request, response) => {
    response.set("Content-Type", promClient.register.contentType);
    response.end(await promClient.register.metrics());
});

/**
 * Health check.
 */
app.get(endpoints.admin.apihealth.check, (_request, response) => {
    response.status(200).send(appendServerInfo());
});

/**
 * Envio de notificações.
 */
app.post(
    endpoints.agendafacil.pessoa.sendNotification,
    async (request, response) => {
        const {id} = request.params;
        const {mensagem} = request.body ?? {};

        if (
            typeof mensagem !== "string" ||
            !mensagem.trim()
        ) {
            return response.status(400).json({
                error: "A mensagem é obrigatória no Body da solicitação.",
            });
        }

        const newMessage = mensagem.replace(/\\n/g, "\n");

        try {
            await enviarMensagem(id, newMessage);

            return response.status(200).json({
                success: true,
            });
        } catch (error) {
            reportError(error, "send-whatsapp-notification");

            return response.status(500).json({
                error: "Erro ao enviar mensagem.",
            });
        }
    },
);

/**
 * Inicialização do servidor HTTP.
 */
export async function start() {
    serverInfo();

    app.listen(port, () => {
        console.log(
            `Servidor API Bot WhatsApp utilizando Express iniciado na porta ${port}` +
            ". Serviço iniciado em: " +
            data +
            `\nConectado ao Servidor Backend: ${process.env.QUARKUS_BASEURL}`,
        );

        console.log(
            `Página de autenticação WhatsApp: http://localhost:${port}/qrcode`,
        );
    });
}
