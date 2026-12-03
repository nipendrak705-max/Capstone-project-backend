package com.capstone.project.service;

import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.capstone.project.dto.EventRequest;
import com.capstone.project.dto.EventResponse;
import com.capstone.project.entity.Event;
import com.capstone.project.entity.EventStatus;
import com.capstone.project.repository.EventRepository;
import com.capstone.project.repository.UserRepository;


@Service
public class EventService {
    private final EventRepository events;
    private final UserRepository users;
    public EventService(EventRepository events, UserRepository users) {
        this.events = events; this.users = users;
    }

    public List<EventResponse> published() {
        return events.findByStatusOrderByEventDateAsc(EventStatus.PUBLISHED)
            .stream().map(EventResponse::from).toList();
    }

    public EventResponse get(Long id) {
        Event e = events.findById(id).orElseThrow(() -> new IllegalArgumentException("Event not found"));
        return EventResponse.from(e);
    }

    public List<EventResponse> mine(String email) {
        return events.findByOrganiserEmailOrderByEventDateDesc(email)
            .stream().map(EventResponse::from).toList();
    }

    @Transactional
    public EventResponse create(EventRequest request, String email) {
        Event e = new Event();
        e.setTitle(request.title()); e.setDescription(request.description());
        e.setLocation(request.location()); e.setEventDate(request.eventDate());
        e.setCapacity(request.capacity()); e.setAvailableSeats(request.capacity());
        e.setOrganiser(users.findByEmail(email).orElseThrow());
        return EventResponse.from(events.save(e));
    }

    @Transactional
    public EventResponse update(Long id, EventRequest request, String email, boolean admin) {
        Event e = events.findByIdForUpdate(id).orElseThrow(() -> new IllegalArgumentException("Event not found"));
        checkOwner(e, email, admin);
        int booked = e.getCapacity() - e.getAvailableSeats();
        if (request.capacity() < booked) throw new IllegalArgumentException("Capacity cannot be lower than current confirmed bookings");
        e.setTitle(request.title()); e.setDescription(request.description());
        e.setLocation(request.location()); e.setEventDate(request.eventDate());
        e.setCapacity(request.capacity()); e.setAvailableSeats(request.capacity() - booked);
        return EventResponse.from(e);
    }

    @Transactional
    public EventResponse publish(Long id, String email, boolean admin) {
        Event e = events.findByIdForUpdate(id).orElseThrow(() -> new IllegalArgumentException("Event not found"));
        checkOwner(e, email, admin);
        e.setStatus(EventStatus.PUBLISHED);
        return EventResponse.from(e);
    }

    @Transactional
    public void delete(Long id, String email, boolean admin) {
        Event e = events.findByIdForUpdate(id).orElseThrow(() -> new IllegalArgumentException("Event not found"));
        checkOwner(e, email, admin);
        e.setStatus(EventStatus.CANCELLED);
    }

    private void checkOwner(Event e, String email, boolean admin) {
        if (!admin && !e.getOrganiser().getEmail().equals(email))
            throw new org.springframework.security.access.AccessDeniedException("You can manage only your own events");
    }
}
