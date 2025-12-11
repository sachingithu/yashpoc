package com.yash.dto;


import com.yash.entity.Order;

public class UpdateStatusRequest {
    private Order.Status status;

    public Order.Status getStatus() { return status; }
    public void setStatus(Order.Status status) { this.status = status; }
}
