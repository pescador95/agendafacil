package app.core.helpers.trace.exception;

import app.core.application.DTO.Responses;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;
import org.jboss.logging.Logger;

@Provider
public class GlobalExceptionMapper implements ExceptionMapper<Exception> {

    private static final Logger LOGGER = Logger.getLogger(GlobalExceptionMapper.class);

    @Override
    public Response toResponse(Exception exception) {
        LOGGER.error("Erro inesperado: " + exception.getMessage(), exception);

        Responses responses = new Responses(Response.Status.INTERNAL_SERVER_ERROR.getStatusCode());

        return Response.ok(responses).status(responses.getStatus()).build();
    }
}
