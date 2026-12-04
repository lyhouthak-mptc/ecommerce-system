package co.istad.lyhout.ecommerce.order.messaging.publisher;

import co.istad.haklyhout.ecommerce.rocketmq.model.PaymentRequestModel;
import co.istad.haklyhout.ecommerce.rocketmq.producer.RocketMQProducer;
import co.istad.lyhout.ecommerce.order.domain.event.OrderCreatedEvent;
import co.istad.lyhout.ecommerce.order.domain.port.ouput.publisher.OrderCreatedMessagePublisher;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.rocketmq.common.message.MessageConst;
import org.springframework.messaging.Message;
import org.springframework.messaging.support.MessageBuilder;
import org.springframework.stereotype.Component;

@Component
@Slf4j
@RequiredArgsConstructor
public class OrderCreatedRocketMQPublisher implements OrderCreatedMessagePublisher {

    private final RocketMQProducer rocketMQProducer;

    @Override
    public void publish(OrderCreatedEvent domainEvent) {
        String orderId = domainEvent.getOrder().getId().value().toString();

        // Map domain event - OrderCreatedEvent to contract model
        PaymentRequestModel paymentRequestModel = PaymentRequestModel.builder()
                .orderId(orderId)
                .customerId(domainEvent.getOrder().getCustomerId().value().toString())
                .price(domainEvent.getOrder().getPrice().getAmount())
                .build();
        Message<PaymentRequestModel> message = MessageBuilder.withPayload(paymentRequestModel)
                .setHeader(MessageConst.PROPERTY_TAGS, "created")
                .setHeader(MessageConst.PROPERTY_KEYS, orderId)
                .build();

        // Send message
        rocketMQProducer.send("ecommerce_order", "created", message);

        log.info("Order created event published: {}", domainEvent);
    }
}
