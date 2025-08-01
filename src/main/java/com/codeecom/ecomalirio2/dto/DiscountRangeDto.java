package com.codeecom.ecomalirio2.dto;

import lombok.Data;

@Data
public class DiscountRangeDto {
    private Long id;
    private int minQuantity;
    private int maxQuantity;
    private double discountPercentage;
}

