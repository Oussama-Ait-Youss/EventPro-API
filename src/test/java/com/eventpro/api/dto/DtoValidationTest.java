package com.eventpro.api.dto;

import com.eventpro.api.dto.payment.PaymentCreateRequest;
import com.eventpro.api.dto.reservation.ReservationCreateRequest;
import com.eventpro.api.dto.reservation.ReservationLineRequest;
import com.eventpro.api.dto.user.UserRegistrationRequest;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;

class DtoValidationTest {
    private final Validator validator = Validation.buildDefaultValidatorFactory().getValidator();

    @Test
    void shouldRejectInvalidUserRegistration() {
        UserRegistrationRequest request = new UserRegistrationRequest();
        request.setName(" ");
        request.setEmail("not-an-email");
        request.setPassword(" ");
        Set<ConstraintViolation<UserRegistrationRequest>> violations = validator.validate(request);
        assertThat(violations).isNotEmpty();
        assertThat(violations).extracting(v -> v.getPropertyPath().toString())
                .contains("name", "email", "password", "userType");
    }

    @Test
    void shouldRejectMissingReservationFieldsAndEmptyLines() {
        ReservationCreateRequest request = new ReservationCreateRequest();
        request.setLines(List.of());
        Set<ConstraintViolation<ReservationCreateRequest>> violations = validator.validate(request);
        assertThat(violations).extracting(v -> v.getPropertyPath().toString())
                .contains("eventId", "lines");
    }

    @Test
    void shouldValidateNestedReservationLine() {
        ReservationCreateRequest request = new ReservationCreateRequest();
        request.setEventId(1L);
        ReservationLineRequest line = new ReservationLineRequest();
        line.setEventTicketCategoryId(null);
        line.setQuantity(0);
        request.setLines(List.of(line));
        Set<ConstraintViolation<ReservationCreateRequest>> violations = validator.validate(request);
        assertThat(violations).isNotEmpty();
    }

    @Test
    void shouldRejectPaymentWithoutReservation() {
        Set<ConstraintViolation<PaymentCreateRequest>> violations =
                validator.validate(new PaymentCreateRequest());
        assertThat(violations).extracting(v -> v.getPropertyPath().toString())
                .contains("reservationId");
    }
}
