package com.model;

import java.util.LinkedHashSet;
import java.util.Set;

public class IndustrialProduct extends Product {

    private String materialType;
    private String safetyRating;

    public IndustrialProduct() {
        super();
    }

    public IndustrialProduct(String productId, String name, String description,
                             double unitPrice, String category, Supplier supplier,
                             String materialType, String safetyRating, Account createdBy) {

        super(productId, name, description, unitPrice, category, supplier, createdBy);
        this.materialType = materialType;
        this.safetyRating = safetyRating;
    }

    public void setIndustrialProductDetails(Set<Object> dataSet) {
        Object[] data = dataSet.toArray();

        setProductDetails(dataSet);

        this.materialType = (String) data[7];
        this.safetyRating = (String) data[8];
    }

    public Set<Object> getIndustrialProductDetails() {
        Set<Object> dataSet = new LinkedHashSet<Object>();

        dataSet.add(getProductId());
        dataSet.add(getName());
        dataSet.add(getDescription());
        dataSet.add(getUnitPrice());
        dataSet.add(getCategory());
        dataSet.add(getSupplier());
        dataSet.add(getCreatedBy());
        dataSet.add(materialType);
        dataSet.add(safetyRating);

        return dataSet;
    }

    public String getMaterialType() {
        return materialType;
    }

    public String getSafetyRating() {
        return safetyRating;
    }

    @Override
    public void displayProductDetails() {
        super.displayProductDetails();
        System.out.println("| Material Type   : " + materialType);
        System.out.println("| Safety Rating   : " + safetyRating);
        System.out.println("===========================================================================================================================================================");
    }
}