package co.istad.lyhout.ecommerce.notification.consumer;

import co.istad.lyhout.ecommerce.notification.dto.NotificationDto;
import lombok.extern.slf4j.Slf4j;
import org.apache.rocketmq.spring.annotation.RocketMQMessageListener;
import org.apache.rocketmq.spring.annotation.SelectorType;
import org.apache.rocketmq.spring.core.RocketMQListener;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RocketMQMessageListener(
        topic = "ecommerce_notification",
        consumerGroup = "${spring.application.name}-group"
)
public class NotificationCreatedConsumer implements RocketMQListener<NotificationDto> {

    @Override
    public void onMessage(NotificationDto message) {
        log.info("Received notification [created]: key={}, message={}",
                message.getKey(),
                message.getMessage());
    }
}
