package com.service;

import java.time.LocalDateTime;
import java.util.List;

import com.exception.SupplyChainException;
import com.management.InventoryManagement;
import com.model.Account;
import com.model.Inventory;
import com.model.Product;
import com.util.ApplicationUtil;

public class InventoryService {

    private InventoryManagement inventoryManagement = new InventoryManagement();
    private ProductService productService = new ProductService();

    public String generateInventoryId(String productName) {
        return ApplicationUtil.generateUniqueId("INV", productName);
    }

    public boolean insert(Inventory inventory, Account currentAccount) throws Exception {
        if (currentAccount == null) {
            throw new SupplyChainException("Please login as admin first.");
        }

        if (inventory.getQuantityInStock() < 0) {
            throw new SupplyChainException("Quantity cannot be negative.");
        }

        Inventory oldInventory = inventoryManagement.retrieveInventoryByProductId(
                inventory.getProduct().getProductId(),
                currentAccount.getAccountId()
        );

        if (oldInventory != null) {
            int updatedQuantity = oldInventory.getQuantityInStock() + inventory.getQuantityInStock();

            Inventory updatedInventory = new Inventory(
                    oldInventory.getInventoryId(),
                    oldInventory.getProduct(),
                    updatedQuantity,
                    LocalDateTime.now(),
                    currentAccount
            );

            return inventoryManagement.updateInventory(updatedInventory);
        }

        return inventoryManagement.insertInventory(inventory);
    }

    public boolean update(Inventory inventory, Account currentAccount) throws Exception {
        if (currentAccount == null) {
            throw new SupplyChainException("Please login as admin first.");
        }

        if (inventoryManagement.retrieveInventory(inventory.getInventoryId(), currentAccount.getAccountId()) == null) {
            throw new SupplyChainException("Inventory ID not found in your account.");
        }

        if (inventory.getQuantityInStock() < 0) {
            throw new SupplyChainException("Quantity cannot be negative.");
        }

        return inventoryManagement.updateInventory(inventory);
    }

    public boolean delete(String inventoryId, Account currentAccount) throws Exception {
        if (currentAccount == null) {
            throw new SupplyChainException("Please login as admin first.");
        }

        if (inventoryManagement.retrieveInventory(inventoryId, currentAccount.getAccountId()) == null) {
            throw new SupplyChainException("Inventory ID not found in your account.");
        }

        return inventoryManagement.deleteInventory(inventoryId, currentAccount.getAccountId());
    }

    public Inventory retrieve(String inventoryId, Account currentAccount) throws Exception {
        if (currentAccount == null) {
            throw new SupplyChainException("Please login as admin first.");
        }

        Inventory inventory = inventoryManagement.retrieveInventory(inventoryId, currentAccount.getAccountId());

        if (inventory == null) {
            throw new SupplyChainException("Inventory ID not found in your account.");
        }

        return inventory;
    }

    public Inventory retrieveByProductId(String productId, Account currentAccount) throws Exception {
        if (currentAccount == null) {
            throw new SupplyChainException("Please login first.");
        }

        Inventory inventory = inventoryManagement.retrieveInventoryByProductId(productId, currentAccount.getAccountId());

        if (inventory == null) {
            throw new SupplyChainException("Inventory not found for this product.");
        }

        return inventory;
    }

    public List<Inventory> retrieveAll(Account currentAccount) throws Exception {
        if (currentAccount == null) {
            throw new SupplyChainException("Please login first.");
        }

        return inventoryManagement.retrieveAllInventory(currentAccount.getAccountId());
    }

    public Product getProductObject(String productId, Account currentAccount) throws Exception {
        return productService.retrieve(productId, currentAccount);
    }
    public boolean updateQuantityByProductId(String productId, int quantity, Account currentAccount) throws Exception {
        if (currentAccount == null) {
            throw new SupplyChainException("Please login as admin first.");
        }

        if (quantity < 0) {
            throw new SupplyChainException("Quantity cannot be negative.");
        }

        Inventory inventory = inventoryManagement.retrieveInventoryByProductId(
                productId,
                currentAccount.getAccountId()
        );

        if (inventory == null) {
            throw new SupplyChainException("Inventory not found for this product in your account.");
        }

        Inventory updatedInventory = new Inventory(
                inventory.getInventoryId(),
                inventory.getProduct(),
                quantity,
                LocalDateTime.now(),
                currentAccount
        );

        return inventoryManagement.updateInventory(updatedInventory);
    }
    
    public List<Inventory> retrieveAllForUser(Account currentAccount) throws Exception {
        if (currentAccount == null) {
            throw new SupplyChainException("Please login first.");
        }

        if (!currentAccount.getRole().equalsIgnoreCase("USER")) {
            throw new SupplyChainException("This option is only for user account.");
        }

        return inventoryManagement.retrieveAllInventoryForUser();
    }
    public Inventory retrieveByProductIdForOrder(String productId) throws Exception {
        Inventory inventory = inventoryManagement.retrieveInventoryByProductIdForOrder(productId);

        if (inventory == null) {
            throw new SupplyChainException("Inventory not found for this product.");
        }

        return inventory;
    }

    public boolean updateQuantityByProductOwner(String productId, int quantity, Account ownerAccount) throws Exception {
        if (ownerAccount == null) {
            throw new SupplyChainException("Inventory owner account not found.");
        }

        if (quantity < 0) {
            throw new SupplyChainException("Quantity cannot be negative.");
        }

        return inventoryManagement.updateQuantityByProductOwner(
                productId,
                quantity,
                ownerAccount.getAccountId()
        );
    }
}

