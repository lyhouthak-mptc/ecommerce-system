package co.istad.haklyhout.ecommerce.rocketmq.model;

import lombok.Builder;

import java.math.BigDecimal;
import java.util.List;

// Contract published by payment-service after processing a payment request
@Builder
public record PaymentResponseModel(
        String paymentId,
        String orderId,
        String customerId,
        BigDecimal price,
        String paymentStatus,       // COMPLETED, FAILED, CANCELLED
        String createdAt,           // ISO-8601
        List<String> failureMessages
) {
}
