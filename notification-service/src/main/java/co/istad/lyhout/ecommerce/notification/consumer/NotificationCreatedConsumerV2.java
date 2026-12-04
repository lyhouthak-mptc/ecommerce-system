package co.istad.lyhout.ecommerce.notification.consumer;

import co.istad.haklyhout.ecommerce.rocketmq.consumer.RocketMQConsumer;
import co.istad.haklyhout.ecommerce.rocketmq.model.PaymentRequestModel;
import lombok.extern.slf4j.Slf4j;
import org.apache.rocketmq.spring.annotation.RocketMQMessageListener;
import org.springframework.messaging.Message;
import org.springframework.stereotype.Component;
import tools.jackson.databind.json.JsonMapper;

@Slf4j
@Component
@RocketMQMessageListener(
        topic = "ecommerce_order",
        consumerGroup = "${spring.application.name}-group"
)
public class NotificationCreatedConsumerV2 extends RocketMQConsumer<PaymentRequestModel> {

    public NotificationCreatedConsumerV2(JsonMapper jsonMapper) {
        super(jsonMapper);
    }

    @Override
    protected void handle(Message<PaymentRequestModel> message) {
        PaymentRequestModel payload = message.getPayload();
        log.info("Received order [created]: orderId={}, customerId={}",
                payload.orderId(),
                payload.customerId());
    }
}
