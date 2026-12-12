package fr.univ.events.catalog;
import jakarta.persistence.*; import java.time.LocalDateTime;
@Entity @Table(name="events") public class Event {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
 @Column(nullable=false,length=120) private String title;
 @Column(nullable=false,length=120) private String venue;
 @Column(nullable=false) private LocalDateTime startsAt;
 @Column(nullable=false) private int capacity;
 protected Event() {}
 public Event(String title,String venue,LocalDateTime startsAt,int capacity){this.title=title;this.venue=venue;this.startsAt=startsAt;this.capacity=capacity;}
 public Long getId(){return id;} public String getTitle(){return title;} public String getVenue(){return venue;} public LocalDateTime getStartsAt(){return startsAt;} public int getCapacity(){return capacity;}
}
