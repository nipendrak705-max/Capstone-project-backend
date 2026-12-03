package com.capstone.project.controller;

import java.util.List;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import com.capstone.project.dto.BookingResponse;
import com.capstone.project.service.BookingService;

import org.springframework.http.HttpStatus;


@RestController
@RequestMapping("/api/bookings")
public class BookingController {
    private final BookingService service;
    public BookingController(BookingService service) { this.service = service; }

    @PostMapping("/events/{eventId}")
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasRole('PARTICIPANT')")
    public BookingResponse book(@PathVariable Long eventId, Authentication auth) {
        return service.book(eventId, auth.getName());
    }

    @GetMapping("/my")
    @PreAuthorize("hasRole('PARTICIPANT')")
    public List<BookingResponse> history(Authentication auth) {
        return service.history(auth.getName());
    }

    @PatchMapping("/{bookingId}/cancel")
    @PreAuthorize("hasRole('PARTICIPANT')")
    public void cancel(@PathVariable Long bookingId, Authentication auth) {
        service.cancel(bookingId, auth.getName());
    }

    @GetMapping("/events/{eventId}")
    @PreAuthorize("hasAnyRole('ORGANISER','SUPER_ADMIN')")
    public List<BookingResponse> forEvent(@PathVariable Long eventId, Authentication auth) {
        boolean admin = auth.getAuthorities().stream()
            .anyMatch(a -> a.getAuthority().equals("ROLE_SUPER_ADMIN"));
        return service.forEvent(eventId, auth.getName(), admin);
    }
}
