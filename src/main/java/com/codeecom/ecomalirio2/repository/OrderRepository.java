package com.codeecom.ecomalirio2.repository;

import com.codeecom.ecomalirio2.entity.Order;
import com.codeecom.ecomalirio2.enums.OrderStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface OrderRepository extends JpaRepository<Order, Long> {

    Order findByUserIdAndOrderStatus(Long userId, OrderStatus orderStatus);
}
