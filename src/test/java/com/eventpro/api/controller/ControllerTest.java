package com.eventpro.api.controller;

import com.eventpro.api.dto.event.EventCreateRequest;
import com.eventpro.api.dto.event.EventResponse;
import com.eventpro.api.dto.event.EventUpdateRequest;
import com.eventpro.api.dto.payment.PaymentCreateRequest;
import com.eventpro.api.dto.payment.PaymentResponse;
import com.eventpro.api.dto.reservation.ReservationCreateRequest;
import com.eventpro.api.dto.reservation.ReservationResponse;
import com.eventpro.api.dto.ticketCategory.TicketCategoryCreateRequest;
import com.eventpro.api.dto.ticketCategory.TicketCategoryResponse;
import com.eventpro.api.dto.user.UserRegistrationRequest;
import com.eventpro.api.dto.user.UserResponse;
import com.eventpro.api.dto.user.UserUpdateRequest;
import com.eventpro.api.service.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ExtendWith(MockitoExtension.class)
class ControllerTest {
    @Mock EventService eventService;
    @Mock UserService userService;
    @Mock PaymentService paymentService;
    @Mock ReservationService reservationService;
    @Mock PromotionService promotionService;
    @Mock RefundService refundService;
    @Mock TicketCategoryService ticketCategoryService;
    @Mock EventTicketCategoryService eventTicketCategoryService;

    private MockMvc eventMvc, userMvc, paymentMvc, reservationMvc, promotionMvc,
            refundMvc, ticketMvc, eventTicketMvc;

    @BeforeEach
    void setup() {
        eventMvc = MockMvcBuilders.standaloneSetup(new EventController(eventService)).build();
        userMvc = MockMvcBuilders.standaloneSetup(new UserController(userService)).build();
        paymentMvc = MockMvcBuilders.standaloneSetup(new PaymentController(paymentService)).build();
        reservationMvc = MockMvcBuilders.standaloneSetup(new ReservationController(reservationService)).build();
        promotionMvc = MockMvcBuilders.standaloneSetup(new PromotionController(promotionService)).build();
        refundMvc = MockMvcBuilders.standaloneSetup(new RefundController(refundService)).build();
        ticketMvc = MockMvcBuilders.standaloneSetup(new TicketCategoryController(ticketCategoryService)).build();
        eventTicketMvc = MockMvcBuilders.standaloneSetup(new EventTicketCategoryController(eventTicketCategoryService)).build();
    }

