package com.capstone.project.repository;

import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import com.capstone.project.entity.Booking;

public interface BookingRepository extends JpaRepository<Booking, Long> {
    Optional<Booking> findByParticipantEmailAndEventId(String email, Long eventId);
    List<Booking> findByParticipantEmailOrderByBookingDateDesc(String email);
    List<Booking> findByEventIdOrderByBookingDateDesc(Long eventId);
    long countByStatus(com.capstone.project.entity.BookingStatus status);
    long countByEventOrganiserEmailAndStatus(String email,com.capstone.project.entity.BookingStatus status);
}
