package com.management;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;

import com.model.Account;
import com.model.ConsumerProduct;
import com.model.IndustrialProduct;
import com.model.Product;
import com.model.Supplier;

public class ProductManagement {

    public boolean insertProduct(Product product) throws Exception {
        String query = "INSERT INTO product (product_id, name, description, unit_price, category, supplier_id, created_by, warranty_period, expiry_date, material_type, safety_rating) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

        try (Connection connection = DBConnectionManager.getConnection();
             PreparedStatement ps = connection.prepareStatement(query)) {

            ps.setString(1, product.getProductId());
            ps.setString(2, product.getName());
            ps.setString(3, product.getDescription());
            ps.setDouble(4, product.getUnitPrice());
            ps.setString(5, product.getCategory());
            ps.setString(6, product.getSupplier().getSupplierId());
            ps.setString(7, product.getCreatedBy().getAccountId());

            if (product instanceof ConsumerProduct) {
                ConsumerProduct cp = (ConsumerProduct) product;
                ps.setString(8, cp.getWarrantyPeriod());
                ps.setString(9, cp.getExpiryDate());
                ps.setNull(10, java.sql.Types.VARCHAR);
                ps.setNull(11, java.sql.Types.VARCHAR);
            } else if (product instanceof IndustrialProduct) {
                IndustrialProduct ip = (IndustrialProduct) product;
                ps.setNull(8, java.sql.Types.VARCHAR);
                ps.setNull(9, java.sql.Types.VARCHAR);
                ps.setString(10, ip.getMaterialType());
                ps.setString(11, ip.getSafetyRating());
            } else {
                ps.setNull(8, java.sql.Types.VARCHAR);
                ps.setNull(9, java.sql.Types.VARCHAR);
                ps.setNull(10, java.sql.Types.VARCHAR);
                ps.setNull(11, java.sql.Types.VARCHAR);
            }

            return ps.executeUpdate() > 0;
        }
    }

    public boolean updateProduct(Product product) throws Exception {
        String query = "UPDATE product SET name=?, description=?, unit_price=?, category=?, supplier_id=?, warranty_period=?, expiry_date=?, material_type=?, safety_rating=? WHERE product_id=? AND created_by=?";

        try (Connection connection = DBConnectionManager.getConnection();
             PreparedStatement ps = connection.prepareStatement(query)) {

            ps.setString(1, product.getName());
            ps.setString(2, product.getDescription());
            ps.setDouble(3, product.getUnitPrice());
            ps.setString(4, product.getCategory());
            ps.setString(5, product.getSupplier().getSupplierId());

            if (product instanceof ConsumerProduct) {
                ConsumerProduct cp = (ConsumerProduct) product;
                ps.setString(6, cp.getWarrantyPeriod());
                ps.setString(7, cp.getExpiryDate());
                ps.setNull(8, java.sql.Types.VARCHAR);
                ps.setNull(9, java.sql.Types.VARCHAR);
            } else if (product instanceof IndustrialProduct) {
                IndustrialProduct ip = (IndustrialProduct) product;
                ps.setNull(6, java.sql.Types.VARCHAR);
                ps.setNull(7, java.sql.Types.VARCHAR);
                ps.setString(8, ip.getMaterialType());
                ps.setString(9, ip.getSafetyRating());
            } else {
                ps.setNull(6, java.sql.Types.VARCHAR);
                ps.setNull(7, java.sql.Types.VARCHAR);
                ps.setNull(8, java.sql.Types.VARCHAR);
                ps.setNull(9, java.sql.Types.VARCHAR);
            }

            ps.setString(10, product.getProductId());
            ps.setString(11, product.getCreatedBy().getAccountId());

            return ps.executeUpdate() > 0;
        }
    }

    public boolean deleteProduct(String productId, String createdBy) throws Exception {
        String query = "DELETE FROM product WHERE product_id=? AND created_by=?";

        try (Connection connection = DBConnectionManager.getConnection();
             PreparedStatement ps = connection.prepareStatement(query)) {

            ps.setString(1, productId);
            ps.setString(2, createdBy);

            return ps.executeUpdate() > 0;
        }
    }

