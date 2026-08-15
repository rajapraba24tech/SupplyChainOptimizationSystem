package com.model;

import java.util.LinkedHashSet;
import java.util.Set;

public class Supplier {

    private String supplierId;
    private String name;
    private String contactPerson;
    private String email;
    private String phone;
    private Account createdBy;

    public Supplier() {
    }

    public Supplier(String supplierId, String name, String contactPerson,
                    String email, String phone) {
        this.supplierId = supplierId;
        this.name = name;
        this.contactPerson = contactPerson;
        this.email = email;
        this.phone = phone;
    }

    public Supplier(String supplierId, String name, String contactPerson,
                    String email, String phone, Account createdBy) {
        this.supplierId = supplierId;
        this.name = name;
        this.contactPerson = contactPerson;
        this.email = email;
        this.phone = phone;
        this.createdBy = createdBy;
    }

    public void setSupplierDetails(Set<Object> dataSet) {
        Object[] data = dataSet.toArray();

        this.supplierId = (String) data[0];
        this.name = (String) data[1];
        this.contactPerson = (String) data[2];
        this.email = (String) data[3];
        this.phone = (String) data[4];

        if (data.length > 5) {
            this.createdBy = (Account) data[5];
        }
    }

    public Set<Object> getSupplierDetails() {
        Set<Object> dataSet = new LinkedHashSet<Object>();

        dataSet.add(supplierId);
        dataSet.add(name);
        dataSet.add(contactPerson);
        dataSet.add(email);
        dataSet.add(phone);
        dataSet.add(createdBy);

        return dataSet;
    }

    public String getSupplierId() {
        return supplierId;
    }

    public String getName() {
        return name;
    }

    public String getContactPerson() {
        return contactPerson;
    }

    public String getEmail() {
        return email;
    }

    public String getPhone() {
        return phone;
    }

    public Account getCreatedBy() {
        return createdBy;
    }

    public void displaySupplierDetails() {
        System.out.println("+==============================================+");
        System.out.println("|              SUPPLIER DETAILS                |");
        System.out.println("+==============================================+");
        System.out.println("| Supplier ID     : " + supplierId);
        System.out.println("| Name            : " + name);
        System.out.println("| Contact Person  : " + contactPerson);
        System.out.println("| Email           : " + email);
        System.out.println("| Phone           : " + phone);

        if (createdBy != null) {
            System.out.println("| Created By      : " + createdBy.getUsername());
        }

        System.out.println("+==============================================+");
        System.out.println("===========================================================================================================================================================");
    }
}