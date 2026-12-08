package co.istad.lyhout.ecommerce.notification.consumer;

import co.istad.lyhout.ecommerce.notification.dto.NotificationDto;
import co.istad.haklyhout.ecommerce.rocketmq.consumer.RocketMQConsumer;
import co.istad.haklyhout.ecommerce.rocketmq.model.PaymentRequestModel;
import lombok.extern.slf4j.Slf4j;
import org.apache.rocketmq.spring.annotation.RocketMQMessageListener;
import org.apache.rocketmq.spring.core.RocketMQListener;
import org.springframework.messaging.Message;
import org.springframework.stereotype.Component;
import tools.jackson.databind.json.JsonMapper;

@Slf4j
@Component
@RocketMQMessageListener(
        topic = "ecommerce_order",
        consumerGroup = "${spring.application.name}-group"
)
public class NotificationV2Consumer extends RocketMQConsumer<PaymentRequestModel> {

    protected NotificationV2Consumer(JsonMapper jsonMapper) {
        super(jsonMapper);
    }

    @Override
    protected void handle(Message<PaymentRequestModel> message) {
        log.info("Received payment request model: {} = {}",
                message.getPayload().orderId(),
                message.getPayload().customerId());
    }

}
