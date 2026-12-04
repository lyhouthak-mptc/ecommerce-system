package co.istad.lyhout.ecommerce.payment.messaging.publisher;

import co.istad.haklyhout.ecommerce.rocketmq.model.PaymentResponseModel;
import co.istad.haklyhout.ecommerce.rocketmq.producer.RocketMQProducer;
import co.istad.lyhout.ecommerce.payment.domain.entity.Payment;
import co.istad.lyhout.ecommerce.payment.domain.event.PaymentEvent;
import co.istad.lyhout.ecommerce.payment.domain.ports.output.publisher.PaymentMessagePublisher;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.rocketmq.common.message.MessageConst;
import org.springframework.messaging.Message;
import org.springframework.messaging.support.MessageBuilder;
import org.springframework.stereotype.Component;

@Component
@Slf4j
@RequiredArgsConstructor
public class PaymentRocketMQPublisher implements PaymentMessagePublisher {

    public static final String TOPIC = "ecommerce_payment";

    private final RocketMQProducer rocketMQProducer;

    @Override
    public void publish(PaymentEvent domainEvent) {
        Payment payment = domainEvent.getPayment();
        String orderId = payment.getOrderId().value().toString();
        // Tag by status: completed | failed | cancelled
        String tag = payment.getPaymentStatus().name().toLowerCase();

        // Map domain event - PaymentEvent to contract model
        PaymentResponseModel paymentResponseModel = PaymentResponseModel.builder()
                .paymentId(payment.getId().value().toString())
                .orderId(orderId)
                .customerId(payment.getCustomerId().value().toString())
                .price(payment.getPrice().getAmount())
                .paymentStatus(payment.getPaymentStatus().name())
                .createdAt(domainEvent.getCreatedAt().toString())
                .failureMessages(domainEvent.getFailureMessages())
                .build();

        Message<PaymentResponseModel> message = MessageBuilder.withPayload(paymentResponseModel)
                .setHeader(MessageConst.PROPERTY_TAGS, tag)
                .setHeader(MessageConst.PROPERTY_KEYS, orderId)
                .build();

        // Send message
        rocketMQProducer.send(TOPIC, tag, message);

        log.info("Payment event published [{}]: orderId={}", tag, orderId);
    }
}
