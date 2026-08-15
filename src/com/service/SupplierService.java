package com.service;

import java.util.List;

import com.exception.SupplyChainException;
import com.management.SupplierManagement;
import com.model.Account;
import com.model.Supplier;
import com.util.ApplicationUtil;

public class SupplierService {

    private SupplierManagement supplierManagement = new SupplierManagement();

    public String generateSupplierId(String supplierName) {
        return ApplicationUtil.generateUniqueId("SUPP", supplierName);
    }

    public boolean insert(Supplier supplier, Account currentAccount) throws Exception {
        if (currentAccount == null) {
            throw new SupplyChainException("Please login as admin first.");
        }

        if (!ApplicationUtil.isValidEmail(supplier.getEmail())) {
            throw new SupplyChainException("Invalid email format.");
        }

        if (!ApplicationUtil.isValidPhone(supplier.getPhone())) {
            throw new SupplyChainException("Phone number must be 10 digits.");
        }

        if (supplierManagement.isEmailExists(supplier.getEmail(), currentAccount.getAccountId())) {
            throw new SupplyChainException("This email already exists in your supplier list. Use another email.");
        }

        if (supplierManagement.isPhoneExists(supplier.getPhone(), currentAccount.getAccountId())) {
            throw new SupplyChainException("This phone number already exists in your supplier list. Use another phone number.");
        }

        return supplierManagement.insertSupplier(supplier);
    }

    public boolean update(Supplier supplier, Account currentAccount) throws Exception {
        if (currentAccount == null) {
            throw new SupplyChainException("Please login as admin first.");
        }

        if (supplierManagement.retrieveSupplier(supplier.getSupplierId(), currentAccount.getAccountId()) == null) {
            throw new SupplyChainException("Supplier ID not found in your account.");
        }

        return supplierManagement.updateSupplier(supplier);
    }

    public boolean delete(String supplierId, Account currentAccount) throws Exception {
        if (currentAccount == null) {
            throw new SupplyChainException("Please login as admin first.");
        }

        if (supplierManagement.retrieveSupplier(supplierId, currentAccount.getAccountId()) == null) {
            throw new SupplyChainException("Supplier ID not found in your account.");
        }

        return supplierManagement.deleteSupplier(supplierId, currentAccount.getAccountId());
    }

    public Supplier retrieve(String supplierId, Account currentAccount) throws Exception {
        if (currentAccount == null) {
            throw new SupplyChainException("Please login as admin first.");
        }

        Supplier supplier = supplierManagement.retrieveSupplier(supplierId, currentAccount.getAccountId());

        if (supplier == null) {
            throw new SupplyChainException("Supplier ID not found in your account.");
        }

        return supplier;
    }

    public List<Supplier> retrieveAll(Account currentAccount) throws Exception {
        if (currentAccount == null) {
            throw new SupplyChainException("Please login as admin first.");
        }

        return supplierManagement.retrieveAllSuppliers(currentAccount.getAccountId());
    }
}