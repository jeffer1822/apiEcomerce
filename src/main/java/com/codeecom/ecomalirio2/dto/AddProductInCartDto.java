package com.codeecom.ecomalirio2.dto;

import lombok.Data;

@Data
public class AddProductInCartDto {

    private Long userId;

    private Long productId;

    private Long orderId;

}
