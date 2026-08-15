-- ============================================================
-- TechNex Supply Chain Optimization System - Full DB Setup
-- This is YOUR schema (from your two pasted scripts) with the
-- 4 extra product columns added in-line so ConsumerProduct /
-- IndustrialProduct data can be saved.
--
-- Run with:  mysql -u root -p < full_schema.sql
-- (Safe to re-run: uses IF NOT EXISTS / DROP DATABASE first)
-- ============================================================

DROP DATABASE IF EXISTS supply_chain_db;

CREATE DATABASE IF NOT EXISTS supply_chain_db
CHARACTER SET utf8mb4
COLLATE utf8mb4_unicode_ci;

USE supply_chain_db;

-- =========================================================
-- ACCOUNT
-- =========================================================
CREATE TABLE IF NOT EXISTS account (
    account_id VARCHAR(50) NOT NULL,
    username   VARCHAR(100) NOT NULL,
    password   VARCHAR(255) NOT NULL,
    role       VARCHAR(50) NOT NULL,

    PRIMARY KEY (account_id),
    UNIQUE KEY uq_account_username (username)
) ENGINE=InnoDB;

-- =========================================================
-- SUPPLIER
-- =========================================================
CREATE TABLE IF NOT EXISTS supplier (
    supplier_id    VARCHAR(50) NOT NULL,
    name           VARCHAR(150) NOT NULL,
    contact_person VARCHAR(150),
    email          VARCHAR(150),
    phone          VARCHAR(30),
    created_by     VARCHAR(50),

    PRIMARY KEY (supplier_id),

    CONSTRAINT fk_supplier_created_by
        FOREIGN KEY (created_by)
        REFERENCES account(account_id)
        ON UPDATE CASCADE
        ON DELETE SET NULL,

    INDEX idx_supplier_created_by (created_by),
    INDEX idx_supplier_email_created_by (email, created_by),
    INDEX idx_supplier_phone_created_by (phone, created_by)
) ENGINE=InnoDB;

-- =========================================================
-- PRODUCT
-- (warranty_period / expiry_date / material_type / safety_rating
--  are the 4 columns your original schema was missing -- required
--  so ConsumerProduct and IndustrialProduct data actually saves)
-- =========================================================
CREATE TABLE IF NOT EXISTS product (
    product_id      VARCHAR(50) NOT NULL,
    name             VARCHAR(150) NOT NULL,
    description      TEXT,
    unit_price       DECIMAL(15,2) NOT NULL,
    category         VARCHAR(100),
    supplier_id      VARCHAR(50),
    created_by       VARCHAR(50),
    warranty_period  VARCHAR(50)  NULL,
    expiry_date      VARCHAR(50)  NULL,
    material_type    VARCHAR(50)  NULL,
    safety_rating    VARCHAR(50)  NULL,

    PRIMARY KEY (product_id),

    CONSTRAINT fk_product_supplier
        FOREIGN KEY (supplier_id)
        REFERENCES supplier(supplier_id)
        ON UPDATE CASCADE
        ON DELETE SET NULL,

    CONSTRAINT fk_product_created_by
        FOREIGN KEY (created_by)
        REFERENCES account(account_id)
        ON UPDATE CASCADE
        ON DELETE SET NULL,

    INDEX idx_product_supplier (supplier_id),
    INDEX idx_product_created_by (created_by)
) ENGINE=InnoDB;

-- =========================================================
-- INVENTORY
-- =========================================================
CREATE TABLE IF NOT EXISTS inventory (
    inventory_id       VARCHAR(50) NOT NULL,
    product_id         VARCHAR(50),
    quantity_in_stock  INT NOT NULL DEFAULT 0,
    last_updated       DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    created_by         VARCHAR(50),

    PRIMARY KEY (inventory_id),

    CONSTRAINT fk_inventory_product
        FOREIGN KEY (product_id)
        REFERENCES product(product_id)
        ON UPDATE CASCADE
        ON DELETE SET NULL,

    CONSTRAINT fk_inventory_created_by
        FOREIGN KEY (created_by)
        REFERENCES account(account_id)
        ON UPDATE CASCADE
        ON DELETE SET NULL,

    INDEX idx_inventory_product (product_id),
    INDEX idx_inventory_created_by (created_by)
) ENGINE=InnoDB;

-- =========================================================
-- ORDERS
-- =========================================================
CREATE TABLE IF NOT EXISTS orders (
    order_id      VARCHAR(50) NOT NULL,
    customer_id   VARCHAR(50) NOT NULL,
    product_id    VARCHAR(50),
    quantity      INT NOT NULL,
    order_date    DATETIME NOT NULL,
    total_amount  DECIMAL(15,2) NOT NULL,
    status        VARCHAR(50) NOT NULL,
    created_by    VARCHAR(50),

    PRIMARY KEY (order_id),

    CONSTRAINT fk_orders_product
        FOREIGN KEY (product_id)
        REFERENCES product(product_id)
        ON UPDATE CASCADE
        ON DELETE SET NULL,

    CONSTRAINT fk_orders_created_by
        FOREIGN KEY (created_by)
        REFERENCES account(account_id)
        ON UPDATE CASCADE
        ON DELETE SET NULL,

    INDEX idx_orders_product (product_id),
    INDEX idx_orders_created_by (created_by),
    INDEX idx_orders_customer (customer_id)
) ENGINE=InnoDB;

-- =========================================================
-- WAREHOUSE
-- =========================================================
CREATE TABLE IF NOT EXISTS warehouse (
    warehouse_id VARCHAR(50) NOT NULL,
    name         VARCHAR(150) NOT NULL,
    location     VARCHAR(255),
    capacity     INT NOT NULL DEFAULT 0,
    created_by   VARCHAR(50),

    PRIMARY KEY (warehouse_id),

    CONSTRAINT fk_warehouse_created_by
        FOREIGN KEY (created_by)
        REFERENCES account(account_id)
        ON UPDATE CASCADE
        ON DELETE SET NULL,

    INDEX idx_warehouse_created_by (created_by)
) ENGINE=InnoDB;

-- =========================================================
-- TRANSPORTATION
-- =========================================================
CREATE TABLE IF NOT EXISTS transportation (
    shipment_id VARCHAR(50) NOT NULL,
    order_id    VARCHAR(50),
    carrier_id  VARCHAR(100),
    status      VARCHAR(50) NOT NULL,
    created_by  VARCHAR(50),

    PRIMARY KEY (shipment_id),

    CONSTRAINT fk_transportation_order
        FOREIGN KEY (order_id)
        REFERENCES orders(order_id)
        ON UPDATE CASCADE
        ON DELETE SET NULL,

    CONSTRAINT fk_transportation_created_by
        FOREIGN KEY (created_by)
        REFERENCES account(account_id)
        ON UPDATE CASCADE
        ON DELETE SET NULL,

    INDEX idx_transportation_order (order_id),
    INDEX idx_transportation_created_by (created_by)
) ENGINE=InnoDB;
