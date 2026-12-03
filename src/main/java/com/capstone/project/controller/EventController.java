package com.capstone.project.controller;

import java.util.List;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import com.capstone.project.dto.EventRequest;
import com.capstone.project.dto.EventResponse;
import com.capstone.project.service.EventService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/events")
public class EventController {
    private final EventService service;
    public EventController(EventService service) { this.service = service; }

    @GetMapping
    public List<EventResponse> published() { return service.published(); }

    @GetMapping("/{id}")
    public EventResponse get(@PathVariable Long id) { return service.get(id); }

    @GetMapping("/organiser/mine")
    @PreAuthorize("hasAnyRole('ORGANISER','SUPER_ADMIN')")
    public List<EventResponse> mine(Authentication auth) { return service.mine(auth.getName()); }

    @PostMapping
    @PreAuthorize("hasAnyRole('ORGANISER','SUPER_ADMIN')")
    public EventResponse create(@Valid @RequestBody EventRequest request, Authentication auth) {
        return service.create(request, auth.getName());
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('ORGANISER','SUPER_ADMIN')")
    public EventResponse update(@PathVariable Long id, @Valid @RequestBody EventRequest request,
                                Authentication auth) {
        return service.update(id, request, auth.getName(), isAdmin(auth));
    }

    @PatchMapping("/{id}/publish")
    @PreAuthorize("hasAnyRole('ORGANISER','SUPER_ADMIN')")
    public EventResponse publish(@PathVariable Long id, Authentication auth) {
        return service.publish(id, auth.getName(), isAdmin(auth));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('ORGANISER','SUPER_ADMIN')")
    public void cancel(@PathVariable Long id, Authentication auth) {
        service.delete(id, auth.getName(), isAdmin(auth));
    }

    private boolean isAdmin(Authentication auth) {
        return auth.getAuthorities().stream().anyMatch(a -> a.getAuthority().equals("ROLE_SUPER_ADMIN"));
    }
}
