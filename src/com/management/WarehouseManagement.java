package com.management;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;

import com.model.Account;
import com.model.Warehouse;

public class WarehouseManagement {

    public boolean insertWarehouse(Warehouse warehouse) throws Exception {
        String query = "INSERT INTO warehouse (warehouse_id, name, location, capacity, created_by) VALUES (?, ?, ?, ?, ?)";

        try (Connection connection = DBConnectionManager.getConnection();
             PreparedStatement ps = connection.prepareStatement(query)) {

            ps.setString(1, warehouse.getWarehouseId());
            ps.setString(2, warehouse.getName());
            ps.setString(3, warehouse.getLocation());
            ps.setInt(4, warehouse.getCapacity());
            ps.setString(5, warehouse.getCreatedBy().getAccountId());

            return ps.executeUpdate() > 0;
        }
    }

    public boolean updateWarehouse(Warehouse warehouse) throws Exception {
        String query = "UPDATE warehouse SET name=?, location=?, capacity=? WHERE warehouse_id=? AND created_by=?";

        try (Connection connection = DBConnectionManager.getConnection();
             PreparedStatement ps = connection.prepareStatement(query)) {

            ps.setString(1, warehouse.getName());
            ps.setString(2, warehouse.getLocation());
            ps.setInt(3, warehouse.getCapacity());
            ps.setString(4, warehouse.getWarehouseId());
            ps.setString(5, warehouse.getCreatedBy().getAccountId());

            return ps.executeUpdate() > 0;
        }
    }

    public boolean deleteWarehouse(String warehouseId, String createdBy) throws Exception {
        String query = "DELETE FROM warehouse WHERE warehouse_id=? AND created_by=?";

        try (Connection connection = DBConnectionManager.getConnection();
             PreparedStatement ps = connection.prepareStatement(query)) {

            ps.setString(1, warehouseId);
            ps.setString(2, createdBy);

            return ps.executeUpdate() > 0;
        }
    }

    public Warehouse retrieveWarehouse(String warehouseId, String createdBy) throws Exception {
        String query = "SELECT w.*, a.username, a.password, a.role "
                + "FROM warehouse w "
                + "LEFT JOIN account a ON w.created_by = a.account_id "
                + "WHERE w.warehouse_id=? AND w.created_by=?";

        try (Connection connection = DBConnectionManager.getConnection();
             PreparedStatement ps = connection.prepareStatement(query)) {

            ps.setString(1, warehouseId);
            ps.setString(2, createdBy);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    Account account = new Account(
                            rs.getString("created_by"),
                            rs.getString("username"),
                            rs.getString("password"),
                            rs.getString("role")
                    );

                    return new Warehouse(
                            rs.getString("warehouse_id"),
                            rs.getString("name"),
                            rs.getString("location"),
                            rs.getInt("capacity"),
                            account
                    );
                }
            }
        }

        return null;
    }

    public List<Warehouse> retrieveAllWarehouses(String createdBy) throws Exception {
        List<Warehouse> warehouses = new ArrayList<Warehouse>();

        String query = "SELECT w.*, a.username, a.password, a.role "
                + "FROM warehouse w "
                + "LEFT JOIN account a ON w.created_by = a.account_id "
                + "WHERE w.created_by=?";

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

                    warehouses.add(new Warehouse(
                            rs.getString("warehouse_id"),
                            rs.getString("name"),
                            rs.getString("location"),
                            rs.getInt("capacity"),
                            account
                    ));
                }
            }
        }

        return warehouses;
    }
}