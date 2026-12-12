package app.core.helpers.utils;

import app.core.helpers.utils.BusinessExceptions.BusinessException;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;

@Provider
public class BusinessExceptions implements ExceptionMapper<Exception> {
    @Override
    @Produces(MediaType.APPLICATION_JSON)
    public Response toResponse(Exception error) {

        if (error instanceof BusinessException businessError) {
            return Response.status(businessError.status)
                    .entity(new ErrorResponse(businessError.getMessage()))
                    .type(MediaType.APPLICATION_JSON)
                    .build();
        }

        if (error instanceof UnauthorizedException unauthorizedError) {
            return Response.status(unauthorizedError.status)
                    .entity(new ErrorResponse(unauthorizedError.getMessage()))
                    .type(MediaType.APPLICATION_JSON)
                    .build();
        }

        if (error instanceof ForbiddenException forbiddenError) {
            return Response.status(forbiddenError.status)
                    .entity(new ErrorResponse(forbiddenError.getMessage()))
                    .type(MediaType.APPLICATION_JSON)
                    .build();
        }

        return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                .entity(new ErrorResponse(error.getMessage()))
                .type(MediaType.APPLICATION_JSON)
                .build();
    }

    public static class BusinessException extends RuntimeException {
        private final Response.Status status;

        public BusinessException(String message) {
            this(Response.Status.BAD_REQUEST, message);
        }

        public BusinessException(Response.Status status, String message) {
            super(message);
            this.status = status;
        }
    }

    public static class UnauthorizedException extends RuntimeException {
        private final Response.Status status;

        public UnauthorizedException(String message) {
            this(Response.Status.UNAUTHORIZED, message);
        }

        public UnauthorizedException(Response.Status status, String message) {
            super(message);
            this.status = status;
        }
    }

    public static class ForbiddenException extends RuntimeException {
        private final Response.Status status;

        public ForbiddenException(String message) {
            this(Response.Status.FORBIDDEN, message);
        }

        public ForbiddenException(Response.Status status, String message) {
            super(message);
            this.status = status;
        }
    }

    public record ErrorResponse(String message) {
    }
}