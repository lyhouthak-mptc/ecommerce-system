package co.istad.lyhout.ecommerce.order.persistence.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@Entity
@Table(name = "order_addresses")
public class OrderAddressEntity {
    @Id
    private UUID id;
    private String street;
    private String postalCode;
    private String city;

    // Owning side: order_addresses.order_id -> orders.id
    @OneToOne
    @JoinColumn(name = "order_id", unique = true)
    private OrderEntity order;
}
