package fr.univ.events.ticket;
import jakarta.persistence.*; import java.time.Instant;
@Entity @Table(name="tickets") public class Ticket {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
 @Column(name="booking_id",nullable=false,unique=true) private Long bookingId;
 @Column(name="event_id",nullable=false) private Long eventId;
 @Column(name="customer_email",nullable=false,length=180) private String customerEmail;
 @Column(name="issued_at",nullable=false) private Instant issuedAt;
 protected Ticket(){} public Ticket(Long bookingId,Long eventId,String email,Instant issuedAt){this.bookingId=bookingId;this.eventId=eventId;this.customerEmail=email;this.issuedAt=issuedAt;}
 public Long getId(){return id;} public Long getBookingId(){return bookingId;} public Long getEventId(){return eventId;} public String getCustomerEmail(){return customerEmail;} public Instant getIssuedAt(){return issuedAt;}
}
