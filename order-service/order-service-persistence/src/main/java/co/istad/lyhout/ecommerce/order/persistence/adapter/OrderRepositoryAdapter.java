package co.istad.lyhout.ecommerce.order.persistence.adapter;

import co.istad.haklyhout.ecommerce.domain.valueobject.OrderId;
import co.istad.lyhout.ecommerce.order.domain.entity.Order;
import co.istad.lyhout.ecommerce.order.domain.exception.OrderDomainException;
import co.istad.lyhout.ecommerce.order.domain.port.ouput.repository.OrderRepository;
import co.istad.lyhout.ecommerce.order.persistence.entity.OrderEntity;
import co.istad.lyhout.ecommerce.order.persistence.mapper.OrderPersistenceMapper;
import co.istad.lyhout.ecommerce.order.persistence.repository.OrderJpaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
@RequiredArgsConstructor
public class OrderRepositoryAdapter implements OrderRepository {

    private final OrderJpaRepository orderJpaRepository;
    private final OrderPersistenceMapper orderPersistenceMapper;

    @Override
    public Order saveOrder(Order order) {
        // Map Order to OrderEntity
        OrderEntity orderEntity = orderPersistenceMapper.orderToOrderEntity(order);

        orderEntity.getOrderAddress().setOrder(orderEntity);
        orderEntity.getItems()
                .forEach(orderItemEntity -> orderItemEntity.setOrder(orderEntity));

        // Save into database
        OrderEntity savedOrderEntity = orderJpaRepository.save(orderEntity);
        // Map OrderEntity to Order
        return orderPersistenceMapper.orderEntityToOrder(savedOrderEntity);
    }

    @Override
    public Optional<Order> findOrderById(OrderId orderId) {
        return orderJpaRepository.findById(orderId.value())
                .map(orderPersistenceMapper::orderEntityToOrder);
    }

    @Override
    public void updateOrderStatus(Order order) {
        // Update only the changed columns, so address/items are not re-created
        OrderEntity orderEntity = orderJpaRepository.findById(order.getId().value())
                .orElseThrow(() -> new OrderDomainException("Could not find order with ID: " + order.getId().value()));
        orderEntity.setOrderStatus(order.getOrderStatus());
        orderEntity.setFailureMessages(orderPersistenceMapper.mapFailureMessages(order.getFailureMessages()));
        orderJpaRepository.save(orderEntity);
    }

}
