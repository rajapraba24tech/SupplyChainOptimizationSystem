package com.model;

import java.util.LinkedHashSet;
import java.util.Set;

public class ConsumerProduct extends Product {

    private String warrantyPeriod;
    private String expiryDate;

    public ConsumerProduct() {
        super();
    }

    public ConsumerProduct(String productId, String name, String description,
                           double unitPrice, String category, Supplier supplier,
                           String warrantyPeriod, String expiryDate, Account createdBy) {

        super(productId, name, description, unitPrice, category, supplier, createdBy);
        this.warrantyPeriod = warrantyPeriod;
        this.expiryDate = expiryDate;
    }

    public void setConsumerProductDetails(Set<Object> dataSet) {
        Object[] data = dataSet.toArray();

        setProductDetails(dataSet);

        this.warrantyPeriod = (String) data[7];
        this.expiryDate = (String) data[8];
    }

    public Set<Object> getConsumerProductDetails() {
        Set<Object> dataSet = new LinkedHashSet<Object>();

        dataSet.add(getProductId());
        dataSet.add(getName());
        dataSet.add(getDescription());
        dataSet.add(getUnitPrice());
        dataSet.add(getCategory());
        dataSet.add(getSupplier());
        dataSet.add(getCreatedBy());
        dataSet.add(warrantyPeriod);
        dataSet.add(expiryDate);

        return dataSet;
    }

    public String getWarrantyPeriod() {
        return warrantyPeriod;
    }

    public String getExpiryDate() {
        return expiryDate;
    }

    @Override
    public void displayProductDetails() {
        super.displayProductDetails();
        System.out.println("| Warranty Period : " + warrantyPeriod);
        System.out.println("| Expiry Date     : " + expiryDate);
        System.out.println("===========================================================================================================================================================");
    }
}