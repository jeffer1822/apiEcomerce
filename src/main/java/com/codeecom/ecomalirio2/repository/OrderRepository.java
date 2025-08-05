package com.codeecom.ecomalirio2.repository;

import com.codeecom.ecomalirio2.entity.Order;
import com.codeecom.ecomalirio2.enums.OrderStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

@Repository
public interface OrderRepository extends JpaRepository<Order, Long> {

    @Query("SELECT o FROM Order o WHERE o.user.id = :userId AND o.rawOrderStatus = :statusCode")
    Order findByUserIdAndOrderStatusCode(Long userId, Integer statusCode);

    Order findByUserIdAndOrderStatus(Long userId, OrderStatus orderStatus);
}
