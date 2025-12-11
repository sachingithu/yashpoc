package com.yash.dto;


import com.yash.entity.ShoppingCart;

import java.util.List;

public class CartDto {
    private Long id;
    private Long customerId;
    private List<CartItemDto> items;

    public static class CartItemDto {
        private Long productId;
        private Integer quantity;

        public Long getProductId() { return productId; }
        public void setProductId(Long productId) { this.productId = productId; }
        public Integer getQuantity() { return quantity; }
        public void setQuantity(Integer quantity) { this.quantity = quantity; }
    }

    public static CartDto from(ShoppingCart cart) {
        CartDto dto = new CartDto();
        dto.id = cart.getId();
        dto.customerId = cart.getCustomer().getId();
        dto.items = cart.getItems() == null ? List.of() :
                cart.getItems().stream().map(ci -> {
                    CartItemDto c = new CartItemDto();
                    c.setProductId(ci.getProduct().getId());
                    c.setQuantity(ci.getQuantity());
                    return c;
                }).toList();
        return dto;
    }

    public Long getId() { return id; }
    public Long getCustomerId() { return customerId; }
    public List<CartItemDto> getItems() { return items; }
}
