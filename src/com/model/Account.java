package com.model;

import java.util.LinkedHashSet;
import java.util.Set;

public class Account {

    private String accountId;
    private String username;
    private String password;
    private String role;

    public Account() {
    }

    public Account(String accountId, String username, String password, String role) {
        this.accountId = accountId;
        this.username = username;
        this.password = password;
        this.role = role;
    }

    public void setAccountDetails(Set<Object> dataSet) {
        Object[] data = dataSet.toArray();

        this.accountId = (String) data[0];
        this.username = (String) data[1];
        this.password = (String) data[2];
        this.role = (String) data[3];
    }

    public Set<Object> getAccountDetails() {
        Set<Object> dataSet = new LinkedHashSet<Object>();

        dataSet.add(accountId);
        dataSet.add(username);
        dataSet.add(password);
        dataSet.add(role);

        return dataSet;
    }

    public String getAccountId() {
        return accountId;
    }

    public String getUsername() {
        return username;
    }

    public String getPassword() {
        return password;
    }

    public String getRole() {
        return role;
    }

    public void displayAccountDetails() {
        System.out.println("Account ID : " + accountId);
        System.out.println("Username   : " + username);
        System.out.println("Role       : " + role);
    }
}