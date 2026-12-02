package com.eventpro.api.mapper;

import com.eventpro.api.dto.event.EventCreateRequest;
import com.eventpro.api.dto.event.EventResponse;
import com.eventpro.api.dto.event.EventUpdateRequest;
import com.eventpro.api.dto.reservation.ReservationLineResponse;
import com.eventpro.api.dto.reservation.ReservationResponse;
import com.eventpro.api.dto.promotion.PromotionCreateRequest;
import com.eventpro.api.dto.promotion.PromotionResponse;
import com.eventpro.api.dto.promotion.PromotionUpdateRequest;
import com.eventpro.api.dto.user.UserRegistrationRequest;
import com.eventpro.api.model.*;
import com.eventpro.api.model.enums.*;
import org.junit.jupiter.api.Test;
import org.mapstruct.factory.Mappers;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class MapperTest {
    private final EventMapper eventMapper = Mappers.getMapper(EventMapper.class);
    private final EventTicketCategoryMapper eventTicketCategoryMapper = Mappers.getMapper(EventTicketCategoryMapper.class);
    private final PromotionMapper promotionMapper = Mappers.getMapper(PromotionMapper.class);
    private final ReservationMapper reservationMapper = Mappers.getMapper(ReservationMapper.class);
    private final UserMapper userMapper = Mappers.getMapper(UserMapper.class);

    @Test
    void shouldMapEventCreateUpdateAndResponse() {
        LocalDateTime start = LocalDateTime.now().plusDays(2);
        EventCreateRequest create = new EventCreateRequest();
        create.setTitle("Conference"); create.setDescription("Desc"); create.setLocation("Casablanca");
        create.setStartDate(start); create.setEndDate(start.plusHours(4));
        create.setSalesStartDate(LocalDateTime.now()); create.setSalesEndDate(start.minusHours(1));
        create.setCapacity(300); create.setStatus(EventStatus.DRAFT);

        Event event = eventMapper.toEntity(create);
        assertThat(event.getTitle()).isEqualTo("Conference");
        assertThat(event.getSalesOpeningDate()).isEqualTo(create.getSalesStartDate());
        assertThat(event.getCapacity()).isEqualTo(300);

        EventUpdateRequest update = new EventUpdateRequest();
        update.setTitle("Updated"); update.setLocation("Rabat");
        update.setStartDate(start.plusDays(1)); update.setEndDate(start.plusDays(1).plusHours(3));
        update.setSalesStartDate(LocalDateTime.now()); update.setSalesEndDate(start);
        update.setCapacity(500); update.setStatus(EventStatus.PUBLISHED);
        eventMapper.updateEntityFromDto(update, event);
        assertThat(event.getTitle()).isEqualTo("Updated");
        assertThat(event.getSalesClosingDate()).isEqualTo(update.getSalesEndDate());

        Organizer organizer = new Organizer();
        organizer.setId(9L);
        event.setId(12L); event.setOrganizer(organizer);
        EventResponse response = eventMapper.toResponse(event);
        assertThat(response.getId()).isEqualTo(12L);
        assertThat(response.getOrganizerId()).isEqualTo(9L);
        assertThat(response.getSalesStartDate()).isEqualTo(event.getSalesOpeningDate());
    }

    @Test
    void shouldMapEventTicketCategoryAndNulls() {
        TicketCategory category = new TicketCategory();
        category.setId(4L); category.setName("VIP");
        TicketCategoriesPerEvent link = new TicketCategoriesPerEvent();
        link.setId(7L); link.setTicketCategory(category); link.setDescription("Best seats");
        link.setUnitPrice(new BigDecimal("250.00")); link.setTotalQuantity(100);
        link.setReservedQuantity(10); link.setSoldQuantity(20); link.setMaxQuotaPerClient(5);

        var response = eventTicketCategoryMapper.toResponse(link);
        assertThat(response.getTicketCategoryId()).isEqualTo(4L);
        assertThat(response.getName()).isEqualTo("VIP");
        assertThat(response.getPrice()).isEqualByComparingTo("250.00");
        assertThat(eventTicketCategoryMapper.toResponse(null)).isNull();
    }

    @Test
    void shouldMapPromotionCreateUpdateAndResponse() {
        PromotionCreateRequest create = new PromotionCreateRequest();
        create.setCode("SAVE10"); create.setDiscountType(DiscountType.PERCENTAGE);
        create.setDiscountValue(new BigDecimal("10"));
        create.setStartDate(LocalDateTime.now().minusDays(1));
        create.setEndDate(LocalDateTime.now().plusDays(1));
        create.setUsageLimit(20);
        Promotion promotion = promotionMapper.toEntity(create);
        assertThat(promotion.getCode()).isEqualTo("SAVE10");
        assertThat(promotion.getUsageLimit()).isEqualTo(20);

        PromotionUpdateRequest update = new PromotionUpdateRequest();
        update.setCode("SAVE20"); update.setDiscountValue(new BigDecimal("20"));
        promotionMapper.updateEntityFromDto(update, promotion);
        assertThat(promotion.getCode()).isEqualTo("SAVE20");
        assertThat(promotion.getUsageCount()).isZero();

        Organizer organizer = new Organizer(); organizer.setId(2L);
        Event event = new Event(); event.setId(3L);
        promotion.setOrganizer(organizer); promotion.setEvent(event);
        PromotionResponse response = promotionMapper.toResponse(promotion);
        assertThat(response.getOrganizerId()).isEqualTo(2L);
        assertThat(response.getEventId()).isEqualTo(3L);
        assertThat(promotionMapper.toResponse(null)).isNull();
    }

    @Test
    void shouldMapReservationAndReservationLine() {
        Client client = new Client(); client.setId(5L);
        Event event = new Event(); event.setId(6L);
        Reservation reservation = new Reservation();
        reservation.setId(8L); reservation.setClient(client); reservation.setEvent(event);
        ReservationResponse response = reservationMapper.toResponse(reservation);
        assertThat(response.getClientId()).isEqualTo(5L);
        assertThat(response.getEventId()).isEqualTo(6L);

        TicketCategory category = new TicketCategory(); category.setName("Standard");
        TicketCategoriesPerEvent link = new TicketCategoriesPerEvent();
        link.setId(11L); link.setTicketCategory(category);
        ReservationLine line = new ReservationLine(); line.setTicketCategoryPerEvent(link);
        ReservationLineResponse lineResponse = reservationMapper.toLineResponse(line);
        assertThat(lineResponse.getEventTicketCategoryId()).isEqualTo(11L);
        assertThat(lineResponse.getCategoryName()).isEqualTo("Standard");
        assertThat(reservationMapper.toResponse(null)).isNull();
    }

    @Test
    void shouldMapEachUserSubtypeWithoutPasswordInResponses() {
        UserRegistrationRequest request = new UserRegistrationRequest();
        request.setName("Test"); request.setEmail("test@example.com");
        request.setPassword("secret"); request.setUserType(UserType.CLIENT);
        Client client = userMapper.toClient(request);
        assertThat(client.isActive()).isTrue();
        assertThat(client.getRole()).isEqualTo(UserType.CLIENT);

        request.setUserType(UserType.ORGANIZER);
        Organizer organizer = userMapper.toOrganizer(request);
        assertThat(organizer.isActive()).isTrue();
        assertThat(userMapper.toResponse(organizer)).isInstanceOf(com.eventpro.api.dto.user.OrganizerResponse.class);
        assertThat(userMapper.toResponse(client)).isInstanceOf(com.eventpro.api.dto.user.ClientResponse.class);
        assertThat(userMapper.toResponse(null)).isNull();

        assertThat(userMapper.toNewUser(request)).isInstanceOf(Organizer.class);
        request.setUserType(UserType.ADMIN);
        assertThat(userMapper.toNewUser(request)).isInstanceOf(Admin.class);
        request.setUserType(UserType.CONTROL_AGENT);
        assertThat(userMapper.toNewUser(request)).isInstanceOf(AgentConrol.class);
        assertThatThrownBy(() -> userMapper.toNewUser(null))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("User type is required");
    }
}
