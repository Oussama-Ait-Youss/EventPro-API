package com.eventpro.api.exception;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class ExceptionTypeTest {
    @Test
    void shouldRetainMessagesAcrossCustomExceptions() {
        assertThat(new AucuneReservationTrouveeException("none").getMessage()).isEqualTo("none");
        assertThat(new ClientNotFoundException("client").getMessage()).isEqualTo("client");
        assertThat(new CloseEventException("closed").getMessage()).isEqualTo("closed");
        assertThat(new EmailAlreadyExistsException("email").getMessage()).isEqualTo("email");
        assertThat(new EventNotFoundException("event").getMessage()).isEqualTo("event");
        assertThat(new InvalidUserTypeException("type").getMessage()).isEqualTo("type");
        assertThat(new NonClientReservationException("non-client").getMessage()).isEqualTo("non-client");
        assertThat(new OrganizerNotFound("organizer").getMessage()).isEqualTo("organizer");
        assertThat(new PromotionCodeAlreadyExistsException("code").getMessage()).isEqualTo("code");
        assertThat(new PromotionExpireException("expired").getMessage()).isEqualTo("expired");
        assertThat(new PromotionNotFoundException("promotion").getMessage()).isEqualTo("promotion");
        assertThat(new ReservationExceedsEventCapacityException("capacity").getMessage()).isEqualTo("capacity");
        assertThat(new UserNotFoundException("user").getMessage()).isEqualTo("user");
    }
}
