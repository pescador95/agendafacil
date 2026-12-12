package app.core.helpers.trace.exception;

import app.core.application.DTO.Responses;
import jakarta.persistence.PersistenceException;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;
import org.jboss.logging.Logger;

@Provider
public class PersistenceExceptionMapper implements ExceptionMapper<PersistenceException> {

    private static final Logger LOGGER = Logger.getLogger(PersistenceExceptionMapper.class);

    @Override
    public Response toResponse(PersistenceException exception) {
        LOGGER.error("Erro de persistência: " + exception.getMessage(), exception);

        Responses responses = new Responses(Response.Status.INTERNAL_SERVER_ERROR.getStatusCode());

        return Response.ok(responses).status(responses.getStatus()).build();
    }
}
