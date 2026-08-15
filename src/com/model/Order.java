package com.model;

import java.time.LocalDateTime;
import java.util.LinkedHashSet;
import java.util.Set;

public class Order {

    private String orderId;
    private String customerId;
    private Product product;
    private int quantity;
    private LocalDateTime orderDate;
    private double totalAmount;
    private String status;
    private Account createdBy;

    public Order() {
    }

    public Order(String orderId, String customerId, Product product, int quantity,
                 LocalDateTime orderDate, double totalAmount, String status) {
        this.orderId = orderId;
        this.customerId = customerId;
        this.product = product;
        this.quantity = quantity;
        this.orderDate = orderDate;
        this.totalAmount = totalAmount;
        this.status = status;
    }

    public Order(String orderId, String customerId, Product product, int quantity,
                 LocalDateTime orderDate, double totalAmount, String status, Account createdBy) {
        this.orderId = orderId;
        this.customerId = customerId;
        this.product = product;
        this.quantity = quantity;
        this.orderDate = orderDate;
        this.totalAmount = totalAmount;
        this.status = status;
        this.createdBy = createdBy;
    }

    public void setOrderDetails(Set<Object> dataSet) {
        Object[] data = dataSet.toArray();

        this.orderId = (String) data[0];
        this.customerId = (String) data[1];
        this.product = (Product) data[2];
        this.quantity = (Integer) data[3];
        this.orderDate = (LocalDateTime) data[4];
        this.totalAmount = (Double) data[5];
        this.status = (String) data[6];

        if (data.length > 7) {
            this.createdBy = (Account) data[7];
        }
    }

    public Set<Object> getOrderDetails() {
        Set<Object> dataSet = new LinkedHashSet<Object>();

        dataSet.add(orderId);
        dataSet.add(customerId);
        dataSet.add(product);
        dataSet.add(quantity);
        dataSet.add(orderDate);
        dataSet.add(totalAmount);
        dataSet.add(status);
        dataSet.add(createdBy);

        return dataSet;
    }

    public String getOrderId() {
        return orderId;
    }

    public String getCustomerId() {
        return customerId;
    }

    public Product getProduct() {
        return product;
    }

    public int getQuantity() {
        return quantity;
    }

    public LocalDateTime getOrderDate() {
        return orderDate;
    }

    public double getTotalAmount() {
        return totalAmount;
    }

    public String getStatus() {
        return status;
    }

    public Account getCreatedBy() {
        return createdBy;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public void displayOrderDetails() {
        System.out.println("+==============================================+");
        System.out.println("|                ORDER DETAILS                 |");
        System.out.println("+==============================================+");
        System.out.println("| Order ID      : " + orderId);
        System.out.println("| Customer ID   : " + customerId);

        if (product != null) {
            System.out.println("| Product ID    : " + product.getProductId());
            System.out.println("| Product Name  : " + product.getName());
            System.out.println("| Unit Price    : " + product.getUnitPrice());
        }

        System.out.println("| Quantity      : " + quantity);
        System.out.println("| Order Date    : " + orderDate);
        System.out.println("| Total Amount  : " + totalAmount);
        System.out.println("| Status        : " + status);

        if (createdBy != null) {
            System.out.println("| Created By    : " + createdBy.getUsername());
        }

        System.out.println("+==============================================+");
        System.out.println("===========================================================================================================================================================");
    }
}