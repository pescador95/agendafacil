package app.core.application.DTO;

public enum StatusCodeMessage {

    OK(200, ""),
    CREATED(201, "Cadastro realizado com sucesso."),
    BAD_REQUEST(400, "Requisição inválida."),
    UNAUTHORIZED(401, "Acesso não autorizado."),
    FORBIDDEN(403, "Acesso proibido."),
    NOT_FOUND(404, "Recurso não encontrado."),
    CONFLICT(409, "Conflito de dados."),
    INTERNAL_SERVER_ERROR(500, "Ocorreu um erro interno no servidor. Por favor, contate o suporte.");

    private final int statusCode;
    private final String message;

    StatusCodeMessage(int statusCode, String message) {
        this.statusCode = statusCode;
        this.message = message;
    }

    public static StatusCodeMessage fromStatusCode(int statusCode) {
        for (StatusCodeMessage status : values()) {
            if (status.getStatusCode() == statusCode) {
                return status;
            }
        }
        throw new IllegalArgumentException("Status code não encontrado: " + statusCode);
    }

    public int getStatusCode() {
        return statusCode;
    }

    public String getMessage() {
        return message;
    }
}
