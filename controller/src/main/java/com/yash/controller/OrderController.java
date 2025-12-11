package com.yash.controller;


import com.yash.dto.CreateOrderRequest;
import com.yash.dto.OrderDto;
import com.yash.dto.UpdateStatusRequest;
import com.yash.entity.Order;
import com.yash.service.OrderService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/orders")
public class OrderController {
    private final OrderService orderService;

    public OrderController(OrderService orderService) {
        this.orderService = orderService;
    }

    @PostMapping("/createOrder")
    public ResponseEntity<OrderDto> create(@RequestBody CreateOrderRequest req) {
        Order order = orderService.createOrder(req.getCustomerId(), req.getProductQuantities());
        return ResponseEntity.status(HttpStatus.CREATED).body(OrderDto.from(order));
    }

    @PatchMapping("/{id}/status")
    public ResponseEntity<OrderDto> updateStatus(@PathVariable("id") Long id, @RequestBody UpdateStatusRequest req) {
        Order updated = orderService.updateStatus(id, req.getStatus());
        return ResponseEntity.ok(OrderDto.from(updated));
    }

    @GetMapping("/{id}")
    public ResponseEntity<OrderDto> get(@PathVariable("id") Long id) {
        return orderService.getOrder(id)
                .map(o -> ResponseEntity.ok(OrderDto.from(o)))
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/fetchById")
    public ResponseEntity<List<OrderDto>> search(@RequestParam(name = "customerId",required = false) Long customerId,
                                                 @RequestParam(name = "productId",required = false) Long productId) {
        List<Order> orders = orderService.findOrders(customerId, productId);
        return ResponseEntity.ok(orders.stream().map(OrderDto::from).toList());
    }
}
