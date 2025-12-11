package com.yash.controller;

import com.yash.dto.AddItemRequest;
import com.yash.dto.CartDto;
import com.yash.entity.ShoppingCart;
import com.yash.service.ShoppingCartService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/carts")
public class CartController {
    private final ShoppingCartService cartService;

    public CartController(ShoppingCartService cartService) {
        this.cartService = cartService;
    }

    @GetMapping("/{customerId}")
    public ResponseEntity<CartDto> getCart(@PathVariable("customerId") Long customerId) {
        return ResponseEntity.ok(CartDto.from(cartService.getCart(customerId)));
    }

    @PostMapping("/{customerId}")
    public ResponseEntity<CartDto> addItem(@PathVariable("customerId") Long customerId, @RequestBody AddItemRequest req) {
        ShoppingCart cart = cartService.addItem(customerId, req.getProductId(), req.getQuantity());
        return ResponseEntity.ok(CartDto.from(cart));
    }

    @DeleteMapping("/{customerId}/items/{productId}")
    public ResponseEntity<String> deleteItem(@PathVariable("customerId") Long customerId, @PathVariable("productId") Long productId) {
        cartService.removeItem(customerId, productId);
        return ResponseEntity.ok("Item deleted successfully");
    }
}
