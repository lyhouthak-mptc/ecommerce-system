package co.istad.lyhout.ecommerce.order.domain.port.ouput.repository;

import co.istad.haklyhout.ecommerce.domain.valueobject.OrderId;
import co.istad.lyhout.ecommerce.order.domain.entity.Order;

import java.util.Optional;

public interface OrderRepository {

    Order saveOrder(Order order);

    Optional<Order> findById(OrderId orderId);
}
