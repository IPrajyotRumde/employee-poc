package com.sample.exception;

import io.micronaut.http.HttpRequest;
import io.micronaut.http.HttpResponse;
import io.micronaut.http.HttpStatus;
import io.micronaut.http.MediaType;
import io.micronaut.http.annotation.Error;
import io.micronaut.http.annotation.Produces;
import jakarta.inject.Singleton;
import jakarta.validation.ConstraintViolationException;

import java.time.Instant;

@Singleton
@Produces(MediaType.APPLICATION_JSON)
public class GlobalErrorHandler {

    @Error(global = true, exception = ResourceNotFoundException.class)
    public HttpResponse<ApiError> handleNotFound(HttpRequest<?> request, ResourceNotFoundException exception) {
        return HttpResponse.status(HttpStatus.NOT_FOUND).body(error(request, 404, "Not Found", exception.getMessage()));
    }

    @Error(global = true, exception = ConflictException.class)
    public HttpResponse<ApiError> handleConflict(HttpRequest<?> request, ConflictException exception) {
        return HttpResponse.status(HttpStatus.CONFLICT).body(error(request, 409, "Conflict", exception.getMessage()));
    }

    @Error(global = true, exception = ConstraintViolationException.class)
    public HttpResponse<ApiError> handleValidation(HttpRequest<?> request, ConstraintViolationException exception) {
        String message = exception.getConstraintViolations().stream()
                .map(violation -> violation.getPropertyPath() + " " + violation.getMessage())
                .sorted()
                .reduce((first, second) -> first + "; " + second)
                .orElse("Validation failed");
        return HttpResponse.badRequest().body(error(request, 400, "Validation Error", message));
    }

    @Error(global = true)
    public HttpResponse<ApiError> handleUnexpected(HttpRequest<?> request, Exception exception) {
        return HttpResponse.serverError().body(error(request, 500, "Internal Server Error", exception.getMessage()));
    }

    private ApiError error(HttpRequest<?> request, int status, String error, String message) {
        return new ApiError(status, error, message, request.getPath(), Instant.now());
    }
}