    public Product retrieveProduct(String productId, String createdBy) throws Exception {
        String query = "SELECT p.*, "
                + "s.name AS supplier_name, s.contact_person, s.email, s.phone, "
                + "a.username, a.password, a.role "
                + "FROM product p "
                + "LEFT JOIN supplier s ON p.supplier_id = s.supplier_id "
                + "LEFT JOIN account a ON p.created_by = a.account_id "
                + "WHERE p.product_id=? AND p.created_by=?";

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

                    return buildProduct(rs, supplier, account);
                }
            }
        }

        return null;
    }

    public List<Product> retrieveAllProducts(String createdBy) throws Exception {
        List<Product> products = new ArrayList<Product>();

        String query = "SELECT p.*, "
                + "s.name AS supplier_name, s.contact_person, s.email, s.phone, "
                + "a.username, a.password, a.role "
                + "FROM product p "
                + "LEFT JOIN supplier s ON p.supplier_id = s.supplier_id "
                + "LEFT JOIN account a ON p.created_by = a.account_id "
                + "WHERE p.created_by=?";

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

                    products.add(buildProduct(rs, supplier, account));
                }
            }
        }

        return products;
    }
    
    public List<Product> retrieveAllProductsForUser() throws Exception {
        List<Product> products = new ArrayList<Product>();

        String query = "SELECT p.*, "
                + "s.name AS supplier_name, s.contact_person, s.email, s.phone, "
                + "a.username, a.password, a.role "
                + "FROM product p "
                + "LEFT JOIN supplier s ON p.supplier_id = s.supplier_id "
                + "LEFT JOIN account a ON p.created_by = a.account_id";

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

                products.add(buildProduct(rs, supplier, account));
            }
        }

        return products;
    }
    public Product retrieveProductForOrder(String productId) throws Exception {
        String query = "SELECT p.*, "
                + "s.supplier_id AS supp_id, s.name AS supplier_name, s.contact_person, s.email, s.phone, "
                + "a.account_id AS acc_id, a.username, a.password, a.role "
                + "FROM product p "
                + "LEFT JOIN supplier s ON p.supplier_id = s.supplier_id "
                + "LEFT JOIN account a ON p.created_by = a.account_id "
                + "WHERE p.product_id=?";

        try (Connection connection = DBConnectionManager.getConnection();
             PreparedStatement ps = connection.prepareStatement(query)) {

            ps.setString(1, productId);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    Account account = new Account(
                            rs.getString("acc_id"),
                            rs.getString("username"),
                            rs.getString("password"),
                            rs.getString("role")
                    );

                    Supplier supplier = new Supplier(
                            rs.getString("supp_id"),
                            rs.getString("supplier_name"),
                            rs.getString("contact_person"),
                            rs.getString("email"),
                            rs.getString("phone"),
                            account
                    );

                    return buildProduct(rs, supplier, account);
                }
            }
        }

        return null;
    }

    private Product buildProduct(java.sql.ResultSet rs, Supplier supplier, Account account) throws Exception {
        String category = rs.getString("category");
        String productId = rs.getString("product_id");
        String name = rs.getString("name");
        String description = rs.getString("description");
        double unitPrice = rs.getDouble("unit_price");

        if ("ConsumerProduct".equalsIgnoreCase(category)) {
            return new com.model.ConsumerProduct(
                    productId, name, description, unitPrice, category, supplier,
                    rs.getString("warranty_period"), rs.getString("expiry_date"), account
            );
        }

        if ("IndustrialProduct".equalsIgnoreCase(category)) {
            return new com.model.IndustrialProduct(
                    productId, name, description, unitPrice, category, supplier,
                    rs.getString("material_type"), rs.getString("safety_rating"), account
            );
        }

        return new Product(productId, name, description, unitPrice, category, supplier, account);
    }
}
