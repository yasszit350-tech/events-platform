package fr.univ.events.booking;
import java.time.Instant; import java.util.List;
import org.springframework.http.HttpStatus; import org.springframework.web.bind.annotation.*;
@RestController @RequestMapping("/api/bookings") public class BookingController {
 private final BookingRepository repository; private final BookingService service;
 public BookingController(BookingRepository repository,BookingService service){this.repository=repository;this.service=service;}
 public record CreateBookingRequest(Long eventId,String customerEmail){}
 public record EventInfo(Long id,String title,String venue,java.time.LocalDateTime startsAt,int capacity){}
 public record BookingResponse(Long id,Long eventId,String customerEmail,Instant createdAt){}
 public record BookingCreated(Long bookingId,Long eventId,String customerEmail,Instant createdAt){}
 @PostMapping @ResponseStatus(HttpStatus.CREATED) public BookingResponse create(@RequestBody CreateBookingRequest req,@RequestHeader("Authorization") String authorization){return dto(service.create(req.eventId(),req.customerEmail(),authorization));}
 @GetMapping public List<BookingResponse> all(){return repository.findAll().stream().map(this::dto).toList();}
 private BookingResponse dto(Booking b){return new BookingResponse(b.getId(),b.getEventId(),b.getCustomerEmail(),b.getCreatedAt());}
}
