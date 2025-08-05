package com.codeecom.ecomalirio2.enums;

public enum OrderStatus {
    Pending,
    Placed,
    Shipped,
    Delivered;

    public static OrderStatus fromCode(int code) {
        OrderStatus[] values = OrderStatus.values();
        if (code < 0 || code >= values.length) {
            throw new IllegalArgumentException("OrderStatus inválido: " + code);
        }
        return values[code];
    }
}
