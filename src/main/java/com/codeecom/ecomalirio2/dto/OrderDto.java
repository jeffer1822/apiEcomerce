package com.codeecom.ecomalirio2.dto;


import com.codeecom.ecomalirio2.enums.OrderStatus;
import lombok.Data;

import java.util.Date;
import java.util.List;

@Data
public class OrderDto {

    private Long id;
    private String orderDescription;
    private Date date;
    private Long amount;
    private Long totalAmount;
    private Long discount;
    private String userName;
    private Long userId;
    private String address;
    private String trackingId; // Asegúrate de que es String
    private OrderStatus orderStatus;
    private String payment;

    private List<CartItemsDto> cartItems;

    public OrderDto() {}
}