    @Test
    void shouldExerciseEventControllerEndpoints() throws Exception {
        when(eventService.getAllEvents()).thenReturn(List.of());
        eventMvc.perform(get("/api/events")).andExpect(status().isOk());

        eventMvc.perform(post("/api/events/organizers/3")
                        .contentType("application/json")
                        .content("{}"))
                .andExpect(status().isBadRequest());

        eventMvc.perform(put("/api/events/organizers/3/4")
                        .contentType("application/json")
                        .content("{}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void shouldExerciseUserControllerEndpoints() throws Exception {
        when(userService.getAllUsers()).thenReturn(List.of());
        userMvc.perform(get("/api/users")).andExpect(status().isOk());

        userMvc.perform(post("/api/users/register")
                        .contentType("application/json")
                        .content("{}"))
                .andExpect(status().isBadRequest());

        userMvc.perform(put("/api/users/2")
                        .contentType("application/json")
                        .content("{}"))
                .andExpect(status().isBadRequest());

        when(userService.deleteUser(2L)).thenReturn(new UserResponse());
        userMvc.perform(delete("/api/users/2")).andExpect(status().isOk());
        when(userService.restoreUser(2L)).thenReturn(new UserResponse());
        userMvc.perform(patch("/api/users/2")).andExpect(status().isOk());
    }

    @Test
    void shouldExercisePaymentControllerEndpoints() throws Exception {
        when(paymentService.getPayment(5L)).thenReturn(new PaymentResponse());
        paymentMvc.perform(get("/api/payments/5")).andExpect(status().isOk());

        when(paymentService.getPaymentsByReservation(6L)).thenReturn(List.of());
        paymentMvc.perform(get("/api/payments/reservation/6")).andExpect(status().isOk());

        when(paymentService.completePayment(5L)).thenReturn(new PaymentResponse());
        paymentMvc.perform(post("/api/payments/5/complete")).andExpect(status().isOk());

        paymentMvc.perform(post("/api/payments")
                        .contentType("application/json")
                        .content("{}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void shouldExerciseReservationControllerEndpoints() throws Exception {
        when(reservationService.getClientReservations(7L)).thenReturn(List.of());
        reservationMvc.perform(get("/api/clients/7/reservations")).andExpect(status().isOk());

        when(reservationService.getReservation(7L, 8L)).thenReturn(new ReservationResponse());
        reservationMvc.perform(get("/api/clients/7/reservations/8")).andExpect(status().isOk());

        when(reservationService.cancelReservation(7L, 8L)).thenReturn(new ReservationResponse());
        reservationMvc.perform(patch("/api/clients/7/reservations/8/cancel")).andExpect(status().isOk());

        reservationMvc.perform(post("/api/clients/7/reservations")
                        .contentType("application/json")
                        .content("{}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void shouldExercisePromotionControllerEndpoints() throws Exception {
        when(promotionService.getAllActivePromotions()).thenReturn(List.of());
        promotionMvc.perform(get("/api/promotions")).andExpect(status().isOk());
        promotionMvc.perform(delete("/api/promotions/9/3").param("organizerId", "3"))
                .andExpect(status().isNoContent());
        verify(promotionService).deletePromotion(3L, 9L);
    }

    @Test
    void shouldExerciseRefundControllerEndpoints() throws Exception {
        when(refundService.getPaymentRefunds(10L)).thenReturn(List.of());
        refundMvc.perform(get("/api/payments/10/refunds")).andExpect(status().isOk());
        when(refundService.approveRefund(11L)).thenReturn(null);
        refundMvc.perform(post("/api/refunds/11/approve")).andExpect(status().isOk());
        when(refundService.rejectRefund(12L)).thenReturn(null);
        refundMvc.perform(post("/api/refunds/12/reject")).andExpect(status().isOk());
    }

    @Test
    void shouldExerciseTicketCategoryControllers() throws Exception {
        ticketMvc.perform(post("/api/ticket-categories")
                        .contentType("application/json")
                        .content("{}"))
                .andExpect(status().isBadRequest());

        eventTicketMvc.perform(post("/api/events/1/ticket-categories")
                        .contentType("application/json")
                        .content("{}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void shouldAcceptValidControllerRequestsAndInvokeServices() throws Exception {
        when(paymentService.createPayment(any(PaymentCreateRequest.class)))
                .thenReturn(new PaymentResponse());
        paymentMvc.perform(post("/api/payments")
                        .contentType("application/json")
                        .content("{\"reservationId\":1}"))
                .andExpect(status().isCreated());

        when(ticketCategoryService.createCategory(any()))
                .thenReturn(new TicketCategoryResponse());
        ticketMvc.perform(post("/api/ticket-categories")
                        .contentType("application/json")
                        .content("{\"name\":\"VIP\"}"))
                .andExpect(status().isCreated());

        when(eventTicketCategoryService.assignCategory(eq(1L), any()))
                .thenReturn(new com.eventpro.api.dto.event.EventTicketCategoryResponse());
        eventTicketMvc.perform(post("/api/events/1/ticket-categories")
                        .contentType("application/json")
                        .content("{\"ticketCategoryId\":2,\"price\":50,\"quantity\":100,\"maxQuotaPerClient\":4}"))
                .andExpect(status().isCreated());

        when(userService.register(any(UserRegistrationRequest.class)))
                .thenReturn(new UserResponse());
        userMvc.perform(post("/api/users/register")
                        .contentType("application/json")
                        .content("{\"name\":\"Test\",\"email\":\"test@example.com\",\"password\":\"secret\",\"userType\":\"CLIENT\"}"))
                .andExpect(status().isCreated());

        when(reservationService.createReservation(eq(7L), any(ReservationCreateRequest.class)))
                .thenReturn(new ReservationResponse());
        reservationMvc.perform(post("/api/clients/7/reservations")
                        .contentType("application/json")
                        .content("{\"eventId\":1,\"lines\":[{\"eventTicketCategoryId\":2,\"quantity\":2}]}"))
                .andExpect(status().isCreated());
    }

    @Test
    void shouldServeHomePage() throws Exception {
        MockMvc homeMvc = MockMvcBuilders.standaloneSetup(new HomeController()).build();
        homeMvc.perform(get("/home")).andExpect(status().isOk());
    }
}
