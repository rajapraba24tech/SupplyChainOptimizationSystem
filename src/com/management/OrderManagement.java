package com.management;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;

import com.model.Account;
import com.model.Order;
import com.model.Product;
import com.model.Supplier;

public class OrderManagement {

    public boolean insertOrder(Order order) throws Exception {
        String query = "INSERT INTO orders (order_id, customer_id, product_id, quantity, order_date, total_amount, status, created_by) VALUES (?, ?, ?, ?, ?, ?, ?, ?)";

        try (Connection connection = DBConnectionManager.getConnection();
             PreparedStatement ps = connection.prepareStatement(query)) {

            ps.setString(1, order.getOrderId());
            ps.setString(2, order.getCustomerId());
            ps.setString(3, order.getProduct().getProductId());
            ps.setInt(4, order.getQuantity());
            ps.setTimestamp(5, Timestamp.valueOf(order.getOrderDate()));
            ps.setDouble(6, order.getTotalAmount());
            ps.setString(7, order.getStatus());
            ps.setString(8, order.getCreatedBy().getAccountId());

            return ps.executeUpdate() > 0;
        }
    }

    public boolean updateOrderStatus(String orderId, String status, String createdBy) throws Exception {
        String query = "UPDATE orders SET status=? WHERE order_id=? AND created_by=?";

        try (Connection connection = DBConnectionManager.getConnection();
             PreparedStatement ps = connection.prepareStatement(query)) {

            ps.setString(1, status);
            ps.setString(2, orderId);
            ps.setString(3, createdBy);

            return ps.executeUpdate() > 0;
        }
    }

    public boolean deleteOrder(String orderId, String createdBy) throws Exception {
        String query = "DELETE FROM orders WHERE order_id=? AND created_by=?";

        try (Connection connection = DBConnectionManager.getConnection();
             PreparedStatement ps = connection.prepareStatement(query)) {

            ps.setString(1, orderId);
            ps.setString(2, createdBy);

            return ps.executeUpdate() > 0;
        }
    }

    public Order retrieveOrder(String orderId, String createdBy) throws Exception {
        String query = "SELECT o.*, "
                + "p.name AS product_name, p.description, p.unit_price, p.category, p.supplier_id, "
                + "s.name AS supplier_name, s.contact_person, s.email, s.phone, "
                + "a.username, a.password, a.role "
                + "FROM orders o "
                + "LEFT JOIN product p ON o.product_id = p.product_id "
                + "LEFT JOIN supplier s ON p.supplier_id = s.supplier_id "
                + "LEFT JOIN account a ON o.created_by = a.account_id "
                + "WHERE o.order_id=? AND o.created_by=?";

        try (Connection connection = DBConnectionManager.getConnection();
             PreparedStatement ps = connection.prepareStatement(query)) {

            ps.setString(1, orderId);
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

                    return new Order(
                            rs.getString("order_id"),
                            rs.getString("customer_id"),
                            product,
                            rs.getInt("quantity"),
                            rs.getTimestamp("order_date").toLocalDateTime(),
                            rs.getDouble("total_amount"),
                            rs.getString("status"),
                            account
                    );
                }
            }
        }

        return null;
    }

    public List<Order> retrieveAllOrders(String createdBy) throws Exception {
        List<Order> orders = new ArrayList<Order>();

        String query = "SELECT o.*, "
                + "p.name AS product_name, p.description, p.unit_price, p.category, p.supplier_id, "
                + "s.name AS supplier_name, s.contact_person, s.email, s.phone, "
                + "a.username, a.password, a.role "
                + "FROM orders o "
                + "LEFT JOIN product p ON o.product_id = p.product_id "
                + "LEFT JOIN supplier s ON p.supplier_id = s.supplier_id "
                + "LEFT JOIN account a ON o.created_by = a.account_id "
                + "WHERE o.created_by=?";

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

                    orders.add(new Order(
                            rs.getString("order_id"),
                            rs.getString("customer_id"),
                            product,
                            rs.getInt("quantity"),
                            rs.getTimestamp("order_date").toLocalDateTime(),
                            rs.getDouble("total_amount"),
                            rs.getString("status"),
                            account
                    ));
                }
            }
        }

        return orders;
    }
}