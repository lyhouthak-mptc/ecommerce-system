package co.istad.lyhout.ecommerce.order.domain.dto;

import co.istad.haklyhout.ecommerce.domain.valueobject.PaymentStatus;

import java.util.List;
import java.util.UUID;

public record PaymentResponseCommand(
        UUID orderId,
        UUID paymentId,
        PaymentStatus paymentStatus,
        List<String> failureMessages
) {
}
