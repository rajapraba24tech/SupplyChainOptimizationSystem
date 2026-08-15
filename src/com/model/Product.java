package com.model;

import java.util.LinkedHashSet;
import java.util.Set;

public class Product {

    private String productId;
    private String name;
    private String description;
    private double unitPrice;
    private String category;
    private Supplier supplier;
    private Account createdBy;

    public Product() {
    }

    public Product(String productId, String name, String description,
                   double unitPrice, String category, Supplier supplier) {
        this.productId = productId;
        this.name = name;
        this.description = description;
        this.unitPrice = unitPrice;
        this.category = category;
        this.supplier = supplier;
    }

    public Product(String productId, String name, String description,
                   double unitPrice, String category, Supplier supplier, Account createdBy) {
        this.productId = productId;
        this.name = name;
        this.description = description;
        this.unitPrice = unitPrice;
        this.category = category;
        this.supplier = supplier;
        this.createdBy = createdBy;
    }

    public void setProductDetails(Set<Object> dataSet) {
        Object[] data = dataSet.toArray();

        this.productId = (String) data[0];
        this.name = (String) data[1];
        this.description = (String) data[2];
        this.unitPrice = (Double) data[3];
        this.category = (String) data[4];
        this.supplier = (Supplier) data[5];

        if (data.length > 6) {
            this.createdBy = (Account) data[6];
        }
    }

    public Set<Object> getProductDetails() {
        Set<Object> dataSet = new LinkedHashSet<Object>();

        dataSet.add(productId);
        dataSet.add(name);
        dataSet.add(description);
        dataSet.add(unitPrice);
        dataSet.add(category);
        dataSet.add(supplier);
        dataSet.add(createdBy);

        return dataSet;
    }

    public String getProductId() {
        return productId;
    }

    public String getName() {
        return name;
    }

    public String getDescription() {
        return description;
    }

    public double getUnitPrice() {
        return unitPrice;
    }

    public String getCategory() {
        return category;
    }

    public Supplier getSupplier() {
        return supplier;
    }

    public Account getCreatedBy() {
        return createdBy;
    }

    public void displayProductDetails() {
        System.out.println("+==============================================+");
        System.out.println("|               PRODUCT DETAILS                |");
        System.out.println("+==============================================+");
        System.out.println("| Product ID    : " + productId);
        System.out.println("| Name          : " + name);
        System.out.println("| Description   : " + description);
        System.out.println("| Unit Price    : " + unitPrice);
        System.out.println("| Category      : " + category);

        if (supplier != null) {
            System.out.println("| Supplier ID   : " + supplier.getSupplierId());
            System.out.println("| Supplier Name : " + supplier.getName());
        }

        if (createdBy != null) {
            System.out.println("| Created By    : " + createdBy.getUsername());
        }

        System.out.println("+==============================================+");
        System.out.println("===========================================================================================================================================================");
    }
}