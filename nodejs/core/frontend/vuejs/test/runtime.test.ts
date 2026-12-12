import {comparePasswords, isValidEmail, isValidLogin} from "../utils/validators.js";

if (comparePasswords("a", "a") !== 0 ||
    isValidEmail("usuario@example.com") !== true ||
    isValidLogin("usuario") !== true) {
    throw new Error("Shared frontend validator regression");
}
