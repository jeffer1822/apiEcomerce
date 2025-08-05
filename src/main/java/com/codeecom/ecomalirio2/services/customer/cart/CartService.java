package com.codeecom.ecomalirio2.services.customer.cart;

import com.codeecom.ecomalirio2.dto.AddProductInCartDto;
import com.codeecom.ecomalirio2.dto.OrderDto;
import org.springframework.http.ResponseEntity;

public interface CartService {

    ResponseEntity<?> addProductToCart(AddProductInCartDto addProductInCartDto);
    // ✅ CAMBIO AQUÍ: getCartByUserId() ya no recibe un Long userId
    OrderDto getCartByUserId();

    ResponseEntity<?> increaseProductQuantity(AddProductInCartDto addProductInCartDto);
    ResponseEntity<?> decreaseProductQuantity(AddProductInCartDto addProductInCartDto);

}