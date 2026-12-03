package com.capstone.project.service;

import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.capstone.project.dto.BookingResponse;
import com.capstone.project.entity.Booking;
import com.capstone.project.entity.BookingStatus;
import com.capstone.project.entity.Event;
import com.capstone.project.entity.EventStatus;
import com.capstone.project.repository.BookingRepository;
import com.capstone.project.repository.EventRepository;
import com.capstone.project.repository.UserRepository;


@Service
public class BookingService {
    private final BookingRepository bookings;
    private final EventRepository events;
    private final UserRepository users;

    public BookingService(BookingRepository bookings, EventRepository events, UserRepository users) {
        this.bookings = bookings; this.events = events; this.users = users;
    }

    @Transactional
    public BookingResponse book(Long eventId, String email) {
        Event event = events.findByIdForUpdate(eventId)
            .orElseThrow(() -> new IllegalArgumentException("Event not found"));
        if (event.getStatus() != EventStatus.PUBLISHED)
            throw new IllegalArgumentException("This event is not open for registration");
        if (event.getAvailableSeats() <= 0) throw new IllegalArgumentException("No seats are available");
        Booking booking = bookings.findByParticipantEmailAndEventId(email, eventId).orElse(null);
        if (booking != null && booking.getStatus() == BookingStatus.CONFIRMED)
            throw new IllegalArgumentException("You are already registered for this event");
        if (booking == null) {
            booking = new Booking();
            booking.setParticipant(users.findByEmail(email).orElseThrow());
            booking.setEvent(event);
        }
        booking.setStatus(BookingStatus.CONFIRMED);
        event.setAvailableSeats(event.getAvailableSeats() - 1);
        return BookingResponse.from(bookings.save(booking));
    }

    @Transactional
    public void cancel(Long bookingId, String email) {
        Booking booking = bookings.findById(bookingId)
            .orElseThrow(() -> new IllegalArgumentException("Booking not found"));
        if (!booking.getParticipant().getEmail().equals(email))
            throw new org.springframework.security.access.AccessDeniedException("You can cancel only your own booking");
        if (booking.getStatus() == BookingStatus.CANCELLED)
            throw new IllegalArgumentException("Booking is already cancelled");
        Event event = events.findByIdForUpdate(booking.getEvent().getId()).orElseThrow();
        booking.setStatus(BookingStatus.CANCELLED);
        event.setAvailableSeats(Math.min(event.getCapacity(), event.getAvailableSeats() + 1));
    }

    public List<BookingResponse> history(String email) {
        return bookings.findByParticipantEmailOrderByBookingDateDesc(email)
            .stream().map(BookingResponse::from).toList();
    }

    public List<BookingResponse> forEvent(Long eventId, String email, boolean admin) {
        Event event = events.findById(eventId).orElseThrow(() -> new IllegalArgumentException("Event not found"));
        if (!admin && !event.getOrganiser().getEmail().equals(email))
            throw new org.springframework.security.access.AccessDeniedException("You can view bookings only for your own events");
        return bookings.findByEventIdOrderByBookingDateDesc(eventId)
            .stream().map(BookingResponse::from).toList();
    }
}
