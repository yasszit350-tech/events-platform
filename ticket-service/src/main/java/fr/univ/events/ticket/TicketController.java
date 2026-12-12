package fr.univ.events.ticket;
import java.util.List; import org.springframework.web.bind.annotation.*;
@RestController @RequestMapping("/api/tickets") public class TicketController {
 private final TicketRepository repository; public TicketController(TicketRepository r){repository=r;}
 public record TicketResponse(Long id,Long bookingId,Long eventId,String customerEmail,java.time.Instant issuedAt){}
 @GetMapping public List<TicketResponse> all(){return repository.findAll().stream().map(this::dto).toList();}
 @GetMapping("/{id}") public TicketResponse get(@PathVariable Long id){return repository.findById(id).map(this::dto).orElseThrow(()->new org.springframework.web.server.ResponseStatusException(org.springframework.http.HttpStatus.NOT_FOUND));}
 private TicketResponse dto(Ticket t){return new TicketResponse(t.getId(),t.getBookingId(),t.getEventId(),t.getCustomerEmail(),t.getIssuedAt());}
}
