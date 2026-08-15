package com.management;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;

import com.model.Account;
import com.model.Order;
import com.model.Product;
import com.model.Supplier;
import com.model.Transportation;

public class TransportationManagement {

    public boolean insertTransportation(Transportation transportation) throws Exception {
        String query = "INSERT INTO transportation (shipment_id, order_id, carrier_id, status, created_by) VALUES (?, ?, ?, ?, ?)";

        try (Connection connection = DBConnectionManager.getConnection();
             PreparedStatement ps = connection.prepareStatement(query)) {

            ps.setString(1, transportation.getShipmentId());
            ps.setString(2, transportation.getOrder().getOrderId());
            ps.setString(3, transportation.getCarrierId());
            ps.setString(4, transportation.getStatus());
            ps.setString(5, transportation.getCreatedBy().getAccountId());

            return ps.executeUpdate() > 0;
        }
    }

    public boolean updateTransportationStatus(String shipmentId, String status, String createdBy) throws Exception {
        String query = "UPDATE transportation SET status=? WHERE shipment_id=? AND created_by=?";

        try (Connection connection = DBConnectionManager.getConnection();
             PreparedStatement ps = connection.prepareStatement(query)) {

            ps.setString(1, status);
            ps.setString(2, shipmentId);
            ps.setString(3, createdBy);

            return ps.executeUpdate() > 0;
        }
    }

    public boolean deleteTransportation(String shipmentId, String createdBy) throws Exception {
        String query = "DELETE FROM transportation WHERE shipment_id=? AND created_by=?";

        try (Connection connection = DBConnectionManager.getConnection();
             PreparedStatement ps = connection.prepareStatement(query)) {

            ps.setString(1, shipmentId);
            ps.setString(2, createdBy);

            return ps.executeUpdate() > 0;
        }
    }

    public Transportation retrieveTransportation(String shipmentId, String createdBy) throws Exception {
        String query = "SELECT t.*, "
                + "o.customer_id, o.product_id, o.quantity, o.order_date, o.total_amount, o.status AS order_status, "
                + "p.name AS product_name, p.description, p.unit_price, p.category, p.supplier_id, "
                + "s.name AS supplier_name, s.contact_person, s.email, s.phone, "
                + "a.username, a.password, a.role "
                + "FROM transportation t "
                + "LEFT JOIN orders o ON t.order_id = o.order_id "
                + "LEFT JOIN product p ON o.product_id = p.product_id "
                + "LEFT JOIN supplier s ON p.supplier_id = s.supplier_id "
                + "LEFT JOIN account a ON t.created_by = a.account_id "
                + "WHERE t.shipment_id=? AND t.created_by=?";

        try (Connection connection = DBConnectionManager.getConnection();
             PreparedStatement ps = connection.prepareStatement(query)) {

            ps.setString(1, shipmentId);
            ps.setString(2, createdBy);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return buildTransportation(rs);
                }
            }
        }

        return null;
    }

    public Transportation retrieveTransportationByOrderId(String orderId, String createdBy) throws Exception {
        String query = "SELECT t.*, "
                + "o.customer_id, o.product_id, o.quantity, o.order_date, o.total_amount, o.status AS order_status, "
                + "p.name AS product_name, p.description, p.unit_price, p.category, p.supplier_id, "
                + "s.name AS supplier_name, s.contact_person, s.email, s.phone, "
                + "a.username, a.password, a.role "
                + "FROM transportation t "
                + "LEFT JOIN orders o ON t.order_id = o.order_id "
                + "LEFT JOIN product p ON o.product_id = p.product_id "
                + "LEFT JOIN supplier s ON p.supplier_id = s.supplier_id "
                + "LEFT JOIN account a ON t.created_by = a.account_id "
                + "WHERE t.order_id=? AND t.created_by=?";

        try (Connection connection = DBConnectionManager.getConnection();
             PreparedStatement ps = connection.prepareStatement(query)) {

            ps.setString(1, orderId);
            ps.setString(2, createdBy);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return buildTransportation(rs);
                }
            }
        }

        return null;
    }

    public List<Transportation> retrieveAllTransportation(String createdBy) throws Exception {
        List<Transportation> transportationList = new ArrayList<Transportation>();

        String query = "SELECT t.*, "
                + "o.customer_id, o.product_id, o.quantity, o.order_date, o.total_amount, o.status AS order_status, "
                + "p.name AS product_name, p.description, p.unit_price, p.category, p.supplier_id, "
                + "s.name AS supplier_name, s.contact_person, s.email, s.phone, "
                + "a.username, a.password, a.role "
                + "FROM transportation t "
                + "LEFT JOIN orders o ON t.order_id = o.order_id "
                + "LEFT JOIN product p ON o.product_id = p.product_id "
                + "LEFT JOIN supplier s ON p.supplier_id = s.supplier_id "
                + "LEFT JOIN account a ON t.created_by = a.account_id "
                + "WHERE t.created_by=?";

        try (Connection connection = DBConnectionManager.getConnection();
             PreparedStatement ps = connection.prepareStatement(query)) {

            ps.setString(1, createdBy);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    transportationList.add(buildTransportation(rs));
                }
            }
        }

        return transportationList;
    }

    private Transportation buildTransportation(ResultSet rs) throws Exception {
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

        Order order = new Order(
                rs.getString("order_id"),
                rs.getString("customer_id"),
                product,
                rs.getInt("quantity"),
                rs.getTimestamp("order_date").toLocalDateTime(),
                rs.getDouble("total_amount"),
                rs.getString("order_status"),
                account
        );

        return new Transportation(
                rs.getString("shipment_id"),
                order,
                rs.getString("carrier_id"),
                rs.getString("status"),
                account
        );
    }
}