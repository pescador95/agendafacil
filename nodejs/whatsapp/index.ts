import dotenv from "dotenv";
import {reportError} from "@agendafacil/core";

process.env.API_NAME = "whatsapp";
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
