package com.eventpro.api.exception;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.ConstraintViolationException;
import org.junit.jupiter.api.Test;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.validation.BeanPropertyBindingResult;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.core.MethodParameter;
import com.eventpro.api.exception.EmailAlreadyExistsException;

import java.util.Collections;

import static org.assertj.core.api.Assertions.assertThat;

class GlobalExceptionHandlerTest {
    private final GlobalExceptionHandler handler = new GlobalExceptionHandler();
    private final HttpServletRequest request = request("/api/test");

    private MockHttpServletRequest request(String path) {
        MockHttpServletRequest req = new MockHttpServletRequest();
        req.setRequestURI(path);
        return req;
    }

    @Test
    void shouldHandleEmailConflict() {
        var response = handler.handleEmailExists(new EmailAlreadyExistsException("Email exists"), request);
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.CONFLICT);
        assertThat(response.getBody()).containsEntry("message", "Email exists");
    }

    @Test
    void shouldHandleDatabaseAndMalformedJsonErrors() {
        var database = handler.handleDatabaseError(new DataIntegrityViolationException("duplicate"), request);
        assertThat(database.getStatusCode()).isEqualTo(HttpStatus.CONFLICT);

        var json = handler.handleInvalidJson(
                new HttpMessageNotReadableException("bad", null),
                request);
        assertThat(json.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
        assertThat(json.getBody()).containsEntry("message", "Invalid JSON body or field type.");
    }

    @Test
    void shouldHandleConstraintAndTypeMismatchErrors() {
        var constraint = handler.handleConstraintViolation(new ConstraintViolationException(Collections.emptySet()), request);
        assertThat(constraint.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
        assertThat(constraint.getBody()).containsKey("validationErrors");
    }

    @Test
    void shouldHandleResponseStatusAndNotFoundReservation() {
        var status = handler.handleResponseStatus(new ResponseStatusException(HttpStatus.NOT_FOUND, "Missing"), request);
        assertThat(status.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
        assertThat(status.getBody()).containsEntry("message", "Missing");

        var reservation = handler.AucunResevration(new AucuneReservationTrouveeException("No reservation"), request);
        assertThat(reservation.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
    }

    @Test
    void shouldHandleUnexpectedErrorsWithoutGenericNullMessage() {
        var response = handler.handleUnexpected(new RuntimeException("Boom"), request);
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.INTERNAL_SERVER_ERROR);
        assertThat(response.getBody()).containsEntry("message", "An internal server error occurred");
        assertThat(response.getBody()).doesNotContainKeys("exception", "rootCause");
    }

    @Test
    void shouldHandleValidationAndTypeMismatchBranches() throws Exception {
        BeanPropertyBindingResult binding = new BeanPropertyBindingResult(new Object(), "request");
        binding.addError(new FieldError("request", "email", "Invalid email"));
        MethodArgumentNotValidException validation =
                new MethodArgumentNotValidException((MethodParameter) null, binding);
        var validationResponse = handler.handleValidation(validation, request);
        assertThat(validationResponse.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
        assertThat(validationResponse.getBody()).containsKey("validationErrors");

        MethodArgumentTypeMismatchException mismatch =
                new MethodArgumentTypeMismatchException(
                        "bad",
                        Long.class,
                        "id",
                        null,
                        new IllegalArgumentException("not a number"));
        var mismatchResponse = handler.handleTypeMismatch(mismatch, request);
        assertThat(mismatchResponse.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);

        var statusResponse = handler.handleResponseStatus(
                new ResponseStatusException(HttpStatus.BAD_REQUEST),
                request);
        assertThat(statusResponse.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
        assertThat(statusResponse.getBody()).containsEntry("message", "Request failed");
    }
}
