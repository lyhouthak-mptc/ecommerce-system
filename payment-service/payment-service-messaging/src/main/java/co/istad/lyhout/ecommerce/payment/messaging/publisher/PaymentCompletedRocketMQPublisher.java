package co.istad.lyhout.ecommerce.payment.messaging.publisher;

import co.istad.lyhout.ecommerce.payment.domain.event.PaymentCompletedEvent;
import co.istad.lyhout.ecommerce.payment.domain.ports.output.message.PaymentCompletedMessagePublisher;
import co.istad.lyhout.ecommerce.payment.messaging.mapper.PaymentMessagingMapper;
import co.istad.haklyhout.ecommerce.rocketmq.model.PaymentResponseModel;
import co.istad.haklyhout.ecommerce.rocketmq.producer.RocketMQProducer;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.rocketmq.common.message.MessageConst;
import org.springframework.messaging.Message;
import org.springframework.messaging.support.MessageBuilder;
import org.springframework.stereotype.Component;

@Component
@Slf4j
@RequiredArgsConstructor
public class PaymentCompletedRocketMQPublisher implements PaymentCompletedMessagePublisher {

    private final PaymentMessagingMapper paymentMessagingMapper;
    private final RocketMQProducer rocketMQProducer;

    @Override
    public void publish(PaymentCompletedEvent domainEvent) {
        PaymentResponseModel paymentResponseModel = paymentMessagingMapper.toPaymentResponseModel(domainEvent);
        log.info("Publishing payment completed event for order ID: {}", paymentResponseModel);
        Message<PaymentResponseModel> msgPayload = MessageBuilder.withPayload(paymentResponseModel)
                .setHeader(MessageConst.PROPERTY_TAGS, "completed")
                .setHeader(MessageConst.PROPERTY_KEYS, paymentResponseModel.paymentId())
                .build();
        rocketMQProducer.send("ecommerce_payment", "completed", msgPayload);
    }
}
