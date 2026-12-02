package com.eventpro.api.model;

import com.eventpro.api.model.enums.DiscountType;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.lang.reflect.Method;

import static org.assertj.core.api.Assertions.assertThat;

class DomainModelTest {
    @Test
    void shouldCalculateTicketAvailabilityAndStock() {
        TicketCategoriesPerEvent category = new TicketCategoriesPerEvent();
        category.setTotalQuantity(100);
        category.setReservedQuantity(30);
        category.setSoldQuantity(20);

        assertThat(category.getAvailableQuantity()).isEqualTo(50);
        assertThat(category.hasAvailableStock(50)).isTrue();
        assertThat(category.hasAvailableStock(51)).isFalse();
        assertThat(category.hasAvailableStock(0)).isFalse();
    }

    @Test
    void shouldValidatePromotionDatesAndUsageLimit() {
        Promotion promotion = validPromotion();
        assertThat(promotion.isValid()).isTrue();

        promotion.setUsageCount(promotion.getUsageLimit());
        assertThat(promotion.isValid()).isFalse();
        promotion.setUsageCount(0);
        promotion.setEndDate(LocalDateTime.now().minusMinutes(1));
        assertThat(promotion.isValid()).isFalse();
    }

    @Test
    void shouldCalculatePercentageFixedAndInvalidDiscounts() {
        Promotion promotion = validPromotion();
        promotion.setDiscountType(DiscountType.PERCENTAGE);
        promotion.setDiscountValue(new BigDecimal("10"));
        assertThat(promotion.calculateDiscount(new BigDecimal("200"))).isEqualByComparingTo("20");

        promotion.setDiscountType(DiscountType.FIXED_AMOUNT);
        promotion.setDiscountValue(new BigDecimal("15"));
        assertThat(promotion.calculateDiscount(new BigDecimal("10"))).isEqualByComparingTo("10");
        assertThat(promotion.calculateDiscount(null)).isEqualByComparingTo("0");
        assertThat(promotion.calculateDiscount(BigDecimal.ZERO)).isEqualByComparingTo("0");

        promotion.setDiscountValue(null);
        assertThat(promotion.calculateDiscount(new BigDecimal("100"))).isEqualByComparingTo("0");
    }

    @Test
    void shouldAddReservationLineToReservation() {
        Reservation reservation = new Reservation();
        ReservationLine line = new ReservationLine();
        reservation.addLine(line);
        assertThat(reservation.getLines()).containsExactly(line);
        assertThat(line.getReservation()).isSameAs(reservation);
    }

    @Test
    void shouldInitializeRefundAndTicketPersistenceCallbacks() throws Exception {
        Refund refund = new Refund();
        Method refundCallback = Refund.class.getDeclaredMethod("onCreate");
        refundCallback.setAccessible(true);
        refundCallback.invoke(refund);
        assertThat(refund.getRequestDate()).isNotNull();

        Ticket ticket = new Ticket();
        Method ticketCallback = Ticket.class.getDeclaredMethod("onCreate");
        ticketCallback.setAccessible(true);
        ticketCallback.invoke(ticket);
        assertThat(ticket.getIssueDate()).isNotNull();
        assertThat(ticket.getCode()).isNotBlank();
    }

    private Promotion validPromotion() {
        Promotion promotion = new Promotion();
        promotion.setStartDate(LocalDateTime.now().minusDays(1));
        promotion.setEndDate(LocalDateTime.now().plusDays(1));
        promotion.setUsageLimit(5);
        promotion.setUsageCount(1);
        return promotion;
    }
}
