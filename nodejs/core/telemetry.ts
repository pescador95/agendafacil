import promClient from "prom-client";

const applicationErrors = new promClient.Counter({
    name: "agendafacil_application_errors_total",
    help: "Application errors observed by Agenda Fácil Node.js services",
    labelNames: ["api", "operation", "error_type"] as const,
});

export function reportError(
    error: unknown,
    operation: string,
    api = process.env.API_NAME ?? "core",
): Error {
    const normalizedError = error instanceof Error
        ? error
        : new Error(typeof error === "string" ? error : "Unknown application error");
    const errorDetails = error && typeof error === "object"
        ? {
            code: "code" in error ? error.code : undefined,
            status: "response" in error &&
            error.response &&
            typeof error.response === "object" &&
            "status" in error.response
                ? error.response.status
                : undefined,
            response: "response" in error &&
            error.response &&
            typeof error.response === "object" &&
            "data" in error.response
                ? error.response.data
                : undefined,
        }
        : undefined;

    applicationErrors.inc({
        api,
        operation,
        error_type: normalizedError.name || "Error",
    });
    console.error(
        `[${api}] ${operation}: ${normalizedError.message}`,
        normalizedError,
        errorDetails ?? {}
    );

    return normalizedError;
}
