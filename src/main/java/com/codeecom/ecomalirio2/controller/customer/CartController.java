package com.codeecom.ecomalirio2.controller.customer;

import com.codeecom.ecomalirio2.dto.AddProductInCartDto;
import com.codeecom.ecomalirio2.dto.OrderDto;
import com.codeecom.ecomalirio2.exceptions.ValidationException;
import com.codeecom.ecomalirio2.services.customer.cart.CartService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/customer")
@RequiredArgsConstructor
public class CartController {

    private final CartService cartService;

    @PostMapping("/cart")
    public ResponseEntity<?> addProductToCart(@RequestBody AddProductInCartDto addProductInCartDto) {
        return cartService.addProductToCart(addProductInCartDto);
    }

    // ✅ CAMBIO AQUÍ: El endpoint GET ya no requiere el userId en la ruta
    @GetMapping("/cart")
    public ResponseEntity<?> getCart() { // Renombrado el método para mayor claridad
        // El userId se obtendrá desde el servicio, probablemente del contexto de seguridad
        OrderDto orderDto = cartService.getCartByUserId(); // ✅ Llamada al servicio sin pasar userId
        return ResponseEntity.status(HttpStatus.OK).body(orderDto);
    }

}
