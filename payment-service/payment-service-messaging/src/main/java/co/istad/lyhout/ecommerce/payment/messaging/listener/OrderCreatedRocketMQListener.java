package co.istad.lyhout.ecommerce.payment.messaging.listener;

import co.istad.haklyhout.ecommerce.rocketmq.consumer.RocketMQConsumer;
import co.istad.haklyhout.ecommerce.rocketmq.model.PaymentRequestModel;
import co.istad.lyhout.ecommerce.payment.domain.dto.CreatePaymentCommand;
import co.istad.lyhout.ecommerce.payment.domain.dto.CreatePaymentResult;
import co.istad.lyhout.ecommerce.payment.domain.usecase.CreatePaymentUseCase;
import lombok.extern.slf4j.Slf4j;
import org.apache.rocketmq.spring.annotation.RocketMQMessageListener;
import org.springframework.messaging.Message;
import org.springframework.stereotype.Component;
import tools.jackson.databind.json.JsonMapper;

import java.util.UUID;

// Consumes "ecommerce_order:created" published by order-service when POST /api/v1/orders succeeds
@Slf4j
@Component
@RocketMQMessageListener(
        topic = "ecommerce_order",
        selectorExpression = "created",
        consumerGroup = "${spring.application.name}-group"
)
public class OrderCreatedRocketMQListener extends RocketMQConsumer<PaymentRequestModel> {

    private final CreatePaymentUseCase createPaymentUseCase;

    public OrderCreatedRocketMQListener(JsonMapper jsonMapper,
                                        CreatePaymentUseCase createPaymentUseCase) {
        super(jsonMapper);
        this.createPaymentUseCase = createPaymentUseCase;
    }

    @Override
    protected void handle(Message<PaymentRequestModel> message) {
        PaymentRequestModel payload = message.getPayload();
        log.info("Received order [created]: orderId={}, customerId={}, price={}",
                payload.orderId(), payload.customerId(), payload.price());

        // Malformed message (e.g. old contract without price): retrying won't fix it, so log and ack
        CreatePaymentCommand command;
        try {
            if (payload.price() == null) {
                throw new IllegalArgumentException("price is missing");
            }
            command = new CreatePaymentCommand(
                    UUID.fromString(payload.orderId()),
                    UUID.fromString(payload.customerId()),
                    payload.price()
            );
        } catch (IllegalArgumentException | NullPointerException e) {
            log.error("Skipping invalid order [created] message {}: {}", payload, e.getMessage());
            return;
        }

        // Any exception thrown here => RocketMQ retries, then DLQ
        CreatePaymentResult result = createPaymentUseCase.execute(command);
        log.info("Payment processed for orderId={}: status={}", payload.orderId(), result.paymentStatus());
    }
}
