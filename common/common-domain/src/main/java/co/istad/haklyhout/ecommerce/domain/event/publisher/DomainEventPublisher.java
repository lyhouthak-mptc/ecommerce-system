package co.istad.haklyhout.ecommerce.domain.event.publisher;

import co.istad.haklyhout.ecommerce.domain.event.DomainEvent;

public interface DomainEventPublisher<T extends DomainEvent> {
    void publish(T domainEvent);
}
