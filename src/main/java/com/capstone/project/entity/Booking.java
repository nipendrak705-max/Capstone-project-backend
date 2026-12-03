package com.capstone.project.entity;

import java.time.LocalDateTime;
import jakarta.persistence.*;

@Entity
@Table(name = "bookings",
       uniqueConstraints = @UniqueConstraint(name = "uk_booking_user_event", columnNames = {"user_id", "event_id"}))
public class Booking {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private User participant;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "event_id", nullable = false)
    private Event event;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private BookingStatus status = BookingStatus.CONFIRMED;

    @Column(nullable = false)
    private LocalDateTime bookingDate;

    @PrePersist
    void onCreate() { bookingDate = LocalDateTime.now(); }

    public Long getId() { return id; }
    public User getParticipant() { return participant; }
    public Event getEvent() { return event; }
    public BookingStatus getStatus() { return status; }
    public LocalDateTime getBookingDate() { return bookingDate; }
    public void setParticipant(User participant) { this.participant = participant; }
    public void setEvent(Event event) { this.event = event; }
    public void setStatus(BookingStatus status) { this.status = status; }
}
