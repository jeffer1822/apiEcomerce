package com.codeecom.ecomalirio2.entity;

import com.codeecom.ecomalirio2.dto.CartItemsDto;
import jakarta.persistence.*;
import lombok.Data;
import org.hibernate.annotations.OnDelete;
import org.hibernate.annotations.OnDeleteAction;



@Entity
@Data
public class CartItems {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Long price;

    private Long quantity;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "product_id", nullable = false)
    @OnDelete(action = OnDeleteAction.CASCADE)
    private Product product;


    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    @OnDelete(action = OnDeleteAction.CASCADE)
    private User user;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "order_id")
    private Order order;

    public CartItemsDto getCartDto() {
        CartItemsDto dto = new CartItemsDto();
        dto.setId(id);
        dto.setPrice(price);
        dto.setProductId(product.getId());
        dto.setQuantity(quantity);
        dto.setUserId(user.getId());
        dto.setOrderId(order != null ? order.getId() : null);
        dto.setProductName(product.getName());

        if (product.getImg() != null) {
            dto.setReturnedImg(product.getImg());
        }

        return dto;
    }

}
