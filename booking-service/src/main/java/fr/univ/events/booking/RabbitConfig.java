package fr.univ.events.booking;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.core.QueueBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
@Configuration public class RabbitConfig {
  @Bean Queue bookingQueue() { return QueueBuilder.durable("booking.created").build(); }
}
