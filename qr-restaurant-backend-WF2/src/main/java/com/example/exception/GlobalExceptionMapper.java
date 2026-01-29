package com.example.exception;

import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;
import jakarta.ws.rs.BadRequestException;
import jakarta.ws.rs.NotFoundException;
import jakarta.validation.ConstraintViolationException;

@Provider // Required for Quarkus auto-registration
public class GlobalExceptionMapper implements ExceptionMapper<Throwable> {

    public record ApiError(String error, String message, int status) {}

    @Override
    public Response toResponse(Throwable ex) {
        int code;
        String key;
        String msg = ex.getMessage();

        if (ex instanceof NotFoundException) {
            code = 404; key = "NOT_FOUND";
        } else if (ex instanceof BadRequestException) {
            code = 400; key = "BAD_REQUEST";
        } else if (ex instanceof ConstraintViolationException v) {
            code = 422; key = "VALIDATION_ERROR";
            msg = v.getConstraintViolations().stream()
                    .map(cv -> cv.getPropertyPath() + " " + cv.getMessage())
                    .reduce((a, b) -> a + "; " + b)
                    .orElse("Validation failed");
        } else {
            code = 500; key = "INTERNAL_ERROR";
        }

        ApiError body = new ApiError(key, msg, code);
        return Response.status(code).entity(body).build();
    }
}
