package fr.univ.events.ticket;
import com.fasterxml.jackson.databind.ObjectMapper; import org.springframework.amqp.rabbit.annotation.RabbitListener; import org.springframework.stereotype.Component;
@Component public class BookingListener {
 private final TicketRepository repository; private final ObjectMapper mapper;
 public BookingListener(TicketRepository repository,ObjectMapper mapper){this.repository=repository;this.mapper=mapper;}
 public record BookingCreated(Long bookingId,Long eventId,String customerEmail,java.time.Instant createdAt){}
 @RabbitListener(queues="${app.rabbit.booking-queue}") public void receive(String json)throws Exception{
   BookingCreated event=mapper.readValue(json,BookingCreated.class);
   if(repository.findByBookingId(event.bookingId()).isEmpty())repository.save(new Ticket(event.bookingId(),event.eventId(),event.customerEmail(),java.time.Instant.now()));
 }
}
