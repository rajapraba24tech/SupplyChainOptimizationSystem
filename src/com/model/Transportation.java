package com.model;

import java.util.LinkedHashSet;
import java.util.Set;

public class Transportation {

    private String shipmentId;
    private Order order;
    private String carrierId;
    private String status;
    private Account createdBy;

    public Transportation() {
    }

    public Transportation(String shipmentId, Order order, String carrierId, String status) {
        this.shipmentId = shipmentId;
        this.order = order;
        this.carrierId = carrierId;
        this.status = status;
    }

    public Transportation(String shipmentId, Order order, String carrierId, String status, Account createdBy) {
        this.shipmentId = shipmentId;
        this.order = order;
        this.carrierId = carrierId;
        this.status = status;
        this.createdBy = createdBy;
    }

    public void setTransportationDetails(Set<Object> dataSet) {
        Object[] data = dataSet.toArray();

        this.shipmentId = (String) data[0];
        this.order = (Order) data[1];
        this.carrierId = (String) data[2];
        this.status = (String) data[3];

        if (data.length > 4) {
            this.createdBy = (Account) data[4];
        }
    }

    public Set<Object> getTransportationDetails() {
        Set<Object> dataSet = new LinkedHashSet<Object>();

        dataSet.add(shipmentId);
        dataSet.add(order);
        dataSet.add(carrierId);
        dataSet.add(status);
        dataSet.add(createdBy);

        return dataSet;
    }

    public String getShipmentId() {
        return shipmentId;
    }

    public Order getOrder() {
        return order;
    }

    public String getCarrierId() {
        return carrierId;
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

    public void displayTransportationDetails() {
        System.out.println("+==============================================+");
        System.out.println("|            TRANSPORTATION DETAILS            |");
        System.out.println("+==============================================+");
        System.out.println("| Shipment ID : " + shipmentId);

        if (order != null) {
            System.out.println("| Order ID    : " + order.getOrderId());
            System.out.println("| Customer ID : " + order.getCustomerId());

            if (order.getProduct() != null) {
                System.out.println("| Product ID  : " + order.getProduct().getProductId());
                System.out.println("| Product     : " + order.getProduct().getName());
            }
        }

        System.out.println("| Carrier ID  : " + carrierId);
        System.out.println("| Status      : " + status);

        if (createdBy != null) {
            System.out.println("| Created By  : " + createdBy.getUsername());
        }

        System.out.println("+==============================================+");
        System.out.println("===========================================================================================================================================================");
    }
}