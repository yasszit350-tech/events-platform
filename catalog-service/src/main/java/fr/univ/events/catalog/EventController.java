package fr.univ.events.catalog;
import java.time.LocalDateTime; import java.util.List;
import org.springframework.http.HttpStatus; import org.springframework.web.bind.annotation.*; import org.springframework.web.server.ResponseStatusException;
@RestController @RequestMapping("/api/events") public class EventController {
 private final EventRepository repository; public EventController(EventRepository repository){this.repository=repository;}
 public record EventRequest(String title,String venue,LocalDateTime startsAt,int capacity) {}
 public record EventResponse(Long id,String title,String venue,LocalDateTime startsAt,int capacity) {}
 @GetMapping public List<EventResponse> all(){return repository.findAll().stream().map(this::dto).toList();}
 @GetMapping("/{id}") public EventResponse get(@PathVariable Long id){return dto(repository.findById(id).orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND,"Événement introuvable")));}
 @PostMapping @ResponseStatus(HttpStatus.CREATED) public EventResponse create(@RequestBody EventRequest r){if(r.capacity()<1||r.title()==null||r.title().isBlank()||r.venue()==null||r.startsAt()==null)throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Données invalides"); return dto(repository.save(new Event(r.title(),r.venue(),r.startsAt(),r.capacity())));}
 private EventResponse dto(Event e){return new EventResponse(e.getId(),e.getTitle(),e.getVenue(),e.getStartsAt(),e.getCapacity());}
}
