package co.istad.ecommerce.notification;

import co.istad.ecommerce.notification.dto.NotificationDto;
import lombok.RequiredArgsConstructor;
import org.apache.rocketmq.common.message.MessageConst;
import org.apache.rocketmq.spring.core.RocketMQTemplate;
import org.springframework.http.HttpStatus;
import org.springframework.messaging.Message;
import org.springframework.messaging.support.MessageBuilder;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/notification")
@RequiredArgsConstructor
public class NotificationController {

    private final RocketMQTemplate rocketMQTemplate;

    @ResponseStatus(HttpStatus.CREATED)
    @PostMapping
    public NotificationDto send(@RequestBody NotificationRequest request) {
        NotificationDto notificationDto = new NotificationDto();
        notificationDto.setKey(UUID.randomUUID());
        notificationDto.setMessage(request.message());

        Message<NotificationDto> message = MessageBuilder.withPayload(notificationDto)
                .setHeader(MessageConst.PROPERTY_KEYS, notificationDto.getKey().toString())
                .setHeader(MessageConst.PROPERTY_TAGS, "created")
                .build();

        // destination format: "topic:tag"
        rocketMQTemplate.send("notification-topic:created", message);

        return notificationDto;
    }
}
