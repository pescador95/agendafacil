import {dotenv, reportError} from "@agendafacil/core/index.js";

process.env.API_NAME = "telegram";
process.on("unhandledRejection", (error) => {
    reportError(error, "unhandled-rejection");
});
process.on("uncaughtException", (error) => {
    reportError(error, "uncaught-exception");
    process.exitCode = 1;
});

dotenv.config({path: "../.env"});

const {start} = await import("./config/server/app.js");
start();
