package com.capstone.project.controller;

import java.util.Map;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.capstone.project.entity.BookingStatus;
import com.capstone.project.entity.EventStatus;
import com.capstone.project.entity.Role;
import com.capstone.project.repository.BookingRepository;
import com.capstone.project.repository.EventRepository;
import com.capstone.project.repository.UserRepository;


@RestController
@RequestMapping("/api/reports")
@PreAuthorize("hasAnyRole('SUPER_ADMIN','ORGANISER')")
public class ReportController {
    private final UserRepository users;
    private final EventRepository events;
    private final BookingRepository bookings;

    public ReportController(UserRepository users, EventRepository events, BookingRepository bookings) {
        this.users = users;
        this.events = events;
        this.bookings = bookings;
    }

    @GetMapping("/dashboard")
    @PreAuthorize("hasRole('SUPER_ADMIN')")
    public Map<String, Long> adminDashboard() {
        return Map.of(
            "totalUsers", users.count(),
            "totalOrganisers", users.countByRole(Role.ORGANISER),
            "totalParticipants", users.countByRole(Role.PARTICIPANT),
            "totalEvents", events.count(),
            "publishedEvents", events.countByStatus(EventStatus.PUBLISHED),
            "confirmedBookings", bookings.countByStatus(BookingStatus.CONFIRMED)
        );
    }
}
