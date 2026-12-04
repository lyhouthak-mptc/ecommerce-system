package co.istad.lyhout.ecommerce.order.messaging.listener;

import co.istad.haklyhout.ecommerce.domain.valueobject.PaymentStatus;
import co.istad.haklyhout.ecommerce.rocketmq.consumer.RocketMQConsumer;
import co.istad.haklyhout.ecommerce.rocketmq.model.PaymentResponseModel;
import co.istad.lyhout.ecommerce.order.domain.dto.PaymentResponseCommand;
import co.istad.lyhout.ecommerce.order.domain.exception.OrderDomainException;
import co.istad.lyhout.ecommerce.order.domain.usecase.UpdateOrderPaymentStatusUseCase;
import lombok.extern.slf4j.Slf4j;
import org.apache.rocketmq.spring.annotation.RocketMQMessageListener;
import org.springframework.messaging.Message;
import org.springframework.stereotype.Component;
import tools.jackson.databind.json.JsonMapper;

import java.util.UUID;

// Consumes "ecommerce_payment" published by payment-service after processing an order's payment
@Slf4j
@Component
@RocketMQMessageListener(
        topic = "ecommerce_payment",
        selectorExpression = "completed || failed || cancelled",
        consumerGroup = "${spring.application.name}-payment-response-group"
)
public class PaymentResponseRocketMQListener extends RocketMQConsumer<PaymentResponseModel> {

    private final UpdateOrderPaymentStatusUseCase updateOrderPaymentStatusUseCase;

    public PaymentResponseRocketMQListener(JsonMapper jsonMapper,
                                           UpdateOrderPaymentStatusUseCase updateOrderPaymentStatusUseCase) {
        super(jsonMapper);
        this.updateOrderPaymentStatusUseCase = updateOrderPaymentStatusUseCase;
    }

    @Override
    protected void handle(Message<PaymentResponseModel> message) {
        PaymentResponseModel payload = message.getPayload();
        log.info("Received payment [{}]: orderId={}, paymentId={}",
                payload.paymentStatus(), payload.orderId(), payload.paymentId());

        // Malformed message: retrying won't fix it, so log and ack
        PaymentResponseCommand command;
        try {
            command = new PaymentResponseCommand(
                    UUID.fromString(payload.orderId()),
                    payload.paymentId() == null ? null : UUID.fromString(payload.paymentId()),
                    PaymentStatus.valueOf(payload.paymentStatus()),
                    payload.failureMessages()
            );
        } catch (IllegalArgumentException | NullPointerException e) {
            log.error("Skipping invalid payment message {}: {}", payload, e.getMessage());
            return;
        }

        try {
            updateOrderPaymentStatusUseCase.execute(command);
        } catch (OrderDomainException e) {
            // Order not found may be a race (retry helps); invalid state transition won't be fixed by retry
            if (e.getMessage() != null && e.getMessage().startsWith("Could not find order")) {
                throw e;
            }
            log.error("Could not apply payment result to order {}: {}", payload.orderId(), e.getMessage());
        }
    }
}
