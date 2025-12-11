package com.yash.dto;


import com.yash.entity.Order;

import java.util.List;

public class OrderDto {
    private Long id;
    private Long customerId;
    private String status;
    private Double totalAmount;
    private List<ItemDto> items;

    public static class ItemDto {
        private Long productId;
        private Integer quantity;
        private Double unitPrice;
        private Double lineTotal;

        public Long getProductId() { return productId; }
        public void setProductId(Long productId) { this.productId = productId; }
        public Integer getQuantity() { return quantity; }
        public void setQuantity(Integer quantity) { this.quantity = quantity; }
        public Double getUnitPrice() { return unitPrice; }
        public void setUnitPrice(Double unitPrice) { this.unitPrice = unitPrice; }
        public Double getLineTotal() { return lineTotal; }
        public void setLineTotal(Double lineTotal) { this.lineTotal = lineTotal; }
    }

    public static OrderDto from(Order order) {
        OrderDto dto = new OrderDto();
        dto.id = order.getId();
        dto.customerId = order.getCustomer().getId();
        dto.status = order.getStatus().name();
        dto.totalAmount = order.getTotalAmount();
        dto.items = order.getItems().stream().map(oi -> {
            ItemDto i = new ItemDto();
            i.setProductId(oi.getProduct().getId());
            i.setQuantity(oi.getQuantity());
            i.setUnitPrice(oi.getUnitPrice());
            i.setLineTotal(oi.getLineTotal());
            return i;
        }).toList();
        return dto;
    }

    public Long getId() { return id; }
    public Long getCustomerId() { return customerId; }
    public String getStatus() { return status; }
    public Double getTotalAmount() { return totalAmount; }
    public List<ItemDto> getItems() { return items; }
}
