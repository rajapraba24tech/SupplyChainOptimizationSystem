package com.management;

import java.sql.Connection;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;

import com.model.Account;
import com.model.Inventory;
import com.model.Product;
import com.model.Supplier;

public class InventoryManagement {

    public boolean insertInventory(Inventory inventory) throws Exception {
        String query = "INSERT INTO inventory (inventory_id, product_id, quantity_in_stock, last_updated, created_by) VALUES (?, ?, ?, ?, ?)";

        try (Connection connection = DBConnectionManager.getConnection();
             PreparedStatement ps = connection.prepareStatement(query)) {

            ps.setString(1, inventory.getInventoryId());
            ps.setString(2, inventory.getProduct().getProductId());
            ps.setInt(3, inventory.getQuantityInStock());
            ps.setTimestamp(4, Timestamp.valueOf(inventory.getLastUpdated()));
            ps.setString(5, inventory.getCreatedBy().getAccountId());

            return ps.executeUpdate() > 0;
        }
    }

    public boolean updateInventory(Inventory inventory) throws Exception {
        String query = "UPDATE inventory SET quantity_in_stock=?, last_updated=? WHERE inventory_id=? AND created_by=?";

        try (Connection connection = DBConnectionManager.getConnection();
             PreparedStatement ps = connection.prepareStatement(query)) {

            ps.setInt(1, inventory.getQuantityInStock());
            ps.setTimestamp(2, Timestamp.valueOf(inventory.getLastUpdated()));
            ps.setString(3, inventory.getInventoryId());
            ps.setString(4, inventory.getCreatedBy().getAccountId());

            return ps.executeUpdate() > 0;
        }
    }

    public boolean deleteInventory(String inventoryId, String createdBy) throws Exception {
        String query = "DELETE FROM inventory WHERE inventory_id=? AND created_by=?";

        try (Connection connection = DBConnectionManager.getConnection();
             PreparedStatement ps = connection.prepareStatement(query)) {

            ps.setString(1, inventoryId);
            ps.setString(2, createdBy);

            return ps.executeUpdate() > 0;
        }
    }

