package co.istad.lyhout.ecommerce.notification.controller;

import co.istad.haklyhout.ecommerce.rocketmq.producer.RocketMQProducer;
import co.istad.lyhout.ecommerce.notification.NotificationRequest;
import co.istad.lyhout.ecommerce.notification.dto.NotificationDto;
import lombok.RequiredArgsConstructor;
import org.apache.rocketmq.common.message.MessageConst;
import org.springframework.http.HttpStatus;
import org.springframework.messaging.Message;
import org.springframework.messaging.support.MessageBuilder;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/notifications")
@RequiredArgsConstructor
public class NotificationController {

    private final RocketMQProducer rocketMQProducer;

    @ResponseStatus(HttpStatus.CREATED)
    @PostMapping
    public NotificationDto send(@RequestBody NotificationRequest request) {
        NotificationDto notificationDto = NotificationDto.builder()
                .key(UUID.randomUUID())
                .message(request.message())
                .build();

        Message<NotificationDto> message = MessageBuilder.withPayload(notificationDto)
                .setHeader(MessageConst.PROPERTY_KEYS, notificationDto.getKey().toString())
                .setHeader(MessageConst.PROPERTY_TAGS, "created")
                .build();

        rocketMQProducer.send("ecommerce_notification", "created", message);

        return notificationDto;
    }
}
