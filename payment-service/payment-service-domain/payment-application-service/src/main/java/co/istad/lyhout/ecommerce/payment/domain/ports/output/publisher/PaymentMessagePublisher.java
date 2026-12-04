package co.istad.lyhout.ecommerce.payment.domain.ports.output.publisher;

import co.istad.haklyhout.ecommerce.domain.event.publisher.DomainEventPublisher;
import co.istad.lyhout.ecommerce.payment.domain.event.PaymentEvent;

// Output port: publishes payment result (completed / failed / cancelled) to other services
public interface PaymentMessagePublisher extends DomainEventPublisher<PaymentEvent> {
}
