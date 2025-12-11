package com.yash.repository;

import com.yash.entity.Order;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.querydsl.QuerydslPredicateExecutor;

import java.util.List;

//public interface OrderRepository extends JpaRepository<Order, Long>, QuerydslPredicateExecutor<Order> {}
public interface OrderRepository extends JpaRepository<Order, Long> {
    // find by customer only
    List<Order> findByCustomerId(Long customerId);

    // find by product only (assuming Order has a collection of OrderItems with productId)
    List<Order> findByItemsProductId(Long productId);

    // find by both
    List<Order> findByCustomerIdAndItemsProductId(Long customerId, Long productId);
}
