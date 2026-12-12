package com.example.booking_service.repository;

import com.example.booking_service.entity.Event;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDateTime;
import java.util.List;

public interface EventRepository extends JpaRepository<Event, Long> {

    List<Event> findAllByEventDateAfterOrderByEventDateAsc(LocalDateTime now);
}
