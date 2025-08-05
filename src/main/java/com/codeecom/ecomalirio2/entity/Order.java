package com.codeecom.ecomalirio2.entity;

import com.codeecom.ecomalirio2.dto.OrderDto;
import com.codeecom.ecomalirio2.enums.OrderStatus;
import jakarta.persistence.*;
import lombok.Data;
import org.hibernate.annotations.OnDelete;
import org.hibernate.annotations.OnDeleteAction;

import java.util.Date;
import java.util.List;
import java.util.ArrayList;
import java.util.UUID;

@Entity
@Data
@Table(name = "orders")
public class Order {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String orderDescription;
    private Date date;
    private Long amount;
    private String address;
    private String payment;
    private Long totalAmount;
    private Long discount;
    private UUID trackingId;

    @Column(name = "order_status")
    private Integer rawOrderStatus; // ← se mapea directamente al número guardado

    @Transient
    private OrderStatus orderStatus; // ← se construye desde el número

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    @OnDelete(action = OnDeleteAction.CASCADE)
    private User user;

    @OneToMany(mappedBy = "order", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    private List<CartItems> cartItems = new ArrayList<>();

    public OrderDto getOrderDto() {
        OrderDto dto = new OrderDto();
        dto.setId(id);
        dto.setOrderDescription(orderDescription);
        dto.setAddress(address);
        dto.setTrackingId(trackingId != null ? trackingId.toString() : null);
        dto.setAmount(amount);
        dto.setDate(date);
        dto.setUserName(user.getName());
        dto.setUserId(user.getId());
        dto.setTotalAmount(totalAmount);
        dto.setDiscount(discount);
        dto.setPayment(payment);

        // Conversión segura del número → enum
        if (rawOrderStatus != null) {
            dto.setOrderStatus(OrderStatus.fromCode(rawOrderStatus));
        }

        return dto;
    }

    // Métodos extra si quieres trabajar con el enum directamente
    public void setOrderStatus(OrderStatus status) {
        this.rawOrderStatus = status.ordinal();
        this.orderStatus = status;
    }

    public OrderStatus getOrderStatus() {
        if (orderStatus == null && rawOrderStatus != null) {
            orderStatus = OrderStatus.fromCode(rawOrderStatus);
        }
        return orderStatus;
    }
}
