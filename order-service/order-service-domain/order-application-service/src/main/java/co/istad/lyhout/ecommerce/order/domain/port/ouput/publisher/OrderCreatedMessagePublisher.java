package co.istad.lyhout.ecommerce.order.domain.port.ouput.publisher;

import co.istad.haklyhout.ecommerce.domain.event.publisher.DomainEventPublisher;
import co.istad.lyhout.ecommerce.order.domain.event.OrderCreatedEvent;

public interface OrderCreatedMessagePublisher
        extends DomainEventPublisher<OrderCreatedEvent> {

}
