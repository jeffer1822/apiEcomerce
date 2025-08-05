package com.codeecom.ecomalirio2.services.customer.cart;

import com.codeecom.ecomalirio2.dto.AddProductInCartDto;
import com.codeecom.ecomalirio2.dto.CartItemsDto;
import com.codeecom.ecomalirio2.dto.OrderDto;
import com.codeecom.ecomalirio2.entity.CartItems;
import com.codeecom.ecomalirio2.entity.Order;
import com.codeecom.ecomalirio2.entity.Product;
import com.codeecom.ecomalirio2.entity.User;
import com.codeecom.ecomalirio2.enums.OrderStatus;
import com.codeecom.ecomalirio2.exceptions.ValidationException;
import com.codeecom.ecomalirio2.repository.CartItemsRepository;
import com.codeecom.ecomalirio2.repository.OrderRepository;
import com.codeecom.ecomalirio2.repository.ProductRepository;
import com.codeecom.ecomalirio2.repository.UserRepository;
import com.codeecom.ecomalirio2.utils.JwtUtil;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

import java.util.Date;
import java.util.List;
import java.util.Optional;
import java.util.Base64;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class CartServiceImpl implements CartService {

    private final OrderRepository orderRepository;
    private final UserRepository userRepository;
    private final ProductRepository productRepository;
    private final CartItemsRepository cartItemsRepository;
    private final JwtUtil jwtUtil;

    @Override
    public ResponseEntity<?> addProductToCart(AddProductInCartDto dto) {
        Long userId = getAuthenticatedUserId();

        Order order = orderRepository.findByUserIdAndOrderStatus(userId, OrderStatus.Pending);
        if (order == null) {
            User user = userRepository.findById(userId).orElseThrow(() -> new ValidationException("Usuario no encontrado"));
            order = new Order();
            order.setUser(user);
            order.setOrderDescription("Orden Pendiente");
            order.setDate(new Date());
            order.setAmount(0L);
            order.setTotalAmount(0L);
            order.setDiscount(0L);
            order.setOrderStatus(OrderStatus.Pending);
            order = orderRepository.save(order);
        }

        Optional<CartItems> optionalItem = cartItemsRepository
                .findByProductIdAndOrderIdAndUserId(dto.getProductId(), order.getId(), userId);

        if (optionalItem.isPresent()) {
            CartItems item = optionalItem.get();
            item.setQuantity(item.getQuantity() + 1);
            cartItemsRepository.save(item);
        } else {
            Product product = productRepository.findById(dto.getProductId())
                    .orElseThrow(() -> new ValidationException("Producto no encontrado"));
            CartItems item = new CartItems();
            item.setProduct(product);
            item.setQuantity(1L);
            item.setUser(order.getUser());
            item.setOrder(order);
            item.setPrice(product.getPrice());
            cartItemsRepository.save(item);
        }

        recalculateOrderAmounts(order);
        return ResponseEntity.status(HttpStatus.CREATED).body(order.getOrderDto());
    }

    @Override
    public OrderDto getCartByUserId() {
        try {
            Long userId = getAuthenticatedUserId();

            Order order = orderRepository.findByUserIdAndOrderStatus(userId, OrderStatus.Pending);
            if (order == null) {
                return new OrderDto(); // No hay carrito aún
            }

            recalculateOrderAmounts(order);

            List<CartItems> cartItems = Optional.ofNullable(order.getCartItems()).orElse(List.of());

            List<CartItemsDto> itemDtos = cartItems.stream().map(item -> {
                CartItemsDto dto = new CartItemsDto();
                dto.setId(item.getId());
                dto.setProductName(item.getProduct() != null ? item.getProduct().getName() : "Producto desconocido");

                if (item.getProduct() != null && item.getProduct().getImg() != null) {
                    dto.setReturnedImg("data:image/jpeg;base64," +
                            Base64.getEncoder().encodeToString(item.getProduct().getImg()));
                } else {
                    dto.setReturnedImg(null);
                }

                dto.setQuantity(item.getQuantity());
                dto.setProductId(item.getProduct() != null ? item.getProduct().getId() : null);
                dto.setUserId(item.getUser() != null ? item.getUser().getId() : null);
                dto.setOrderId(item.getOrder() != null ? item.getOrder().getId() : null);

                double priceUnit = item.getProduct() != null ? item.getProduct().getPrice() : 0;
                double priceOriginal = priceUnit * item.getQuantity();
                double priceDiscounted = calculateDiscountedPrice(item.getProduct(), item.getQuantity());
                double discountPercent = getDiscountPercentage(item.getProduct(), item.getQuantity());

                dto.setPrice((long) priceUnit);
                dto.setOriginalPrice((long) priceOriginal);
                dto.setDiscountedPrice((long) priceDiscounted);
                dto.setDiscountPercentage(discountPercent);

                return dto;
            }).collect(Collectors.toList());

            OrderDto dto = order.getOrderDto();
            dto.setCartItems(itemDtos);
            return dto;

        } catch (Exception e) {
            throw new ValidationException("Error al obtener el carrito: " + e.getMessage());
        }
    }


    @Override
    @Transactional
    public ResponseEntity<?> increaseProductQuantity(AddProductInCartDto dto) {
        Long userId = getAuthenticatedUserId();
        Optional<CartItems> optional = cartItemsRepository
                .findByProductIdAndOrderIdAndUserId(dto.getProductId(), dto.getOrderId(), userId);

        if (optional.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Ítem no encontrado");
        }

        CartItems item = optional.get();
        item.setQuantity(item.getQuantity() + 1);
        cartItemsRepository.save(item);
        recalculateOrderAmounts(item.getOrder());

        return ResponseEntity.ok(item.getCartDto());
    }

    @Override
    @Transactional
    public ResponseEntity<?> decreaseProductQuantity(AddProductInCartDto dto) {
        Long userId = getAuthenticatedUserId();
        Optional<CartItems> optional = cartItemsRepository
                .findByProductIdAndOrderIdAndUserId(dto.getProductId(), dto.getOrderId(), userId);

        if (optional.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Ítem no encontrado");
        }

        CartItems item = optional.get();
        if (item.getQuantity() > 1) {
            item.setQuantity(item.getQuantity() - 1);
            cartItemsRepository.save(item);
        } else {
            cartItemsRepository.delete(item);
        }
        recalculateOrderAmounts(item.getOrder());

        return ResponseEntity.ok(item.getCartDto());
    }

    private void recalculateOrderAmounts(Order order) {
        double originalAmount = 0, totalAmount = 0;

        Order updatedOrder = orderRepository.findById(order.getId())
                .orElseThrow(() -> new ValidationException("Orden no encontrada"));

        for (CartItems item : updatedOrder.getCartItems()) {
            originalAmount += item.getProduct().getPrice() * item.getQuantity();
            totalAmount += calculateDiscountedPrice(item.getProduct(), item.getQuantity());
        }

        updatedOrder.setAmount((long) originalAmount);
        updatedOrder.setTotalAmount((long) totalAmount);
        updatedOrder.setDiscount((long) (originalAmount - totalAmount));
        orderRepository.save(updatedOrder);
    }

    private double calculateDiscountedPrice(Product product, Long quantity) {
        double discount = getDiscountPercentage(product, quantity);
        return product.getPrice() * quantity * (1 - (discount / 100));
    }

    private double getDiscountPercentage(Product product, Long quantity) {
        if (product.getDiscounts() != null) {
            return product.getDiscounts().stream()
                    .filter(d -> quantity >= d.getMinQuantity() && quantity <= d.getMaxQuantity())
                    .mapToDouble(d -> d.getDiscountPercentage())
                    .max().orElse(0.0);
        }
        return 0.0;
    }

    private Long getAuthenticatedUserId() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !auth.isAuthenticated()) {
            throw new ValidationException("Usuario no autenticado.");
        }
        String email = auth.getName();
        return userRepository.findFirstByEmail(email)
                .orElseThrow(() -> new ValidationException("Usuario no encontrado."))
                .getId();
    }
}
