package com.yash.service;

import com.yash.entity.Order;
import com.yash.entity.Customer;
import com.yash.entity.OrderItem;
import com.yash.entity.Product;
import com.yash.exception.NotFoundException;
import com.yash.repository.OrderRepository;
import com.yash.repository.ProductRepository;
import com.yash.repository.CustomerRepository;

import com.querydsl.core.types.dsl.BooleanExpression;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;

@Service
@Transactional
public class OrderService {
    private final OrderRepository orderRepo;
    private final CustomerRepository customerRepo;
    private final ProductRepository productRepo;

    public OrderService(OrderRepository orderRepo, CustomerRepository customerRepo, ProductRepository productRepo) {
        this.orderRepo = orderRepo;
        this.customerRepo = customerRepo;
        this.productRepo = productRepo;
    }

    public Order createOrder(Long customerId, Map<Long, Integer> productQty) {
        Customer c = customerRepo.findById(customerId)
                .orElseThrow(() -> new NotFoundException("Customer not found"));
        Order order = new Order();
        order.setCustomer(c);

        List<OrderItem> items = new ArrayList<>();
        double total = 0;
        for (var entry : productQty.entrySet()) {
            Product p = productRepo.findById(entry.getKey())
                    .orElseThrow(() -> new NotFoundException("Product not found"));
            int qty = entry.getValue();
            double line = p.getPrice() * qty;

            OrderItem oi = new OrderItem();
            oi.setOrder(order);
            oi.setProduct(p);
            oi.setQuantity(qty);
            oi.setUnitPrice(p.getPrice());
            oi.setLineTotal(line);

            items.add(oi);
            total += line;
        }
        order.setItems(items);
        order.setTotalAmount(total);
        return orderRepo.save(order);
    }

    public Order updateStatus(Long orderId, Order.Status status) {
        Order o = orderRepo.findById(orderId)
                .orElseThrow(() -> new NotFoundException("Order not found"));
        o.setStatus(status);
        return orderRepo.save(o);
    }

    public List<Order> findOrders(Long customerId, Long productId) {
//        QOrder qOrder = QOrder.order;
//        BooleanExpression predicate = null;
//        if (customerId != null) {
//            predicate = qOrder.customer.id.eq(customerId);
//        }
//        // For product filtering, you can implement a custom repository join;
//        // here we only support customerId filter to keep it simple.
//        if (predicate == null) {
//            return orderRepo.findAll();
//        }
//        return (List<Order>) orderRepo.findAll(predicate);
        if (customerId != null && productId != null) {
            return orderRepo.findByCustomerIdAndItemsProductId(customerId, productId);
        } else if (customerId != null) {
            return orderRepo.findByCustomerId(customerId);
        } else if (productId != null) {
            return orderRepo.findByItemsProductId(productId);
        } else {
            return orderRepo.findAll();
        }
    }

    public Optional<Order> getOrder(Long id) {
        return orderRepo.findById(id);
    }
}