    public Inventory retrieveInventory(String inventoryId, String createdBy) throws Exception {
        String query = "SELECT i.*, "
                + "p.name AS product_name, p.description, p.unit_price, p.category, p.supplier_id, "
                + "s.name AS supplier_name, s.contact_person, s.email, s.phone, "
                + "a.username, a.password, a.role "
                + "FROM inventory i "
                + "LEFT JOIN product p ON i.product_id = p.product_id "
                + "LEFT JOIN supplier s ON p.supplier_id = s.supplier_id "
                + "LEFT JOIN account a ON i.created_by = a.account_id "
                + "WHERE i.inventory_id=? AND i.created_by=?";

        try (Connection connection = DBConnectionManager.getConnection();
             PreparedStatement ps = connection.prepareStatement(query)) {

            ps.setString(1, inventoryId);
            ps.setString(2, createdBy);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    Account account = new Account(
                            rs.getString("created_by"),
                            rs.getString("username"),
                            rs.getString("password"),
                            rs.getString("role")
                    );

                    Supplier supplier = new Supplier(
                            rs.getString("supplier_id"),
                            rs.getString("supplier_name"),
                            rs.getString("contact_person"),
                            rs.getString("email"),
                            rs.getString("phone"),
                            account
                    );

                    Product product = new Product(
                            rs.getString("product_id"),
                            rs.getString("product_name"),
                            rs.getString("description"),
                            rs.getDouble("unit_price"),
                            rs.getString("category"),
                            supplier,
                            account
                    );

                    return new Inventory(
                            rs.getString("inventory_id"),
                            product,
                            rs.getInt("quantity_in_stock"),
                            rs.getTimestamp("last_updated").toLocalDateTime(),
                            account
                    );
                }
            }
        }

        return null;
    }

    public Inventory retrieveInventoryByProductId(String productId, String createdBy) throws Exception {
        String query = "SELECT i.*, "
                + "p.name AS product_name, p.description, p.unit_price, p.category, p.supplier_id, "
                + "s.name AS supplier_name, s.contact_person, s.email, s.phone, "
                + "a.username, a.password, a.role "
                + "FROM inventory i "
                + "LEFT JOIN product p ON i.product_id = p.product_id "
                + "LEFT JOIN supplier s ON p.supplier_id = s.supplier_id "
                + "LEFT JOIN account a ON i.created_by = a.account_id "
                + "WHERE i.product_id=? AND i.created_by=?";

        try (Connection connection = DBConnectionManager.getConnection();
             PreparedStatement ps = connection.prepareStatement(query)) {

            ps.setString(1, productId);
            ps.setString(2, createdBy);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    Account account = new Account(
                            rs.getString("created_by"),
                            rs.getString("username"),
                            rs.getString("password"),
                            rs.getString("role")
                    );

                    Supplier supplier = new Supplier(
                            rs.getString("supplier_id"),
                            rs.getString("supplier_name"),
                            rs.getString("contact_person"),
                            rs.getString("email"),
                            rs.getString("phone"),
                            account
                    );

                    Product product = new Product(
                            rs.getString("product_id"),
                            rs.getString("product_name"),
                            rs.getString("description"),
                            rs.getDouble("unit_price"),
                            rs.getString("category"),
                            supplier,
                            account
                    );

                    return new Inventory(
                            rs.getString("inventory_id"),
                            product,
                            rs.getInt("quantity_in_stock"),
                            rs.getTimestamp("last_updated").toLocalDateTime(),
                            account
                    );
                }
            }
        }

        return null;
    }

    public List<Inventory> retrieveAllInventory(String createdBy) throws Exception {
        List<Inventory> inventoryList = new ArrayList<Inventory>();

        String query = "SELECT i.*, "
                + "p.name AS product_name, p.description, p.unit_price, p.category, p.supplier_id, "
                + "s.name AS supplier_name, s.contact_person, s.email, s.phone, "
                + "a.username, a.password, a.role "
                + "FROM inventory i "
                + "LEFT JOIN product p ON i.product_id = p.product_id "
                + "LEFT JOIN supplier s ON p.supplier_id = s.supplier_id "
                + "LEFT JOIN account a ON i.created_by = a.account_id "
                + "WHERE i.created_by=?";

        try (Connection connection = DBConnectionManager.getConnection();
             PreparedStatement ps = connection.prepareStatement(query)) {

            ps.setString(1, createdBy);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Account account = new Account(
                            rs.getString("created_by"),
                            rs.getString("username"),
                            rs.getString("password"),
                            rs.getString("role")
                    );

                    Supplier supplier = new Supplier(
                            rs.getString("supplier_id"),
                            rs.getString("supplier_name"),
                            rs.getString("contact_person"),
                            rs.getString("email"),
                            rs.getString("phone"),
                            account
                    );

                    Product product = new Product(
                            rs.getString("product_id"),
                            rs.getString("product_name"),
                            rs.getString("description"),
                            rs.getDouble("unit_price"),
                            rs.getString("category"),
                            supplier,
                            account
                    );

                    inventoryList.add(new Inventory(
                            rs.getString("inventory_id"),
                            product,
                            rs.getInt("quantity_in_stock"),
                            rs.getTimestamp("last_updated").toLocalDateTime(),
                            account
                    ));
                }
            }
        }

        return inventoryList;
    }
    
    
    public List<Inventory> retrieveAllInventoryForUser() throws Exception {
        List<Inventory> inventoryList = new ArrayList<Inventory>();

        String query = "SELECT i.*, "
                + "p.name AS product_name, p.description, p.unit_price, p.category, p.supplier_id, "
                + "s.name AS supplier_name, s.contact_person, s.email, s.phone, "
                + "a.username, a.password, a.role "
                + "FROM inventory i "
                + "LEFT JOIN product p ON i.product_id = p.product_id "
                + "LEFT JOIN supplier s ON p.supplier_id = s.supplier_id "
                + "LEFT JOIN account a ON i.created_by = a.account_id";

        try (Connection connection = DBConnectionManager.getConnection();
             PreparedStatement ps = connection.prepareStatement(query);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                Account account = new Account(
                        rs.getString("created_by"),
                        rs.getString("username"),
                        rs.getString("password"),
                        rs.getString("role")
                );

                Supplier supplier = new Supplier(
                        rs.getString("supplier_id"),
                        rs.getString("supplier_name"),
                        rs.getString("contact_person"),
                        rs.getString("email"),
                        rs.getString("phone"),
                        account
                );

                Product product = new Product(
                        rs.getString("product_id"),
                        rs.getString("product_name"),
                        rs.getString("description"),
                        rs.getDouble("unit_price"),
                        rs.getString("category"),
                        supplier,
                        account
                );

                inventoryList.add(new Inventory(
                        rs.getString("inventory_id"),
                        product,
                        rs.getInt("quantity_in_stock"),
                        rs.getTimestamp("last_updated").toLocalDateTime(),
                        account
                ));
            }
        }

        return inventoryList;
    }
    
    public Inventory retrieveInventoryByProductIdForOrder(String productId) throws Exception {
        String query = "SELECT i.inventory_id, i.quantity_in_stock, i.last_updated, i.created_by AS inventory_created_by, "
                + "p.product_id, p.name AS product_name, p.description, p.unit_price, p.category, p.supplier_id, "
                + "s.name AS supplier_name, s.contact_person, s.email, s.phone, "
                + "a.username, a.password, a.role "
                + "FROM inventory i "
                + "LEFT JOIN product p ON i.product_id = p.product_id "
                + "LEFT JOIN supplier s ON p.supplier_id = s.supplier_id "
                + "LEFT JOIN account a ON i.created_by = a.account_id "
                + "WHERE i.product_id=?";

        try (Connection connection = DBConnectionManager.getConnection();
             PreparedStatement ps = connection.prepareStatement(query)) {

            ps.setString(1, productId);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    Account account = new Account(
                            rs.getString("inventory_created_by"),
                            rs.getString("username"),
                            rs.getString("password"),
                            rs.getString("role")
                    );

                    Supplier supplier = new Supplier(
                            rs.getString("supplier_id"),
                            rs.getString("supplier_name"),
                            rs.getString("contact_person"),
                            rs.getString("email"),
                            rs.getString("phone"),
                            account
                    );

                    Product product = new Product(
                            rs.getString("product_id"),
                            rs.getString("product_name"),
                            rs.getString("description"),
                            rs.getDouble("unit_price"),
                            rs.getString("category"),
                            supplier,
                            account
                    );

                    return new Inventory(
                            rs.getString("inventory_id"),
                            product,
                            rs.getInt("quantity_in_stock"),
                            rs.getTimestamp("last_updated").toLocalDateTime(),
                            account
                    );
                }
            }
        }

        return null;
    }

    public boolean updateQuantityByProductOwner(String productId, int quantity, String ownerAccountId) throws Exception {
        String query = "UPDATE inventory SET quantity_in_stock=?, last_updated=NOW() WHERE product_id=? AND created_by=?";

        try (Connection connection = DBConnectionManager.getConnection();
             PreparedStatement ps = connection.prepareStatement(query)) {

            ps.setInt(1, quantity);
            ps.setString(2, productId);
            ps.setString(3, ownerAccountId);

            return ps.executeUpdate() > 0;
        }
    }
}