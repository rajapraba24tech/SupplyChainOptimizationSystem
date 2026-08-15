package com.model;

import java.time.LocalDateTime;

import java.util.LinkedHashSet;
import java.util.Set;


public class Inventory {

    private String inventoryId;
    private Product product;
    private int quantityInStock;
    private LocalDateTime lastUpdated;
    private Account createdBy;

    public Inventory() {
    }

    public Inventory(String inventoryId, Product product, int quantityInStock, LocalDateTime lastUpdated) {
        this.inventoryId = inventoryId;
        this.product = product;
        this.quantityInStock = quantityInStock;
        this.lastUpdated = lastUpdated;
    }

    public Inventory(String inventoryId, Product product, int quantityInStock,
                     LocalDateTime lastUpdated, Account createdBy) {
        this.inventoryId = inventoryId;
        this.product = product;
        this.quantityInStock = quantityInStock;
        this.lastUpdated = lastUpdated;
        this.createdBy = createdBy;
    }

    public void setInventoryDetails(Set<Object> dataSet) {
        Object[] data = dataSet.toArray();

        this.inventoryId = (String) data[0];
        this.product = (Product) data[1];
        this.quantityInStock = (Integer) data[2];
        this.lastUpdated = (LocalDateTime) data[3];

        if (data.length > 4) {
            this.createdBy = (Account) data[4];
        }
    }

    public Set<Object> getInventoryDetails() {
        Set<Object> dataSet = new LinkedHashSet<Object>();

        dataSet.add(inventoryId);
        dataSet.add(product);
        dataSet.add(quantityInStock);
        dataSet.add(lastUpdated);
        dataSet.add(createdBy);

        return dataSet;
    }

    public String getInventoryId() {
        return inventoryId;
    }

    public Product getProduct() {
        return product;
    }

    public int getQuantityInStock() {
        return quantityInStock;
    }

    public LocalDateTime getLastUpdated() {
        return lastUpdated;
    }

    public Account getCreatedBy() {
        return createdBy;
    }

    public void setQuantityInStock(int quantityInStock) {
        this.quantityInStock = quantityInStock;
    }

    public void setLastUpdated(LocalDateTime lastUpdated) {
        this.lastUpdated = lastUpdated;
    }

    public void displayInventoryDetails() {
        System.out.println("+==============================================+");
        System.out.println("|              INVENTORY DETAILS               |");
        System.out.println("+==============================================+");
        System.out.println("| Inventory ID      : " + inventoryId);

        if (product != null) {
            System.out.println("| Product ID        : " + product.getProductId());
            System.out.println("| Product Name      : " + product.getName());
            System.out.println("| Product Category  : " + product.getCategory());
        }

        System.out.println("| Quantity In Stock : " + quantityInStock);
        System.out.println("| Last Updated      : " + lastUpdated);

        if (createdBy != null) {
            System.out.println("| Created By        : " + createdBy.getUsername());
        }

        System.out.println("+==============================================+");
        System.out.println("===========================================================================================================================================================");
    }
}