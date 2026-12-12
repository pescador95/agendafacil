import {validaCelular} from "../utils/validators.js";
import {reportError} from "../telemetry.js";
import promClient from "prom-client";
import {createServer} from "node:http";

if (!validaCelular("45991234567")) {
    throw new Error("Core validator regression");
}

const originalConsoleError = console.error;
console.error = () => undefined;
try {
    reportError(new Error("Telemetry test"), "test-operation", "test-api");
} finally {
    console.error = originalConsoleError;
}

const metrics = await promClient.register.metrics();
if (!metrics.includes('agendafacil_application_errors_total{api="test-api",operation="test-operation",error_type="Error"} 1')) {
    throw new Error("Application error telemetry regression");
}

const apiServer = createServer((request, response) => {
    response.setHeader("Content-Type", "application/json");
    if (request.url === "/agendafacil/organizacao/bot/") {
        response.end(JSON.stringify([
            {value: 2, title: "Organização Agenda Fácil - Cascavel", timeZoneOffset: "-03:00"},
        ]));
        return;
    }
    if (request.url === "/agendafacil/tipoAgendamento/bot?organizacoes=2") {
        response.end(JSON.stringify([{value: 3, title: "Pilates"}]));
        return;
    }
    if (request.url === "/agendafacil/agendamento/bot/verificarData") {
        response.end(JSON.stringify({ok: true}));
        return;
    }
    response.statusCode = 404;
    response.end(JSON.stringify({error: "Not found"}));
});

await new Promise<void>((resolve) => apiServer.listen(0, "127.0.0.1", resolve));
const address = apiServer.address();
if (!address || typeof address === "string") {
    throw new Error("Test API failed to start");
}
process.env.QUARKUS_BASEURL = `http://127.0.0.1:${address.port}`;

const {montarAgendamento} = await import(
    "../handlers/telegram/agendamento/agendamentoHandlers.js"
    );

function createTelegramBot() {
    const listeners: Array<{ regex: RegExp; callback: (...args: any[]) => Promise<void> }> = [];
    return {
        tenant: "agendafacil",
        listeners,
        removeTextListener(regex: RegExp, callback?: (...args: any[]) => Promise<void>) {
            const index = listeners.findIndex((listener) =>
                listener.regex.source === regex.source &&
                listener.regex.flags === regex.flags &&
                (callback === undefined || listener.callback === callback)
            );
            if (index >= 0) {
                listeners.splice(index, 1);
            }
        },
        onText(regex: RegExp, callback: (...args: any[]) => Promise<void>) {
            listeners.push({regex, callback});
            return callback;
        },
        async sendMessage() {
            return undefined;
        },
    };
}

async function waitForListener(
    bot: ReturnType<typeof createTelegramBot>,
) {
    for (let attempt = 0; attempt < 100 && bot.listeners.length === 0; attempt++) {
        await new Promise((resolve) => setTimeout(resolve, 10));
    }
    const listener = bot.listeners.at(-1);
    if (!listener) {
        throw new Error("Telegram listener was not registered");
    }
    return listener;
}

const organizationBot = createTelegramBot();
const appointmentFlow = montarAgendamento(
    {chat: {id: 1}},
    organizationBot,
    {nome: "Teste"},
    async () => undefined,
    false,
);
const organizationListener = await waitForListener(organizationBot);
await organizationListener.callback(
    {chat: {id: 1}},
    ["Cascavel", "Cascavel"],
);
const typeListener = await waitForListener(organizationBot);
await typeListener.callback(
    {chat: {id: 1}},
    ["Pilates", "Pilates"],
);
await new Promise((resolve) => setTimeout(resolve, 20));
if (!organizationBot.listeners.some((listener) => listener.regex.source === "^(.*)$")) {
    throw new Error("Telegram appointment flow did not continue after organization selection");
}
void appointmentFlow;

await new Promise<void>((resolve, reject) => {
    apiServer.close((error) => error ? reject(error) : resolve());
});
