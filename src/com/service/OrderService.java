package com.service;

import java.time.LocalDateTime;
import java.util.List;

import com.exception.SupplyChainException;
import com.management.OrderManagement;
import com.model.Account;
import com.model.Inventory;
import com.model.Order;
import com.model.Product;
import com.util.ApplicationUtil;

public class OrderService {

    private OrderManagement orderManagement = new OrderManagement();
    private ProductService productService = new ProductService();
    private InventoryService inventoryService = new InventoryService();

    public String generateOrderId(String customerId) {
        return ApplicationUtil.generateUniqueId("ORD", customerId);
    }

    /**
     * Places an order and returns the generated Order ID so callers (UI)
     * can show it to the user. Previously insert() only returned a boolean,
     * meaning the order ID was generated internally and never surfaced --
     * the user had no way to reference their own order afterwards.
     */
    public String placeOrder(String customerId, String productId, int quantity, Account currentAccount) throws Exception {
        String orderId = generateOrderId(customerId);
        boolean success = insert(customerId, productId, quantity, currentAccount, orderId);
        return success ? orderId : null;
    }

    public boolean insert(String customerId, String productId, int quantity, Account currentAccount) throws Exception {
        return insert(customerId, productId, quantity, currentAccount, generateOrderId(customerId));
    }

    public boolean insert(String customerId, String productId, int quantity, Account currentAccount, String orderId) throws Exception {
        if (currentAccount == null) {
            throw new SupplyChainException("Please login first.");
        }

        if (customerId == null || customerId.trim().isEmpty()) {
            throw new SupplyChainException("Customer ID cannot be empty.");
        }

        if (quantity <= 0) {
            throw new SupplyChainException("Quantity must be greater than 0.");
        }

        Product product;
        Inventory inventory;

        if (currentAccount.getRole().equalsIgnoreCase("USER")) {
            product = productService.retrieveForOrder(productId);
            inventory = inventoryService.retrieveByProductIdForOrder(productId);
        } else {
            product = productService.retrieve(productId, currentAccount);
            inventory = inventoryService.retrieveByProductId(productId, currentAccount);
        }

        if (quantity > inventory.getQuantityInStock()) {
            throw new SupplyChainException("Insufficient stock. Available stock: " + inventory.getQuantityInStock());
        }

        int remainingStock = inventory.getQuantityInStock() - quantity;

        inventoryService.updateQuantityByProductOwner(
                productId,
                remainingStock,
                inventory.getCreatedBy()
        );

        double totalAmount = product.getUnitPrice() * quantity;

        Order order = new Order(
                orderId,
                customerId,
                product,
                quantity,
                LocalDateTime.now(),
                totalAmount,
                "Confirmed",
                currentAccount
        );

        return orderManagement.insertOrder(order);
    }

    public boolean cancel(String orderId, Account currentAccount) throws Exception {
        if (currentAccount == null) {
            throw new SupplyChainException("Please login first.");
        }

        Order order = retrieve(orderId, currentAccount);

        if (order.getStatus().equalsIgnoreCase("Delivered")) {
            throw new SupplyChainException("Delivered order cannot be cancelled.");
        }

        if (order.getStatus().equalsIgnoreCase("Cancelled")) {
            throw new SupplyChainException("Order already cancelled.");
        }

        return orderManagement.updateOrderStatus(orderId, "Cancelled", currentAccount.getAccountId());
    }

    public boolean updateStatus(String orderId, String status, Account currentAccount) throws Exception {
        if (currentAccount == null) {
            throw new SupplyChainException("Please login first.");
        }

        if (retrieve(orderId, currentAccount) == null) {
            throw new SupplyChainException("Order ID not found in your account.");
        }

        return orderManagement.updateOrderStatus(orderId, status, currentAccount.getAccountId());
    }

    public Order retrieve(String orderId, Account currentAccount) throws Exception {
        if (currentAccount == null) {
            throw new SupplyChainException("Please login first.");
        }

        Order order = orderManagement.retrieveOrder(orderId, currentAccount.getAccountId());

        if (order == null) {
            throw new SupplyChainException("Order ID not found in your account.");
        }

        return order;
    }

    public List<Order> retrieveAll(Account currentAccount) throws Exception {
        if (currentAccount == null) {
            throw new SupplyChainException("Please login first.");
        }

        return orderManagement.retrieveAllOrders(currentAccount.getAccountId());
    }
}