package fr.univ.events.booking;
import jakarta.persistence.*; import java.time.Instant;
@Entity @Table(name="bookings") public class Booking {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
 @Column(name="event_id",nullable=false) private Long eventId;
 @Column(name="customer_email",nullable=false,length=180) private String customerEmail;
 @Column(nullable=false) private Instant createdAt;
 protected Booking(){} public Booking(Long eventId,String email){this.eventId=eventId;this.customerEmail=email;this.createdAt=Instant.now();}
 public Long getId(){return id;} public Long getEventId(){return eventId;} public String getCustomerEmail(){return customerEmail;} public Instant getCreatedAt(){return createdAt;}
}
