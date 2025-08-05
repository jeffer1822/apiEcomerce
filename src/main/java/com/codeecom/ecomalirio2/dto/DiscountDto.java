package com.codeecom.ecomalirio2.dto;

import lombok.Data;

@Data
public class DiscountDto {

    private Long id;

    private int minQuantity;

    private int maxQuantity;

    private double discountPercentage;

    private Long productId;
}