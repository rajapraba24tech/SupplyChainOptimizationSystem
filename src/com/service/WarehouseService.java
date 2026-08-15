package com.service;

import java.util.List;

import com.exception.SupplyChainException;
import com.management.WarehouseManagement;
import com.model.Account;
import com.model.Warehouse;
import com.util.ApplicationUtil;

public class WarehouseService {

    private WarehouseManagement warehouseManagement = new WarehouseManagement();

    public String generateWarehouseId(String warehouseName) {
        return ApplicationUtil.generateUniqueId("WARE", warehouseName);
    }

    public boolean insert(Warehouse warehouse, Account currentAccount) throws Exception {
        if (currentAccount == null) {
            throw new SupplyChainException("Please login as admin first.");
        }

        if (warehouse.getCapacity() <= 0) {
            throw new SupplyChainException("Warehouse capacity must be greater than 0.");
        }

        return warehouseManagement.insertWarehouse(warehouse);
    }

    public boolean update(Warehouse warehouse, Account currentAccount) throws Exception {
        if (currentAccount == null) {
            throw new SupplyChainException("Please login as admin first.");
        }

        if (warehouseManagement.retrieveWarehouse(warehouse.getWarehouseId(), currentAccount.getAccountId()) == null) {
            throw new SupplyChainException("Warehouse ID not found in your account.");
        }

        if (warehouse.getCapacity() <= 0) {
            throw new SupplyChainException("Warehouse capacity must be greater than 0.");
        }

        return warehouseManagement.updateWarehouse(warehouse);
    }

    public boolean delete(String warehouseId, Account currentAccount) throws Exception {
        if (currentAccount == null) {
            throw new SupplyChainException("Please login as admin first.");
        }

        if (warehouseManagement.retrieveWarehouse(warehouseId, currentAccount.getAccountId()) == null) {
            throw new SupplyChainException("Warehouse ID not found in your account.");
        }

        return warehouseManagement.deleteWarehouse(warehouseId, currentAccount.getAccountId());
    }

    public Warehouse retrieve(String warehouseId, Account currentAccount) throws Exception {
        if (currentAccount == null) {
            throw new SupplyChainException("Please login as admin first.");
        }

        Warehouse warehouse = warehouseManagement.retrieveWarehouse(warehouseId, currentAccount.getAccountId());

        if (warehouse == null) {
            throw new SupplyChainException("Warehouse ID not found in your account.");
        }

        return warehouse;
    }

    public List<Warehouse> retrieveAll(Account currentAccount) throws Exception {
        if (currentAccount == null) {
            throw new SupplyChainException("Please login as admin first.");
        }

        return warehouseManagement.retrieveAllWarehouses(currentAccount.getAccountId());
    }
}