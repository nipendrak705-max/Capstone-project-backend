package com.capstone.project.dto;

import java.time.LocalDateTime;
import com.capstone.project.entity.Booking;

public record BookingResponse(Long id, Long eventId, String eventTitle, String participantEmail,
        String status, LocalDateTime bookingDate) {
    public static BookingResponse from(Booking b) {
        return new BookingResponse(b.getId(), b.getEvent().getId(), b.getEvent().getTitle(),
            b.getParticipant().getEmail(), b.getStatus().name(), b.getBookingDate());
    }
}
