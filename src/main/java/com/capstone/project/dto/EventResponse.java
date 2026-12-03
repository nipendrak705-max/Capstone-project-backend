package com.capstone.project.dto;

import java.time.LocalDateTime;
import com.capstone.project.entity.Event;

public record EventResponse(Long id, String title, String description, String location,
        LocalDateTime eventDate, Integer capacity, Integer availableSeats, String status,
        Long organiserId, String organiserName) {
    public static EventResponse from(Event e) {
        return new EventResponse(e.getId(), e.getTitle(), e.getDescription(), e.getLocation(),
            e.getEventDate(), e.getCapacity(), e.getAvailableSeats(), e.getStatus().name(),
            e.getOrganiser().getId(), e.getOrganiser().getName());
    }
}
