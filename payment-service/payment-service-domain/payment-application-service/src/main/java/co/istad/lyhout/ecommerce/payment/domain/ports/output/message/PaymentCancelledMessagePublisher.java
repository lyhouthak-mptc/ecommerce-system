package co.istad.lyhout.ecommerce.payment.domain.ports.output.message;

import co.istad.haklyhout.ecommerce.domain.event.publisher.DomainEventPublisher;
import co.istad.lyhout.ecommerce.payment.domain.event.PaymentCancelledEvent;

public interface PaymentCancelledMessagePublisher extends DomainEventPublisher<PaymentCancelledEvent> {
}
