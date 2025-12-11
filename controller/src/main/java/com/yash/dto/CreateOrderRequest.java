package com.yash.dto;


import java.util.Map;

public class CreateOrderRequest {
    private Long customerId;
    private Map<Long, Integer> productQuantities;

    public Long getCustomerId() { return customerId; }
    public void setCustomerId(Long customerId) { this.customerId = customerId; }

    public Map<Long, Integer> getProductQuantities() { return productQuantities; }
    public void setProductQuantities(Map<Long, Integer> productQuantities) { this.productQuantities = productQuantities; }
}
