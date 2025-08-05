package com.codeecom.ecomalirio2.entity;

import com.codeecom.ecomalirio2.dto.CartItemsDto;
import jakarta.persistence.*;
import lombok.Data;
import org.hibernate.annotations.OnDelete;
import org.hibernate.annotations.OnDeleteAction;

import java.util.Base64; // ✅ Importar Base64
import java.util.List;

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
        dto.setProductName(product.getName());
        // ✅ CAMBIO AQUÍ: Convertir byte[] a String Base64
        if (this.product.getImg() != null) {
            dto.setReturnedImg(Base64.getEncoder().encodeToString(this.product.getImg()));
        } else {
            dto.setReturnedImg(null); // O una imagen placeholder si lo prefieres
        }

        dto.setQuantity(quantity);
        dto.setProductId(product.getId());
        dto.setUserId(user.getId());
        dto.setOrderId(order.getId());

        double originalPricePerUnit = this.product.getPrice();
        double originalTotalItemPrice = originalPricePerUnit * this.quantity;
        double currentDiscountPercentage = 0.0;
        double discountedTotalItemPrice = originalTotalItemPrice;

        if (this.product.getDiscounts() != null) {
            for (Discount discount : this.product.getDiscounts()) {
                if (this.quantity >= discount.getMinQuantity() && this.quantity <= discount.getMaxQuantity()) {
                    currentDiscountPercentage = discount.getDiscountPercentage();
                    discountedTotalItemPrice = originalTotalItemPrice * (1 - (currentDiscountPercentage / 100.0));
                    break;
                }
            }
        }

        dto.setPrice((long) originalPricePerUnit);
        dto.setOriginalPrice((long) originalTotalItemPrice);
        dto.setDiscountedPrice((long) discountedTotalItemPrice);
        dto.setDiscountPercentage(currentDiscountPercentage);

        return dto;
    }
}
