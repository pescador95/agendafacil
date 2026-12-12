import {appendServerInfo, bodyParser, endpoints, moment, promClient, reportError, serverInfo} from "@agendafacil/core";
import {enviarMensagemByTenant} from "../bot/telegramBot.js";

let data = moment().format("DD/MM/YYYY HH:mm:ss");


export const app = bodyParser();
const port = process.env.TELEGRAM_PORT || 5000;

app.use(bodyParser.json());
app.use(bodyParser.urlencoded({extended: true}));
const collectDefaultMetrics = promClient.collectDefaultMetrics;
collectDefaultMetrics();

export function start() {
    serverInfo();

    app.listen(port, () => {
        console.log(
            `Servidor API Bot Telegram utilizando Express iniciado na porta ${port}` +
            ". Serviço iniciado em: " +
            data +
            ` \nConectado ao Servidor Backend: ${process.env.QUARKUS_BASEURL}`
        );
    });
}

app.get('/metrics', async (req, res) => {
    res.set('Content-Type', promClient.register.contentType);
    res.end(await promClient.register.metrics());
});

app.get(endpoints.admin.apihealth.check, (req, res) => {
    res.status(200).send(appendServerInfo());
});

app.post(endpoints.agendafacil.pessoa.sendNotification, async (req, res) => {
    const {id} = req.params;
    const {mensagem, tenant} = req.body ?? {};

    if (typeof mensagem !== "string" || !mensagem.trim()) {
        return res.status(400).json({
            error: "A mensagem é obrigatória no Body da solicitação.",
        });
    }

    const newMessage = mensagem.replace(/\\n/g, "\n");

    try {
        await enviarMensagemByTenant(id, newMessage, tenant);
        return res.status(200).json({success: true});
    } catch (error) {
        reportError(error, "send-telegram-notification");
        return res.status(500).json({error: "Erro ao enviar mensagem."});
    }
});
