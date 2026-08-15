package com.model;

import java.util.LinkedHashSet;
import java.util.Set;

public class Warehouse {

    private String warehouseId;
    private String name;
    private String location;
    private int capacity;
    private Account createdBy;

    public Warehouse() {
    }

    public Warehouse(String warehouseId, String name, String location, int capacity) {
        this.warehouseId = warehouseId;
        this.name = name;
        this.location = location;
        this.capacity = capacity;
    }

    public Warehouse(String warehouseId, String name, String location, int capacity, Account createdBy) {
        this.warehouseId = warehouseId;
        this.name = name;
        this.location = location;
        this.capacity = capacity;
        this.createdBy = createdBy;
    }

    public void setWarehouseDetails(Set<Object> dataSet) {
        Object[] data = dataSet.toArray();

        this.warehouseId = (String) data[0];
        this.name = (String) data[1];
        this.location = (String) data[2];
        this.capacity = (Integer) data[3];

        if (data.length > 4) {
            this.createdBy = (Account) data[4];
        }
    }

    public Set<Object> getWarehouseDetails() {
        Set<Object> dataSet = new LinkedHashSet<Object>();

        dataSet.add(warehouseId);
        dataSet.add(name);
        dataSet.add(location);
        dataSet.add(capacity);
        dataSet.add(createdBy);

        return dataSet;
    }

    public String getWarehouseId() {
        return warehouseId;
    }

    public String getName() {
        return name;
    }

    public String getLocation() {
        return location;
    }

    public int getCapacity() {
        return capacity;
    }

    public Account getCreatedBy() {
        return createdBy;
    }

    public void displayWarehouseDetails() {
        System.out.println("+==============================================+");
        System.out.println("|              WAREHOUSE DETAILS               |");
        System.out.println("+==============================================+");
        System.out.println("| Warehouse ID : " + warehouseId);
        System.out.println("| Name         : " + name);
        System.out.println("| Location     : " + location);
        System.out.println("| Capacity     : " + capacity);

        if (createdBy != null) {
            System.out.println("| Created By   : " + createdBy.getUsername());
        }

        System.out.println("+==============================================+");
        System.out.println("===========================================================================================================================================================");
    }
}