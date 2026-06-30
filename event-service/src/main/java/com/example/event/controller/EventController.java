package com.example.event.controller;

import com.example.event.config.RabbitMQConfig;
import com.example.event.model.Event;
import com.example.event.model.Reservation;
import com.example.event.repository.EventRepository;
import com.example.event.repository.ReservationRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/api/events")
@RequiredArgsConstructor
public class EventController {

    private final EventRepository eventRepository;
    private final ReservationRepository reservationRepository;
    private final RabbitTemplate rabbitTemplate;

    @jakarta.annotation.PostConstruct
    public void seedData() {
        // Force refresh if old dummy data exists
        boolean hasOldData = eventRepository.findAll().stream()
                .anyMatch(
                        e -> e.getCategory() == null || e.getTitle().contains("2026") || e.getTitle().equals("string"));

        if (hasOldData) {
            reservationRepository.deleteAll();
            eventRepository.deleteAll();
        }

        if (eventRepository.count() == 0) {
            // TECH
            eventRepository.save(new Event(null, "Silicon Valley AI Expo",
                    "The premier gathering for neural network architects and cloud pioneers.",
                    "https://images.unsplash.com/photo-1485827404703-89b55fcc595e?auto=format&fit=crop&w=800&q=80",
                    java.time.LocalDate.now().plusMonths(2), 250, "Tech"));

            // MUSIC
            eventRepository.save(new Event(null, "Echoes of Tomorrow",
                    "An immersive electronic symphony featuring world-class DJs and light art.",
                    "https://images.unsplash.com/photo-1470225620780-dba8ba36b745?auto=format&fit=crop&w=800&q=80",
                    java.time.LocalDate.now().plusWeeks(3), 120, "Music"));

            // GALA
            eventRepository.save(new Event(null, "The Velvet Masquerade",
                    "An evening of mystery, fine dining, and orchestral excellence in the Grand Ballroom.",
                    "https://images.unsplash.com/photo-1533174072545-7a4b6ad7a6c3?auto=format&fit=crop&w=800&q=80",
                    java.time.LocalDate.now().plusMonths(1), 300, "Gala"));

            // WORKSHOP
            eventRepository.save(new Event(null, "System Design Masterclass",
                    "Deep-dive workshop on building resilient, multi-region reactive microservices.",
                    "https://images.unsplash.com/photo-1542744173-8e7e53415bb0?auto=format&fit=crop&w=800&q=80",
                    java.time.LocalDate.now().plusDays(15), 40, "Workshop"));

            // ANOTHER MUSIC
            eventRepository.save(new Event(null, "Acoustic Sunset Session",
                    "Intimate unplugged performances on the rooftop garden at dusk.",
                    "https://images.unsplash.com/photo-1501281668745-f7f57925c3b4?auto=format&fit=crop&w=800&q=80",
                    java.time.LocalDate.now().plusWeeks(2), 60, "Music"));

            // ANOTHER TECH
            eventRepository.save(new Event(null, "Cyber Security Summit",
                    "Critical insights into the next decade of zero-trust architecture.",
                    "https://images.unsplash.com/photo-1550751827-4bd374c3f58b?auto=format&fit=crop&w=800&q=80",
                    java.time.LocalDate.now().plusMonths(3), 180, "Tech"));
        }
    }

    @PostMapping
    public Event createEvent(@RequestBody Event event) {
        if (event == null)
            throw new IllegalArgumentException("Event cannot be null");
        return eventRepository.save(event);
    }

    @GetMapping
    public List<Event> getAllEvents() {
        return eventRepository.findAll();
    }

    @PostMapping("/reserve")
    public Reservation reserveEvent(@RequestParam Long userId, @RequestParam Long eventId) {
        if (userId == null || eventId == null)
            throw new IllegalArgumentException("User ID and Event ID are required");

        // 5-Reservation Limit Check
        long existingCount = reservationRepository.findByUserId(userId).size();
        if (existingCount >= 5) {
            throw new RuntimeException("Maximum of 5 reservations reached per user");
        }

        Event event = eventRepository.findById(eventId)
                .orElseThrow(() -> new RuntimeException("Event not found"));

        if (event.getAvailableSeats() == null || event.getAvailableSeats() <= 0) {
            throw new RuntimeException("No seats available");
        }

        event.setAvailableSeats(event.getAvailableSeats() - 1);
        eventRepository.save(event);

        Reservation reservation = Reservation.builder()
                .userId(userId)
                .eventId(eventId)
                .reservationDate(LocalDateTime.now())
                .build();

        Reservation savedReservation = reservationRepository.save(reservation);

        // Notify Messaging
        rabbitTemplate.convertAndSend(RabbitMQConfig.EXCHANGE, RabbitMQConfig.ROUTING_KEY,
                "Reservation confirmed for user " + userId + " at event " + event.getTitle());

        return savedReservation;
    }

    @GetMapping("/reservations/all")
    public List<Reservation> getAllReservations() {
        return reservationRepository.findAll();
    }

    @GetMapping("/reservations/user/{userId}")
    public List<Reservation> getUserReservations(@PathVariable Long userId) {
        return reservationRepository.findByUserId(userId);
    }
}
