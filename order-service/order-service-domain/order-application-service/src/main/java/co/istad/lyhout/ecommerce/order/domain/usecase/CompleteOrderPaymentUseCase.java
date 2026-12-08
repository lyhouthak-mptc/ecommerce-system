package co.istad.lyhout.ecommerce.order.domain.usecase;

import co.istad.haklyhout.ecommerce.domain.valueobject.OrderId;
import co.istad.lyhout.ecommerce.order.domain.dto.CompleteOrderPaymentCommand;
import co.istad.lyhout.ecommerce.order.domain.entity.Order;
import co.istad.lyhout.ecommerce.order.domain.event.OrderPaidEvent;
import co.istad.lyhout.ecommerce.order.domain.exception.OrderDomainException;
import co.istad.lyhout.ecommerce.order.domain.port.ouput.repository.OrderRepository;
import co.istad.lyhout.ecommerce.order.domain.service.OrderDomainService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
@Slf4j
@RequiredArgsConstructor
public class CompleteOrderPaymentUseCase {

    private final OrderRepository orderRepository;
    private final OrderDomainService orderDomainService;

    public void execute(CompleteOrderPaymentCommand completeOrderPaymentCommand) {
        log.info("Complete order payment");
        Order order = orderRepository.findById(new OrderId(UUID.fromString(completeOrderPaymentCommand.orderId())))
                .orElseThrow(() -> new OrderDomainException("Order could not be found!"));
        OrderPaidEvent orderPaidEvent = orderDomainService.payOrder(order);
        log.info("Order paid event: {}", orderPaidEvent);
        orderRepository.saveOrder(order);
    }

}
