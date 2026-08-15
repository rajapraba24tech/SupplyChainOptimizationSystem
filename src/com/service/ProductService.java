package com.service;

import java.util.List;

import com.exception.SupplyChainException;
import com.management.ProductManagement;
import com.model.Account;
import com.model.Product;
import com.model.Supplier;
import com.util.ApplicationUtil;

public class ProductService {

    private ProductManagement productManagement = new ProductManagement();
    private SupplierService supplierService = new SupplierService();

    public String generateProductId(String productName) {
        return ApplicationUtil.generateUniqueId("PROD", productName);
    }

    public boolean insert(Product product, Account currentAccount) throws Exception {
        if (currentAccount == null) {
            throw new SupplyChainException("Please login as admin first.");
        }

        if (product.getUnitPrice() <= 0) {
            throw new SupplyChainException("Unit price must be greater than 0.");
        }

        if (product.getSupplier() == null) {
            throw new SupplyChainException("Supplier details required.");
        }

        return productManagement.insertProduct(product);
    }

    public boolean update(Product product, Account currentAccount) throws Exception {
        if (currentAccount == null) {
            throw new SupplyChainException("Please login as admin first.");
        }

        if (productManagement.retrieveProduct(product.getProductId(), currentAccount.getAccountId()) == null) {
            throw new SupplyChainException("Product ID not found in your account.");
        }

        if (product.getUnitPrice() <= 0) {
            throw new SupplyChainException("Unit price must be greater than 0.");
        }

        return productManagement.updateProduct(product);
    }

    public boolean delete(String productId, Account currentAccount) throws Exception {
        if (currentAccount == null) {
            throw new SupplyChainException("Please login as admin first.");
        }

        if (productManagement.retrieveProduct(productId, currentAccount.getAccountId()) == null) {
            throw new SupplyChainException("Product ID not found in your account.");
        }

        return productManagement.deleteProduct(productId, currentAccount.getAccountId());
    }

    public Product retrieve(String productId, Account currentAccount) throws Exception {
        if (currentAccount == null) {
            throw new SupplyChainException("Please login as admin first.");
        }

        Product product = productManagement.retrieveProduct(productId, currentAccount.getAccountId());

        if (product == null) {
            throw new SupplyChainException("Product ID not found in your account.");
        }

        return product;
    }

    public List<Product> retrieveAll(Account currentAccount) throws Exception {
        if (currentAccount == null) {
            throw new SupplyChainException("Please login as admin first.");
        }

        return productManagement.retrieveAllProducts(currentAccount.getAccountId());
    }

    public Supplier getSupplierObject(String supplierId, Account currentAccount) throws Exception {
        return supplierService.retrieve(supplierId, currentAccount);
    }
    public List<Product> retrieveAllForUser(Account currentAccount) throws Exception {
        if (currentAccount == null) {
            throw new SupplyChainException("Please login first.");
        }

        if (!currentAccount.getRole().equalsIgnoreCase("USER")) {
            throw new SupplyChainException("This option is only for user account.");
        }

        return productManagement.retrieveAllProductsForUser();
    }
    
    public Product retrieveForOrder(String productId) throws Exception {
        Product product = productManagement.retrieveProductForOrder(productId);

        if (product == null) {
            throw new SupplyChainException("Product ID not found in available products.");
        }

        return product;
    }
}