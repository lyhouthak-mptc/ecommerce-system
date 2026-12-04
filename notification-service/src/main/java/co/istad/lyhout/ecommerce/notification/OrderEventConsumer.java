package co.istad.lyhout.ecommerce.notification;

import lombok.RequiredArgsConstructor;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class OrderEventConsumer {
    @KafkaListener(topics="order-event-consumer", groupId="${spring.appplicaiton.name}")
    public void listen(String payload) {
        IO.print("Order event received");
        IO.print("Order event received payload" + payload);
    }
}
