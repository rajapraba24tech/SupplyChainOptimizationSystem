package com.management;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;

import com.model.Account;
import com.model.Supplier;

public class SupplierManagement {

    public boolean insertSupplier(Supplier supplier) throws Exception {
        String query = "INSERT INTO supplier (supplier_id, name, contact_person, email, phone, created_by) VALUES (?, ?, ?, ?, ?, ?)";

        try (Connection connection = DBConnectionManager.getConnection();
             PreparedStatement ps = connection.prepareStatement(query)) {

            ps.setString(1, supplier.getSupplierId());
            ps.setString(2, supplier.getName());
            ps.setString(3, supplier.getContactPerson());
            ps.setString(4, supplier.getEmail());
            ps.setString(5, supplier.getPhone());
            ps.setString(6, supplier.getCreatedBy().getAccountId());

            return ps.executeUpdate() > 0;
        }
    }

    public boolean isEmailExists(String email, String createdBy) throws Exception {
        String query = "SELECT supplier_id FROM supplier WHERE email=? AND created_by=?";

        try (Connection connection = DBConnectionManager.getConnection();
             PreparedStatement ps = connection.prepareStatement(query)) {

            ps.setString(1, email);
            ps.setString(2, createdBy);

            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    public boolean isPhoneExists(String phone, String createdBy) throws Exception {
        String query = "SELECT supplier_id FROM supplier WHERE phone=? AND created_by=?";

        try (Connection connection = DBConnectionManager.getConnection();
             PreparedStatement ps = connection.prepareStatement(query)) {

            ps.setString(1, phone);
            ps.setString(2, createdBy);

            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    public boolean updateSupplier(Supplier supplier) throws Exception {
        String query = "UPDATE supplier SET name=?, contact_person=?, email=?, phone=? WHERE supplier_id=? AND created_by=?";

        try (Connection connection = DBConnectionManager.getConnection();
             PreparedStatement ps = connection.prepareStatement(query)) {

            ps.setString(1, supplier.getName());
            ps.setString(2, supplier.getContactPerson());
            ps.setString(3, supplier.getEmail());
            ps.setString(4, supplier.getPhone());
            ps.setString(5, supplier.getSupplierId());
            ps.setString(6, supplier.getCreatedBy().getAccountId());

            return ps.executeUpdate() > 0;
        }
    }

    public boolean deleteSupplier(String supplierId, String createdBy) throws Exception {
        String query = "DELETE FROM supplier WHERE supplier_id=? AND created_by=?";

        try (Connection connection = DBConnectionManager.getConnection();
             PreparedStatement ps = connection.prepareStatement(query)) {

            ps.setString(1, supplierId);
            ps.setString(2, createdBy);

            return ps.executeUpdate() > 0;
        }
    }

    public Supplier retrieveSupplier(String supplierId, String createdBy) throws Exception {
        String query = "SELECT s.*, a.username, a.password, a.role FROM supplier s "
                + "LEFT JOIN account a ON s.created_by = a.account_id "
                + "WHERE s.supplier_id=? AND s.created_by=?";

        try (Connection connection = DBConnectionManager.getConnection();
             PreparedStatement ps = connection.prepareStatement(query)) {

            ps.setString(1, supplierId);
            ps.setString(2, createdBy);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    Account account = new Account(
                            rs.getString("created_by"),
                            rs.getString("username"),
                            rs.getString("password"),
                            rs.getString("role")
                    );

                    return new Supplier(
                            rs.getString("supplier_id"),
                            rs.getString("name"),
                            rs.getString("contact_person"),
                            rs.getString("email"),
                            rs.getString("phone"),
                            account
                    );
                }
            }
        }

        return null;
    }

    public List<Supplier> retrieveAllSuppliers(String createdBy) throws Exception {
        List<Supplier> suppliers = new ArrayList<Supplier>();

        String query = "SELECT s.*, a.username, a.password, a.role FROM supplier s "
                + "LEFT JOIN account a ON s.created_by = a.account_id "
                + "WHERE s.created_by=?";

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

                    suppliers.add(new Supplier(
                            rs.getString("supplier_id"),
                            rs.getString("name"),
                            rs.getString("contact_person"),
                            rs.getString("email"),
                            rs.getString("phone"),
                            account
                    ));
                }
            }
        }

        return suppliers;
    }
}