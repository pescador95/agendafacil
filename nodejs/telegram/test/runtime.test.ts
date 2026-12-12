import {greetingsCommand} from "../commands/greetings.js";

if (typeof greetingsCommand !== "function") {
    throw new Error("Telegram greetings command regression");
}
