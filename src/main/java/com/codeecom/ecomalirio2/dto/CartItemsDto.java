package com.codeecom.ecomalirio2.dto;

import lombok.Data;

@Data
public class CartItemsDto {

    private Long id;
    private Long price; // Precio unitario original del producto
    private Long quantity;
    private Long productId;
    private Long orderId;
    private String productName;
    private String returnedImg; // ✅ CAMBIO AQUÍ: Ahora es String para Base64
    private Long userId;
    private Long originalPrice; // Precio total original para la cantidad de este ítem
    private Long discountedPrice; // Precio total con descuento para la cantidad de este ítem
    private double discountPercentage; // Campo para el porcentaje de descuento aplicado

}
