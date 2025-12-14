package com.example.demo4;

import java.util.Date;

public class Order {
    private int orderId;
    private int customerId;
    private String orderType;
    private Date orderDate;
    private Date rentalExpiration;
    private String orderStatus;
    private double totalAmount;

    public Order(int orderId, int customerId, String orderType, Date orderDate,
                 Date rentalExpiration, String orderStatus, double totalAmount) {
        this.orderId = orderId;
        this.customerId = customerId;
        this.orderType = orderType;
        this.orderDate = orderDate;
        this.rentalExpiration = rentalExpiration;
        this.orderStatus = orderStatus;
        this.totalAmount = totalAmount;
    }

    // Getters and setters
    public int getOrderId() { return orderId; }
    public int getCustomerId() { return customerId; }
    public String getOrderType() { return orderType; }
    public Date getOrderDate() { return orderDate; }
    public Date getRentalExpiration() { return rentalExpiration; }
    public String getOrderStatus() { return orderStatus; }
    public double getTotalAmount() { return totalAmount; }

    @Override
    public String toString() {
        return String.format("Order[id=%d, customer=%d, type=%s, total=%.2f, status=%s]",
                orderId, customerId, orderType, totalAmount, orderStatus);
    }
}
