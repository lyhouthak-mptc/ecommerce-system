package co.istad.lyhout.ecommerce.order.domain.usecase;

import co.istad.haklyhout.ecommerce.domain.valueobject.OrderId;
import co.istad.haklyhout.ecommerce.domain.valueobject.OrderStatus;
import co.istad.lyhout.ecommerce.order.domain.dto.PaymentResponseCommand;
import co.istad.lyhout.ecommerce.order.domain.entity.Order;
import co.istad.lyhout.ecommerce.order.domain.exception.OrderDomainException;
import co.istad.lyhout.ecommerce.order.domain.port.ouput.repository.OrderRepository;
import co.istad.lyhout.ecommerce.order.domain.service.OrderDomainService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

// Reacts to payment-service result and moves the order through its state machine
@Component
@Slf4j
@RequiredArgsConstructor
public class UpdateOrderPaymentStatusUseCase {

    private final OrderDomainService orderDomainService;
    private final OrderRepository orderRepository;

    @Transactional
    public void execute(PaymentResponseCommand command) {
        log.info("executing UpdateOrderPaymentStatusUseCase: {}", command);

        Order order = orderRepository.findOrderById(new OrderId(command.orderId()))
                .orElseThrow(() -> new OrderDomainException("Could not find order with ID: " + command.orderId()));

        switch (command.paymentStatus()) {
            case COMPLETED -> {
                // Idempotency: duplicate delivery of an already-applied result
                if (order.getOrderStatus() != OrderStatus.PENDING) {
                    log.info("Order {} already in status {}, skip pay", command.orderId(), order.getOrderStatus());
                    return;
                }
                orderDomainService.payOrder(order);   // PENDING -> PAID
            }
            case FAILED, CANCELLED -> {
                if (order.getOrderStatus() == OrderStatus.CANCELLED) {
                    log.info("Order {} already CANCELLED, skip cancel", command.orderId());
                    return;
                }
                List<String> failureMessages = command.failureMessages() == null
                        ? new ArrayList<>()
                        : new ArrayList<>(command.failureMessages());
                orderDomainService.cancelOrder(order, failureMessages);   // PENDING/CANCELLING -> CANCELLED
            }
        }

        orderRepository.updateOrderStatus(order);
        log.info("Order {} status updated to {}", command.orderId(), order.getOrderStatus());
    }

}
