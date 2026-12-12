package fr.univ.events.booking;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import org.springframework.web.server.ResponseStatusException;

@Service
public class BookingService {
  private final BookingRepository repository;
  private final RestClient catalog;
  private final RabbitTemplate rabbit;
  private final ObjectMapper mapper;
  @Value("${app.rabbit.booking-queue}") String queue;

  public BookingService(BookingRepository repository, RestClient.Builder builder,
      @Value("${app.catalog.url}") String catalogUrl, RabbitTemplate rabbit, ObjectMapper mapper) {
    this.repository = repository;
    this.catalog = builder.baseUrl(catalogUrl).build();
    this.rabbit = rabbit;
    this.mapper = mapper;
  }

  public Booking create(Long eventId, String email, String authorization) {
    if (eventId == null || email == null || !email.contains("@"))
      throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Données invalides");
    try {
      catalog.get().uri("/api/events/{id}", eventId).header("Authorization", authorization)
          .retrieve().body(BookingController.EventInfo.class);
    } catch (Exception e) {
      throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Événement indisponible ou introuvable");
    }
    Booking saved = repository.save(new Booking(eventId, email));
    try {
      rabbit.convertAndSend(queue, mapper.writeValueAsString(new BookingController.BookingCreated(
          saved.getId(), saved.getEventId(), saved.getCustomerEmail(), saved.getCreatedAt())));
    } catch (JsonProcessingException e) {
      throw new IllegalStateException("Impossible de publier la réservation", e);
    }
    return saved;
  }
}
