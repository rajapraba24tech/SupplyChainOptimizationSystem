package com.client;

import java.util.List;

import java.util.Scanner;
import com.model.ConsumerProduct;
import com.model.IndustrialProduct;
import com.model.Inventory;
import com.model.Order;
import com.model.Product;
import com.model.Supplier;
import com.model.Transportation;
import com.model.Warehouse;
import com.service.InventoryService;
import com.service.OrderService;
import com.service.ProductService;
import com.service.SupplierService;
import com.service.TransportationService;
import com.service.WarehouseService;
import com.util.ApplicationUtil;
import java.nio.file.*;
import com.model.Account;
import com.service.AccountService;
import com.exception.SupplyChainException;
import java.time.LocalDateTime;


public class UserInterface {

    private static Scanner scanner = new Scanner(System.in);

    private static SupplierService supplierService = new SupplierService();
    private static ProductService productService = new ProductService();
    private static InventoryService inventoryService = new InventoryService();
    private static OrderService orderService = new OrderService();
    private static WarehouseService warehouseService = new WarehouseService();
    private static TransportationService transportationService = new TransportationService();
    private static AccountService accountService = new AccountService();

    private static Account currentAccount = null;


    
    public static void main(String[] args) {
        // Force UTF-8 output regardless of the OS/terminal's default codepage.
        // Without this, the box-drawing characters (= | + + etc.) used all
        // over this UI print as "?????" on many terminals (notably Windows
        // CMD, whose default codepage is not UTF-8), making the app look
        // broken even though the logic underneath is fine.
        try {
            System.setOut(new java.io.PrintStream(System.out, true, "UTF-8"));
            System.setErr(new java.io.PrintStream(System.err, true, "UTF-8"));
        } catch (Exception ignored) {
        }

//----banner text----
    	
    	 try {
    		 System.out.println("===========================================================================================================================================================");
    		 System.out.println("===========================================================================================================================================================");
    		 System.out.println();
             String banner = Files.readString(Path.of("assests/banner.txt"));
             System.out.println(banner);
             System.out.println();
            
             System.out.println("===========================================================================================================================================================");
             System.out.print("             Welcome to all !!                                                                                            ");
             System.out.println("Enjoy your shopping!!");
             System.out.println("===========================================================================================================================================================");
         } catch (Exception e) {
             System.out.println("banner.txt file not found!");
         }
    	 
//----Roles-----
    	 while (true) {

    		    String gap = " ".repeat(50);

    		    System.out.println("\n\n");
    		    System.out.println(gap + "========================================");
    		    System.out.println(gap + "|              LOGIN MENU              |");
    		    System.out.println(gap + "========================================");
    		    System.out.println(gap + "|  [1] Admin Login                     |");
    		    System.out.println(gap + "|  [2] User Login                      |");
    		    System.out.println(gap + "|  [3] Continue                        |");
    		    System.out.println(gap + "|  [4] Exit                            |");
    		    System.out.println(gap + "========================================");
    		    System.out.println("\n\n");

    		    System.out.println("===========================================================================================================================================================");
    		    int choice = ApplicationUtil.readInt(scanner, ">>>Enter your choice: ");
    		    System.out.println("===========================================================================================================================================================");

    		    try {
    		        switch (choice) {
    		            case 1:
    		                adminLogin();
    		                break;

    		            case 2:
    		                userLogin();
    		                break;

    		            case 3:
    		                superAdminMenu();
    		                break;

    		            case 4:
    		            	 String thankyou = Files.readString(Path.of("assests/thankyou.txt"));
    		                 System.out.println(thankyou);
    		                 
    		                 System.out.println("===========================================================================================================================================================");
    		                 
    		                 
    		                return;

    		            default:
    		                System.out.println("Invalid choice.");
    		        }
    		    } catch (Exception e) {
    		        System.out.println("Error: " + e.getMessage());
    		    }
    		}
    }
    

    private static void adminLogin() throws Exception {

        System.out.println("\n========== ADMIN LOGIN ==========");

        String username = ApplicationUtil.readString(scanner, ">>>Enter username: ");
        String password = ApplicationUtil.readString(scanner, ">>>Enter password: ");

        currentAccount = accountService.login(username, password, "ADMIN");

        System.out.println("\n>>>ADMIN LOGIN SUCCESSFUL<<<");
        System.out.println("Welcome Admin: " + currentAccount.getUsername());

        adminMenu();

        currentAccount = null;
    }

    private static void userLogin() throws Exception {

        System.out.println("\n========== USER LOGIN ==========");

        String username = ApplicationUtil.readString(scanner, ">>>Enter username: ");
        String password = ApplicationUtil.readString(scanner, ">>>Enter password: ");

        currentAccount = accountService.login(username, password, "USER");

        System.out.println("\n>>>USER LOGIN SUCCESSFUL<<<");
        System.out.println("Welcome User: " + currentAccount.getUsername());

        userMenu();

        currentAccount = null;
    }
    
    private static void superAdminMenu() throws Exception {

        while (true) {

            String gap = " ".repeat(50);

            System.out.println("\n\n");
            System.out.println(gap + "==============================================");
            System.out.println(gap + "|              ACCOUNT SETUP MENU            |");
            System.out.println(gap + "==============================================");
            System.out.println(gap + "|  [1] Create Admin Account                  |");
            System.out.println(gap + "|  [2] Create User Account                   |");
            System.out.println(gap + "|  [3] View Admin Accounts                   |");
            System.out.println(gap + "|  [4] View User Accounts                    |");
            System.out.println(gap + "|  [5] Back                                  |");
            System.out.println(gap + "==============================================");
            System.out.println("\n\n");

            System.out.println("===========================================================================================================================================================");
            int choice = ApplicationUtil.readInt(scanner, ">>>Enter your choice: ");
            System.out.println("===========================================================================================================================================================");

            switch (choice) {
                case 1:
                    createAccount("ADMIN");
                    break;

                case 2:
                    createAccount("USER");
                    break;

                case 3:
                    viewAccounts("ADMIN");
                    break;

                case 4:
                    viewAccounts("USER");
                    break;

                case 5:
                    System.out.println(">>>Back to login menu<<<");
                    return;

                default:
                    System.out.println("Invalid choice.");
            }
        }
    }

    private static void createAccount(String role) throws Exception {

        System.out.println("\n========== CREATE " + role + " ACCOUNT ==========");

        while (true) {
            try {
                String username = ApplicationUtil.readString(scanner, ">>>Enter username: ");
                String password = ApplicationUtil.readString(scanner, ">>>Enter password: ");

                String accountId = accountService.generateAccountId(username, role);

                Account account = new Account(
                        accountId,
                        username,
                        password,
                        role
                );

                if (accountService.createAccount(account)) {
                    System.out.println("\n>>>" + role + " ACCOUNT CREATED SUCCESSFULLY<<<");
                    System.out.println("==============================================");
                    System.out.println("     Account ID : " + accountId);
                    System.out.println("     Username   : " + username);
                    System.out.println("     Role       : " + role);
                    System.out.println("==============================================");
                }

                String again = ApplicationUtil.readString(scanner,
                        "\n>>>Do you want to create one more " + role + "? (y/n): ");

                if (!again.equalsIgnoreCase("y")) {
                    break;
                }

                System.out.println("===========================================================================================================================================================");

            } catch (Exception e) {
                System.out.println("Error: " + e.getMessage());

                String retry = ApplicationUtil.readString(scanner,
                        "\n>>>Do you want to try again? (y/n): ");

                if (!retry.equalsIgnoreCase("y")) {
                    break;
                }
            }
        }
    }

    private static void viewAccounts(String role) throws Exception {

        List<Account> accounts;

        if (role.equalsIgnoreCase("ADMIN")) {
            accounts = accountService.retrieveAdmins();
        } else {
            accounts = accountService.retrieveUsers();
        }

        if (accounts.isEmpty()) {
            System.out.println(">>>No " + role + " accounts found<<<");
            return;
        }

        int count = 1;

        for (Account account : accounts) {
            System.out.println("\n" + role + " " + count + ":");
            account.displayAccountDetails();
            count++;
        }

        System.out.println("===========================================================================================================================================================");
    }
//------------- --------------------------Admin oda actions----------------------------------------
    private static void adminMenu() throws Exception {
        while (true) {
        	String gap = " ".repeat(50);
        	System.out.println("\n\n");
        	System.out.println(gap + "==============================================");
        	System.out.println(gap + "|                 ADMIN MENU                 |");
        	System.out.println(gap + "==============================================");
        	System.out.println(gap + "|  [1] Supplier Management                   |");
        	System.out.println(gap + "|  [2] Product Management                    |");
        	System.out.println(gap + "|  [3] Inventory Management                  |");
        	System.out.println(gap + "|  [4] Order Management                      |");
        	System.out.println(gap + "|  [5] Warehouse Management                  |");
        	System.out.println(gap + "|  [6] Transportation Management             |");
        	System.out.println(gap + "|  [7] Logout                                |");
        	System.out.println(gap + "==============================================");
        	System.out.println("\n\n");

        	System.out.println("===========================================================================================================================================================");
            int choice = ApplicationUtil.readInt(scanner, "Enter your choice: ");
            System.out.println("===========================================================================================================================================================");

            switch (choice) {
                case 1:
                    supplierMenu();
                    break;

                case 2:
                    productMenu();
                    break;

                case 3:
                    inventoryMenu();
                    break;

                case 4:
                    orderMenu();
                    break;

                case 5:
                    warehouseMenu();
                    break;

                case 6:
                    transportationMenu();
                    break;

                case 7:
                    return;

                default:
                    System.out.println("Invalid choice.");
            }
        }
    }

    private static void userMenu() throws Exception {
        while (true) {
            try {
                String gap = " ".repeat(50);
                System.out.println(gap + "+========================================+");
                System.out.println(gap + "|                USER MENU               |");
                System.out.println(gap + "+========================================+");
                System.out.println(gap + "|  [1] View All Products                 |");
                System.out.println(gap + "|  [2] Place Order                       |");
                System.out.println(gap + "|  [3] Track Order                       |");
                System.out.println(gap + "|  [4] Track Shipment                    |");
                System.out.println(gap + "|  [5] View Inventory Availability       |");
                System.out.println(gap + "|  [6] Logout                            |");
                System.out.println(gap + "+========================================+");

                System.out.println("===========================================================================================================================================================");
                int choice = ApplicationUtil.readInt(scanner, ">>> Enter your choice: ");
                System.out.println("===========================================================================================================================================================");

                switch (choice) {
                    case 1:
                    	viewAllProductsForUser();
                        break;

                    case 2:
                        insertOrder();
                        break;

                    case 3:
                        retrieveOrder();
                        break;

                    case 4:
                    	retrieveTransportationByOrderId();
                        break;

                    case 5:
                    	viewAllInventoryForUser();
                        break;

                    case 6:
                        System.out.println(gap + ">>> Logged out from user menu...");
                        return;

                    default:
                        System.out.println(gap + ">>> Invalid choice. Please choose between 1 to 6.");
                }

            } catch (Exception e) {
                String gap = " ".repeat(50);
                System.out.println(gap + "+========================================+");
                System.out.println(gap + "|              ERROR OCCURRED            |");
                System.out.println(gap + "+========================================+");
                System.out.println(gap + "|  " + e.getMessage());
                System.out.println(gap + "+========================================+");
            }
        }
    }
    
    private static void viewAllProductsForUser() throws Exception {
        List<Product> products = productService.retrieveAllForUser(currentAccount);

        if (products.isEmpty()) {
            System.out.println(">>>No products available<<<");
            return;
        }

        int count = 1;

        for (Product product : products) {
            System.out.println("\nProduct " + count + ":");
            product.displayProductDetails();
            count++;
        }

        System.out.println("===========================================================================================================================================================");
    }
    
    private static void viewAllInventoryForUser() throws Exception {
        List<Inventory> inventoryList = inventoryService.retrieveAllForUser(currentAccount);

        if (inventoryList.isEmpty()) {
            System.out.println(">>>No inventory available<<<");
            return;
        }

        int count = 1;

        for (Inventory inventory : inventoryList) {
            System.out.println("\nInventory " + count + ":");
            inventory.displayInventoryDetails();
            count++;
        }

        System.out.println("===========================================================================================================================================================");
    }
//xxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxx
//xxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxx
    
    private static void supplierMenu() throws Exception {
    	String suppliertxt = Files.readString(Path.of("assests/suppliermanagement.txt"));
        System.out.println(suppliertxt);
        while (true) {
        	
        	String gap = " ".repeat(50);
        	System.out.println(gap + "==============================================");
        	System.out.println(gap + "|               SUPPLIER MENU                |");
        	System.out.println(gap + "==============================================");
        	System.out.println(gap + "|  [1] Insert Supplier                       |");
        	System.out.println(gap + "|  [2] Update Supplier                       |");
        	System.out.println(gap + "|  [3] Delete Supplier                       |");
        	System.out.println(gap + "|  [4] Retrieve Supplier                     |");
        	System.out.println(gap + "|  [5] Retrieve All Suppliers                |");
        	System.out.println(gap + "|  [6] Back                                  |");
        	System.out.println(gap + "==============================================");

        	System.out.println("===========================================================================================================================================================");
            int choice = ApplicationUtil.readInt(scanner, "Enter your choice: ");
            System.out.println("===========================================================================================================================================================");

            switch (choice) {
                case 1:
                    insertSupplier();
                    break;

                case 2:
                    updateSupplier();
                    break;

                case 3:
                    deleteSupplier();
                    break;

                case 4:
                    retrieveSupplier();
                    break;

                case 5:
                    viewAllSuppliers();
                    break;

                case 6:
                	
                	System.out.println(">>>Exit from this block<<<");
                	System.out.println("===========================================================================================================================================================");
                	
                    return;

                default:
                    System.out.println("Invalid choice.");
            }
        }
    }
    

    
//---INSERT SUPPLIER----------
    private static void insertSupplier() throws Exception {
        System.out.println(">>>SUPPLIER INSERTION\n");
        while (true) {
            try {
                String name = ApplicationUtil.readString(scanner, ">>>Enter supplier name: ");
                String id = supplierService.generateSupplierId(name);

                String contact = ApplicationUtil.readString(scanner, ">>>Enter contact person: ");
                String email = ApplicationUtil.readString(scanner, ">>>Enter email: ");
                String phone = ApplicationUtil.readString(scanner, ">>>Enter phone: ");

                Supplier supplier = new Supplier(id, name, contact, email, phone, currentAccount);

                if (supplierService.insert(supplier, currentAccount)) {
                    System.out.println("\n>>>SUPPLIER INSERTED SUCCESSFULLY<<<");
                    System.out.println("==============================================");
                    System.out.println("     Supplier ID: " + id + "           ");
                    System.out.println("     Created By : " + currentAccount.getUsername() + "           ");
                    System.out.println("==============================================");
                }

                String again = ApplicationUtil.readString(scanner, "\n>>>Do you want to add one more supplier? (y/n): ");
                if (!again.equalsIgnoreCase("y")) {
                    break;
                }
                System.out.println("===========================================================================================================================================================");
            } catch (Exception e) {
                System.out.println("Error: " + e.getMessage());

                String retry = ApplicationUtil.readString(scanner,
                        "\n>>>Do you want to try again? (y/n): ");
                System.out.println("===========================================================================================================================================================");

                if (!retry.equalsIgnoreCase("y")) {
                    break;
                }
            }
        }
    }
    

 //supplier update---
    private static void updateSupplier() throws Exception {
        System.out.println(">>>SUPPLIER UPDATION\n");

        while (true) {
            try {
                String id = ApplicationUtil.readString(scanner, ">>>Enter supplier ID: ");

                Supplier existing = supplierService.retrieve(id, currentAccount);

                System.out.println();
                System.out.println(">>>Current Details:");
                System.out.println("    Name           : " + existing.getName());
                System.out.println("    Contact Person : " + existing.getContactPerson());
                System.out.println("    Email          : " + existing.getEmail());
                System.out.println("    Phone          : " + existing.getPhone());

                String name = existing.getName();
                String contact = existing.getContactPerson();
                String email = existing.getEmail();
                String phone = existing.getPhone();

                System.out.println("\n>>>Which field do you want to update? (name / contact / email / phone / all): ");
                String field = ApplicationUtil.readString(scanner, ">>>Your choice: ").trim().toLowerCase();

                switch (field) {
                    case "name":
                        name = ApplicationUtil.readString(scanner, ">>>Enter new name: ");
                        break;

                    case "contact":
                    case "contact person":
                        contact = ApplicationUtil.readString(scanner, ">>>Enter new contact person: ");
                        break;

                    case "email":
                    case "gmail":
                        email = ApplicationUtil.readString(scanner, ">>>Enter new email: ");
                        break;

                    case "phone":
                    case "mobile":
                    case "number":
                        phone = ApplicationUtil.readString(scanner, ">>>Enter new phone: ");
                        break;

                    case "all":
                        name = ApplicationUtil.readString(scanner, ">>>Enter new name [" + name + "]: ").trim();
                        contact = ApplicationUtil.readString(scanner, ">>>Enter new contact person [" + contact + "]: ").trim();
                        email = ApplicationUtil.readString(scanner, ">>>Enter new email [" + email + "]: ").trim();
                        phone = ApplicationUtil.readString(scanner, ">>>Enter new phone [" + phone + "]: ").trim();

                        if (name.isEmpty())    name = existing.getName();
                        if (contact.isEmpty()) contact = existing.getContactPerson();
                        if (email.isEmpty())   email = existing.getEmail();
                        if (phone.isEmpty())   phone = existing.getPhone();
                        break;

                    default:
                        throw new IllegalArgumentException("Unrecognized field '" + field
                                + "'. Type one of: name, contact, email, phone, all.");
                }

                Supplier supplier = new Supplier(id, name, contact, email, phone, currentAccount);

                if (supplierService.update(supplier, currentAccount)) {
                    System.out.println("\n>>>SUPPLIER UPDATED SUCCESSFULLY<<<");
                    System.out.println("    Name           : " + name);
                    System.out.println("    Contact Person : " + contact);
                    System.out.println("    Email          : " + email);
                    System.out.println("    Phone          : " + phone);
                }

                String again = ApplicationUtil.readString(scanner,
                        "\n>>>Do you want to update one more supplier? (y/n): ");
                if (!again.equalsIgnoreCase("y")) {
                    break;
                }
                System.out.println("===========================================================================================================================================================");
            } catch (Exception e) {
                System.out.println("Error: " + e.getMessage());

                String retry = ApplicationUtil.readString(scanner,
                        "\n>>>Do you want to try again? (y/n): ");
                System.out.println("===========================================================================================================================================================");

                if (!retry.equalsIgnoreCase("y")) {
                    break;
                }
            }
        }
    }
//DELETION OF SUPPLIER
    private static void deleteSupplier() throws Exception {
        String id = ApplicationUtil.readString(scanner, ">>>Enter supplier ID: ");

        if (supplierService.delete(id, currentAccount)) {
            System.out.println(">>>SUPPLIER DELETED SUCCESSFULLY<<<");
        }
    }
//VIEW ONE SUPPLIERS-----
    private static void retrieveSupplier() throws Exception {
        String id = ApplicationUtil.readString(scanner, ">>>Enter supplier ID: ");
        Supplier supplier = supplierService.retrieve(id, currentAccount);
        supplier.displaySupplierDetails();
    }
//VIEW ALL SUPPLIERS
    private static void viewAllSuppliers() throws Exception {
        List<Supplier> suppliers = supplierService.retrieveAll(currentAccount);

        if (suppliers.isEmpty()) {
            System.out.println(">>>No suppliers found for this admin account<<<");
            return;
        }

        int count = 1;

        for (Supplier supplier : suppliers) {
            System.out.println("\nSupplier " + count + ":");
            supplier.displaySupplierDetails();
            count++;
        }
    }
    
   
    
//xxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxx
//xxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxx
//product actions
    private static void productMenu() throws Exception {
    	

        while (true) {

            String gap = " ".repeat(50);
            System.out.println(gap + "==============================================");
            System.out.println(gap + "|                PRODUCT MENU                |");
            System.out.println(gap + "==============================================");
            System.out.println(gap + "|  [1] Insert Product                        |");
            System.out.println(gap + "|  [2] Update Product                        |");
            System.out.println(gap + "|  [3] Delete Product                        |");
            System.out.println(gap + "|  [4] Retrieve Product                      |");
            System.out.println(gap + "|  [5] Retrieve All Products                 |");
            System.out.println(gap + "|  [6] Back                                  |");
            System.out.println(gap + "==============================================");

            System.out.println("===========================================================================================================================================================");
            int choice = ApplicationUtil.readInt(scanner, "Enter your choice: ");
            System.out.println("===========================================================================================================================================================");

            try {
                switch (choice) {
                    case 1:
                        insertProduct();
                        break;

                    case 2:
                        updateProduct();
                        break;

                    case 3:
                        deleteProduct();
                        break;

                    case 4:
                        retrieveProduct();
                        break;

                    case 5:
                        viewAllProducts();
                        break;

                    case 6:
                        System.out.println(">>>Exit from this block<<<");
                        System.out.println("===========================================================================================================================================================");
                        return;

                    default:
                        System.out.println(">>>Invalid choice<<<");
                }
            } catch (Exception e) {
                System.out.println("Error: " + e.getMessage());
                System.out.println("===========================================================================================================================================================");
            }
        }
    }

    private static Product getProductInput(boolean updateMode) throws Exception {

        String productId = "";

        if (updateMode) {
            productId = ApplicationUtil.readString(scanner, ">>>Enter product ID: ");
        }

        String name = ApplicationUtil.readString(scanner, ">>>Enter product name: ");

        if (!updateMode) {
            productId = productService.generateProductId(name);
        }

        String description = ApplicationUtil.readString(scanner, ">>>Enter description: ");
        double price = ApplicationUtil.readDouble(scanner, ">>>Enter unit price: ");

        String supplierId = ApplicationUtil.readString(scanner, ">>>Enter supplier ID: ");
        Supplier supplier = productService.getSupplierObject(supplierId, currentAccount);

        System.out.println("\n>>>Select Category:");
        System.out.println("==============================================");
        System.out.println("     [1] ConsumerProduct");
        System.out.println("     [2] IndustrialProduct");
        System.out.println("==============================================");

        int categoryChoice = ApplicationUtil.readInt(scanner, ">>>Enter category choice: ");

        if (categoryChoice == 1) {
            String warranty = ApplicationUtil.readString(scanner, ">>>Enter warranty period: ");
            String expiry = ApplicationUtil.readString(scanner, ">>>Enter expiry date: ");

            return new ConsumerProduct(
                    productId,
                    name,
                    description,
                    price,
                    "ConsumerProduct",
                    supplier,
                    warranty,
                    expiry,
                    currentAccount
            );
        }

        if (categoryChoice == 2) {
            String material = ApplicationUtil.readString(scanner, ">>>Enter material type: ");
            String safety = ApplicationUtil.readString(scanner, ">>>Enter safety rating: ");

            return new IndustrialProduct(
                    productId,
                    name,
                    description,
                    price,
                    "IndustrialProduct",
                    supplier,
                    material,
                    safety,
                    currentAccount
            );
        }

        throw new IllegalArgumentException("Invalid product category choice.");
    }
    
    
//add product
    private static void insertProduct() throws Exception {
        System.out.println(">>>PRODUCT INSERTION\n");

        while (true) {
            try {
                Product product = getProductInput(false);

                if (productService.insert(product, currentAccount)) {
                    System.out.println("\n>>>PRODUCT INSERTED SUCCESSFULLY<<<");
                    System.out.println("==============================================");
                    System.out.println("     Product ID : " + product.getProductId());
                    System.out.println("     Supplier   : " + product.getSupplier().getName());
                    System.out.println("     Created By : " + currentAccount.getUsername());
                    System.out.println("==============================================");
                }

                String again = ApplicationUtil.readString(scanner, "\n>>>Do you want to add one more product? (y/n): ");

                if (!again.equalsIgnoreCase("y")) {
                    break;
                }

                System.out.println("===========================================================================================================================================================");

            } catch (Exception e) {
                System.out.println("Error: " + e.getMessage());

                String retry = ApplicationUtil.readString(scanner,
                        "\n>>>Do you want to try again? (y/n): ");
                System.out.println("===========================================================================================================================================================");

                if (!retry.equalsIgnoreCase("y")) {
                    break;
                }
            }
        }
    }
// update product--
    private static void updateProduct() throws Exception {
        System.out.println(">>>PRODUCT UPDATION\n");

        while (true) {
            try {
                Product product = getProductUpdateInput();

                if (productService.update(product, currentAccount)) {
                    System.out.println("\n>>>PRODUCT UPDATED SUCCESSFULLY<<<");
                }

                String again = ApplicationUtil.readString(scanner,
                        "\n>>>Do you want to update one more product? (y/n): ");

                if (!again.equalsIgnoreCase("y")) {
                    break;
                }

                System.out.println("===========================================================================================================================================================");

            } catch (Exception e) {
                System.out.println("Error: " + e.getMessage());

                String retry = ApplicationUtil.readString(scanner,
                        "\n>>>Do you want to try again? (y/n): ");
                System.out.println("===========================================================================================================================================================");

                if (!retry.equalsIgnoreCase("y")) {
                    break;
                }
            }
        }
    }

    // Builds an updated Product from only the fields the user chooses to
    // change. The category (Consumer vs Industrial) of an existing product
    // is not switchable here -- only its own fields are editable -- since
    // changing subtype mid-update would need a different set of columns
    // filled in and isn't a normal "edit a product" action.
    private static Product getProductUpdateInput() throws Exception {

        String productId = ApplicationUtil.readString(scanner, ">>>Enter product ID: ");

        Product existing = productService.retrieve(productId, currentAccount);

        String name = existing.getName();
        String description = existing.getDescription();
        double price = existing.getUnitPrice();
        Supplier supplier = existing.getSupplier();

        String warranty = existing instanceof ConsumerProduct ? ((ConsumerProduct) existing).getWarrantyPeriod() : null;
        String expiry = existing instanceof ConsumerProduct ? ((ConsumerProduct) existing).getExpiryDate() : null;
        String material = existing instanceof IndustrialProduct ? ((IndustrialProduct) existing).getMaterialType() : null;
        String safety = existing instanceof IndustrialProduct ? ((IndustrialProduct) existing).getSafetyRating() : null;

        System.out.println();
        System.out.println(">>>Current Details:");
        System.out.println("    Name        : " + name);
        System.out.println("    Description : " + description);
        System.out.println("    Unit Price  : " + price);
        System.out.println("    Supplier ID : " + supplier.getSupplierId());
        if (existing instanceof ConsumerProduct) {
            System.out.println("    Warranty    : " + warranty);
            System.out.println("    Expiry Date : " + expiry);
        } else if (existing instanceof IndustrialProduct) {
            System.out.println("    Material    : " + material);
            System.out.println("    Safety      : " + safety);
        }

        System.out.println("\n>>>Which field do you want to update? "
                + "(name / description / price / supplier"
                + (existing instanceof ConsumerProduct ? " / warranty / expiry" : "")
                + (existing instanceof IndustrialProduct ? " / material / safety" : "")
                + " / all): ");
        String field = ApplicationUtil.readString(scanner, ">>>Your choice: ").trim().toLowerCase();

        switch (field) {
            case "name":
                name = ApplicationUtil.readString(scanner, ">>>Enter new name: ");
                break;

            case "description":
                description = ApplicationUtil.readString(scanner, ">>>Enter new description: ");
                break;

            case "price":
                price = parsePrice(ApplicationUtil.readString(scanner, ">>>Enter new unit price: "));
                break;

            case "supplier":
                String newSupplierId = ApplicationUtil.readString(scanner, ">>>Enter new supplier ID: ");
                supplier = productService.getSupplierObject(newSupplierId, currentAccount);
                break;

            case "warranty":
                if (!(existing instanceof ConsumerProduct)) {
                    throw new IllegalArgumentException("This is not a ConsumerProduct.");
                }
                warranty = ApplicationUtil.readString(scanner, ">>>Enter new warranty period: ");
                break;

            case "expiry":
                if (!(existing instanceof ConsumerProduct)) {
                    throw new IllegalArgumentException("This is not a ConsumerProduct.");
                }
                expiry = ApplicationUtil.readString(scanner, ">>>Enter new expiry date: ");
                break;

            case "material":
                if (!(existing instanceof IndustrialProduct)) {
                    throw new IllegalArgumentException("This is not an IndustrialProduct.");
                }
                material = ApplicationUtil.readString(scanner, ">>>Enter new material type: ");
                break;

            case "safety":
                if (!(existing instanceof IndustrialProduct)) {
                    throw new IllegalArgumentException("This is not an IndustrialProduct.");
                }
                safety = ApplicationUtil.readString(scanner, ">>>Enter new safety rating: ");
                break;

            case "all": {
                String nameIn = ApplicationUtil.readString(scanner, ">>>Enter new name [" + name + "]: ").trim();
                String descIn = ApplicationUtil.readString(scanner, ">>>Enter new description [" + description + "]: ").trim();
                String priceIn = ApplicationUtil.readString(scanner, ">>>Enter new unit price [" + price + "]: ").trim();
                String supIn = ApplicationUtil.readString(scanner, ">>>Enter new supplier ID [" + supplier.getSupplierId() + "]: ").trim();

                if (!nameIn.isEmpty()) name = nameIn;
                if (!descIn.isEmpty()) description = descIn;
                if (!priceIn.isEmpty()) price = parsePrice(priceIn);
                if (!supIn.isEmpty()) supplier = productService.getSupplierObject(supIn, currentAccount);

                if (existing instanceof ConsumerProduct) {
                    String wIn = ApplicationUtil.readString(scanner, ">>>Enter new warranty period [" + warranty + "]: ").trim();
                    String eIn = ApplicationUtil.readString(scanner, ">>>Enter new expiry date [" + expiry + "]: ").trim();
                    if (!wIn.isEmpty()) warranty = wIn;
                    if (!eIn.isEmpty()) expiry = eIn;
                } else if (existing instanceof IndustrialProduct) {
                    String mIn = ApplicationUtil.readString(scanner, ">>>Enter new material type [" + material + "]: ").trim();
                    String sIn = ApplicationUtil.readString(scanner, ">>>Enter new safety rating [" + safety + "]: ").trim();
                    if (!mIn.isEmpty()) material = mIn;
                    if (!sIn.isEmpty()) safety = sIn;
                }
                break;
            }

            default:
                throw new IllegalArgumentException("Unrecognized field '" + field + "'.");
        }

        if (existing instanceof ConsumerProduct) {
            return new ConsumerProduct(productId, name, description, price, "ConsumerProduct",
                    supplier, warranty, expiry, currentAccount);
        }

        if (existing instanceof IndustrialProduct) {
            return new IndustrialProduct(productId, name, description, price, "IndustrialProduct",
                    supplier, material, safety, currentAccount);
        }

        return new Product(productId, name, description, price, existing.getCategory(), supplier, currentAccount);
    }

    private static double parsePrice(String input) {
        try {
            return Double.parseDouble(input.trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Invalid price entered.");
        }
    }
    
//delete product
    private static void deleteProduct() throws Exception {
        String id = ApplicationUtil.readString(scanner, ">>>Enter product ID: ");

        if (productService.delete(id, currentAccount)) {
            System.out.println(">>>PRODUCT DELETED SUCCESSFULLY<<<");
        }
    }
// view one product ------------------
    private static void retrieveProduct() throws Exception {
        String id = ApplicationUtil.readString(scanner, ">>>Enter product ID: ");

        Product product = productService.retrieve(id, currentAccount);

        product.displayProductDetails();
    }
//view all products
    private static void viewAllProducts() throws Exception {
        List<Product> products = productService.retrieveAll(currentAccount);

        if (products.isEmpty()) {
            System.out.println(">>>No products found for this admin account<<<");
            return;
        }

        int count = 1;

        for (Product product : products) {
            System.out.println("\nProduct " + count + ":");
            product.displayProductDetails();
            count++;
        }
    }
    
    
//xxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxx
//xxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxx
    private static void inventoryMenu() throws Exception {
    	String inventorytxt = Files.readString(Path.of("assests/inventorymanagement.txt"));
        System.out.println(inventorytxt);
        while (true) {

            String gap = " ".repeat(50);
            System.out.println(gap + "==============================================");
            System.out.println(gap + "|               INVENTORY MENU               |");
            System.out.println(gap + "==============================================");
            System.out.println(gap + "|  [1] Insert Inventory                      |");
            System.out.println(gap + "|  [2] Update Inventory                      |");
            System.out.println(gap + "|  [3] Delete Inventory                      |");
            System.out.println(gap + "|  [4] Retrieve Inventory                    |");
            System.out.println(gap + "|  [5] Retrieve All Inventory                |");
            System.out.println(gap + "|  [6] Update Stock By Product ID            |");
            System.out.println(gap + "|  [7] Back                                  |");
            System.out.println(gap + "==============================================");
            System.out.println("===========================================================================================================================================================");
            int choice = ApplicationUtil.readInt(scanner, ">>>Enter your choice: ");
            System.out.println("===========================================================================================================================================================");
            try {
                switch (choice) {
                    case 1:
                        insertInventory();
                        break;
                    case 2:
                        updateInventory();
                        break;
                    case 3:
                        deleteInventory();
                        break;
                    case 4:
                        retrieveInventory();
                        break;
                    case 5:
                        viewAllInventory();
                        break;
                    case 6:
                        updateStockByProductId();
                        break;
                    case 7:
                        System.out.println(">>>Exit from this block<<<");
                        System.out.println("===========================================================================================================================================================");
                        return;
                    default:
                        System.out.println(">>>Invalid choice<<<");
                }
            } catch (Exception e) {
                System.out.println("Error: " + e.getMessage());
                System.out.println("===========================================================================================================================================================");
            }
        }
    }

 //add inventory
    private static void insertInventory() throws Exception {
        System.out.println(">>>INVENTORY INSERTION\n");

        while (true) {
            try {
                String productId = ApplicationUtil.readString(scanner, ">>>Enter product ID: ");
                Product product = inventoryService.getProductObject(productId, currentAccount);

                String id = inventoryService.generateInventoryId(product.getName());

                int quantity = ApplicationUtil.readInt(scanner, ">>>Enter quantity in stock: ");

                Inventory inventory = new Inventory(
                        id,
                        product,
                        quantity,
                        LocalDateTime.now(),
                        currentAccount
                );

                if (inventoryService.insert(inventory, currentAccount)) {
                    System.out.println("\n>>>INVENTORY INSERTED / UPDATED SUCCESSFULLY<<<");
                    System.out.println("==============================================");
                    System.out.println("     Inventory ID : " + id);
                    System.out.println("     Product      : " + product.getName());
                    System.out.println("     Created By   : " + currentAccount.getUsername());
                    System.out.println("==============================================");
                }

                String again = ApplicationUtil.readString(scanner, "\n>>>Do you want to add one more inventory? (y/n): ");

                if (!again.equalsIgnoreCase("y")) {
                    break;
                }

                System.out.println("===========================================================================================================================================================");

            } catch (Exception e) {
                System.out.println("Error: " + e.getMessage());

                String retry = ApplicationUtil.readString(scanner,
                        "\n>>>Do you want to try again? (y/n): ");
                System.out.println("===========================================================================================================================================================");

                if (!retry.equalsIgnoreCase("y")) {
                    break;
                }
            }
        }
    }
    
//update inv    
    private static void updateInventory() throws Exception {
        System.out.println(">>>INVENTORY UPDATION\n");

        while (true) {
            try {
                String inventoryId = ApplicationUtil.readString(scanner, ">>>Enter inventory ID: ");
                Inventory oldInventory = inventoryService.retrieve(inventoryId, currentAccount);

                int quantity = ApplicationUtil.readInt(scanner, ">>>Enter new quantity in stock: ");

                Inventory inventory = new Inventory(
                        inventoryId,
                        oldInventory.getProduct(),
                        quantity,
                        LocalDateTime.now(),
                        currentAccount
                );

                if (inventoryService.update(inventory, currentAccount)) {
                    System.out.println("\n>>>INVENTORY UPDATED SUCCESSFULLY<<<");
                }

                String again = ApplicationUtil.readString(scanner,
                        "\n>>>Do you want to update one more inventory? (y/n): ");

                if (!again.equalsIgnoreCase("y")) {
                    break;
                }

                System.out.println("===========================================================================================================================================================");

            } catch (Exception e) {
                System.out.println("Error: " + e.getMessage());

                String retry = ApplicationUtil.readString(scanner,
                        "\n>>>Do you want to try again? (y/n): ");
                System.out.println("===========================================================================================================================================================");

                if (!retry.equalsIgnoreCase("y")) {
                    break;
                }
            }
        }
    }
//update stock    
    private static void updateStockByProductId() throws Exception {
        System.out.println(">>>STOCK UPDATION BY PRODUCT ID\n");

        while (true) {
            try {
                String productId = ApplicationUtil.readString(scanner, ">>>Enter product ID: ");

                Product product = inventoryService.getProductObject(productId, currentAccount);

                int quantity = ApplicationUtil.readInt(scanner, ">>>Enter new quantity: ");

                if (inventoryService.updateQuantityByProductId(product.getProductId(), quantity, currentAccount)) {
                    System.out.println("\n>>>STOCK UPDATED SUCCESSFULLY<<<");
                }

                String again = ApplicationUtil.readString(scanner,
                        "\n>>>Do you want to update one more stock? (y/n): ");

                if (!again.equalsIgnoreCase("y")) {
                    break;
                }

                System.out.println("===========================================================================================================================================================");

            } catch (Exception e) {
                System.out.println("Error: " + e.getMessage());

                String retry = ApplicationUtil.readString(scanner,
                        "\n>>>Do you want to try again? (y/n): ");
                System.out.println("===========================================================================================================================================================");

                if (!retry.equalsIgnoreCase("y")) {
                    break;
                }
            }
        }
    }
//delete inventory
    private static void deleteInventory() throws Exception {
        String id = ApplicationUtil.readString(scanner, ">>>Enter inventory ID: ");

        if (inventoryService.delete(id, currentAccount)) {
            System.out.println(">>>INVENTORY DELETED SUCCESSFULLY<<<");
        }
    }
// view one inventory    
    private static void retrieveInventory() throws Exception {
        String id = ApplicationUtil.readString(scanner, ">>>Enter inventory ID: ");

        Inventory inventory = inventoryService.retrieve(id, currentAccount);

        inventory.displayInventoryDetails();
    }
//view all inv
    private static void viewAllInventory() throws Exception {
        List<Inventory> inventoryList = inventoryService.retrieveAll(currentAccount);

        if (inventoryList.isEmpty()) {
            System.out.println(">>>No inventory found for this admin account<<<");
            return;
        }

        int count = 1;

        for (Inventory inventory : inventoryList) {
            System.out.println("\nInventory " + count + ":");
            inventory.displayInventoryDetails();
            count++;
        }
    }
  //xxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxx
  //xxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxx
  // order actions

  private static void orderMenu() throws Exception {
	  
	  String ordertxt = Files.readString(Path.of("assests/ordermanagement.txt"));
      System.out.println(ordertxt);
      while (true) {

          String gap = " ".repeat(50);
          System.out.println(gap + "==============================================");
          System.out.println(gap + "|                 ORDER MENU                 |");
          System.out.println(gap + "==============================================");
          System.out.println(gap + "|  [1] Insert Order                          |");
          System.out.println(gap + "|  [2] Update Order Status                   |");
          System.out.println(gap + "|  [3] Delete Order                          |");
          System.out.println(gap + "|  [4] Retrieve Order                        |");
          System.out.println(gap + "|  [5] Retrieve All Orders                   |");
          System.out.println(gap + "|  [6] Back                                  |");
          System.out.println(gap + "==============================================");

          System.out.println("===========================================================================================================================================================");
          int choice = ApplicationUtil.readInt(scanner, ">>>Enter your choice: ");
          System.out.println("===========================================================================================================================================================");

          try {
              switch (choice) {
                  case 1:
                      insertOrder();
                      break;

                  case 2:
                      updateOrderStatus();
                      break;

                  case 3:
                	  cancelOrder();
                      break;

                  case 4:
                      retrieveOrder();
                      break;

                  case 5:
                      viewAllOrders();
                      break;

                  case 6:
                      System.out.println(">>>Exit from this block<<<");
                      System.out.println("===========================================================================================================================================================");
                      return;

                  default:
                      System.out.println(">>>Invalid choice<<<");
              }
          } catch (Exception e) {
              System.out.println("Error: " + e.getMessage());
              System.out.println("===========================================================================================================================================================");
          }
      }
  }

//add order
  private static void insertOrder() throws Exception {
	    System.out.println(">>>ORDER PLACEMENT\n");

	    while (true) {
	        try {
	            String customerId = ApplicationUtil.readString(scanner, ">>>Enter customer ID: ");
	            String productId = ApplicationUtil.readString(scanner, ">>>Enter product ID: ");
	            int quantity = ApplicationUtil.readInt(scanner, ">>>Enter quantity: ");

	            String newOrderId = orderService.placeOrder(customerId, productId, quantity, currentAccount);

	            if (newOrderId != null) {
	                System.out.println("\n>>>ORDER PLACED SUCCESSFULLY<<<");
	                System.out.println("==============================================");
	                System.out.println("     Order ID    : " + newOrderId);
	                System.out.println("     Customer ID : " + customerId);
	                System.out.println("     Product ID  : " + productId);
	                System.out.println("     Quantity    : " + quantity);
	                System.out.println("==============================================");
	            }

	            String again = ApplicationUtil.readString(scanner,
	                    "\n>>>Do you want to place one more order? (y/n): ");

	            if (!again.equalsIgnoreCase("y")) {
	                break;
	            }

	            System.out.println("===========================================================================================================================================================");

	        } catch (Exception e) {
	            System.out.println("Error: " + e.getMessage());

	            String retry = ApplicationUtil.readString(scanner,
	                    "\n>>>Do you want to try again? (y/n): ");
	            System.out.println("===========================================================================================================================================================");

	            if (!retry.equalsIgnoreCase("y")) {
	                break;
	            }
	        }
	    }
	}

//update order status
private static void updateOrderStatus() throws Exception {
 System.out.println(">>>ORDER STATUS UPDATION\n");

 while (true) {
     try {
         String orderId = ApplicationUtil.readString(scanner, ">>>Enter order ID: ");

         System.out.println("\n>>>Select Order Status:");
         System.out.println("==============================================");
         System.out.println("     [1] New");
         System.out.println("     [2] Processing");
         System.out.println("     [3] Shipped");
         System.out.println("     [4] Delivered");
         System.out.println("     [5] Cancelled");
         System.out.println("==============================================");

         int statusChoice = ApplicationUtil.readInt(scanner, ">>>Enter status choice: ");

         String status;

         switch (statusChoice) {
             case 1:
                 status = "New";
                 break;
             case 2:
                 status = "Processing";
                 break;
             case 3:
                 status = "Shipped";
                 break;
             case 4:
                 status = "Delivered";
                 break;
             case 5:
                 status = "Cancelled";
                 break;
             default:
                 throw new IllegalArgumentException("Invalid order status choice.");
         }

         if (orderService.updateStatus(orderId, status, currentAccount)) {
             System.out.println("\n>>>ORDER STATUS UPDATED SUCCESSFULLY<<<");
         }

         String again = ApplicationUtil.readString(scanner,
                 "\n>>>Do you want to update one more order status? (y/n): ");

         if (!again.equalsIgnoreCase("y")) {
             break;
         }

         System.out.println("===========================================================================================================================================================");

     } catch (Exception e) {
         System.out.println("Error: " + e.getMessage());

         String retry = ApplicationUtil.readString(scanner,
                 "\n>>>Do you want to try again? (y/n): ");
         System.out.println("===========================================================================================================================================================");

         if (!retry.equalsIgnoreCase("y")) {
             break;
         }
     }
 }
}

//delete order
private static void cancelOrder() throws Exception {
    String orderId = ApplicationUtil.readString(scanner, ">>>Enter order ID: ");

    if (orderService.cancel(orderId, currentAccount)) {
        System.out.println(">>>ORDER CANCELLED SUCCESSFULLY<<<");
    }
}

//view one order
private static void retrieveOrder() throws Exception {
    String orderId = ApplicationUtil.readString(scanner, ">>>Enter order ID: ");

    Order order = orderService.retrieve(orderId, currentAccount);

    order.displayOrderDetails();
}

//view all orders
private static void viewAllOrders() throws Exception {
    List<Order> orders = orderService.retrieveAll(currentAccount);

    if (orders.isEmpty()) {
        System.out.println(">>>No orders found for this account<<<");
        return;
    }

    int count = 1;

    for (Order order : orders) {
        System.out.println("\nOrder " + count + ":");
        order.displayOrderDetails();
        count++;
    }
}


//xxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxx
//xxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxx

private static void warehouseMenu() throws Exception {
	
	String producttxt = Files.readString(Path.of("assests/warehousemanagement.txt"));
    System.out.println(producttxt);

    while (true) {

        String gap = " ".repeat(50);
        System.out.println(gap + "==============================================");
        System.out.println(gap + "|              WAREHOUSE MENU                |");
        System.out.println(gap + "==============================================");
        System.out.println(gap + "|  [1] Insert Warehouse                      |");
        System.out.println(gap + "|  [2] Update Warehouse                      |");
        System.out.println(gap + "|  [3] Delete Warehouse                      |");
        System.out.println(gap + "|  [4] Retrieve Warehouse                    |");
        System.out.println(gap + "|  [5] Retrieve All Warehouses               |");
        System.out.println(gap + "|  [6] Back                                  |");
        System.out.println(gap + "==============================================");

        System.out.println("===========================================================================================================================================================");
        int choice = ApplicationUtil.readInt(scanner, ">>>Enter your choice: ");
        System.out.println("===========================================================================================================================================================");

        try {
            switch (choice) {
                case 1:
                    insertWarehouse();
                    break;

                case 2:
                    updateWarehouse();
                    break;

                case 3:
                    deleteWarehouse();
                    break;

                case 4:
                    retrieveWarehouse();
                    break;

                case 5:
                    viewAllWarehouses();
                    break;

                case 6:
                    System.out.println(">>>Exit from this block<<<");
                    System.out.println("===========================================================================================================================================================");
                    return;

                default:
                    System.out.println(">>>Invalid choice<<<");
            }
        } catch (Exception e) {
            System.out.println("Error: " + e.getMessage());
            System.out.println("===========================================================================================================================================================");
        }
    }
}

// insert warehouse
private static void insertWarehouse() throws Exception {
    System.out.println(">>>WAREHOUSE INSERTION\n");

    while (true) {
        try {
            String name = ApplicationUtil.readString(scanner, ">>>Enter warehouse name: ");
            String id = warehouseService.generateWarehouseId(name);

            String location = ApplicationUtil.readString(scanner, ">>>Enter warehouse location: ");
            int capacity = ApplicationUtil.readInt(scanner, ">>>Enter warehouse capacity: ");

            Warehouse warehouse = new Warehouse(
                    id,
                    name,
                    location,
                    capacity,
                    currentAccount
            );

            if (warehouseService.insert(warehouse, currentAccount)) {
                System.out.println("\n>>>WAREHOUSE INSERTED SUCCESSFULLY<<<");
                System.out.println("==============================================");
                System.out.println("     Warehouse ID : " + id);
                System.out.println("     Created By   : " + currentAccount.getUsername());
                System.out.println("==============================================");
            }

            String again = ApplicationUtil.readString(scanner,
                    "\n>>>Do you want to add one more warehouse? (y/n): ");

            if (!again.equalsIgnoreCase("y")) {
                break;
            }

            System.out.println("===========================================================================================================================================================");

        } catch (Exception e) {
            System.out.println("Error: " + e.getMessage());

            String retry = ApplicationUtil.readString(scanner,
                    "\n>>>Do you want to try again? (y/n): ");
            System.out.println("===========================================================================================================================================================");

            if (!retry.equalsIgnoreCase("y")) {
                break;
            }
        }
    }
}
// update warehouse
private static void updateWarehouse() throws Exception {
    System.out.println(">>>WAREHOUSE UPDATION\n");

    while (true) {
        try {
            String id = ApplicationUtil.readString(scanner, ">>>Enter warehouse ID: ");

            Warehouse existing = warehouseService.retrieve(id, currentAccount);

            System.out.println();
            System.out.println(">>>Current Details:");
            System.out.println("    Name     : " + existing.getName());
            System.out.println("    Location : " + existing.getLocation());
            System.out.println("    Capacity : " + existing.getCapacity());

            String name = existing.getName();
            String location = existing.getLocation();
            int capacity = existing.getCapacity();

            System.out.println("\n>>>Which field do you want to update? (name / location / capacity / all): ");
            String field = ApplicationUtil.readString(scanner, ">>>Your choice: ").trim().toLowerCase();

            switch (field) {
                case "name":
                    name = ApplicationUtil.readString(scanner, ">>>Enter new name: ");
                    break;

                case "location":
                    location = ApplicationUtil.readString(scanner, ">>>Enter new location: ");
                    break;

                case "capacity":
                    capacity = parseCapacity(ApplicationUtil.readString(scanner, ">>>Enter new capacity: "));
                    break;

                case "all": {
                    String nameIn = ApplicationUtil.readString(scanner, ">>>Enter new name [" + name + "]: ").trim();
                    String locIn = ApplicationUtil.readString(scanner, ">>>Enter new location [" + location + "]: ").trim();
                    String capIn = ApplicationUtil.readString(scanner, ">>>Enter new capacity [" + capacity + "]: ").trim();

                    if (!nameIn.isEmpty()) name = nameIn;
                    if (!locIn.isEmpty()) location = locIn;
                    if (!capIn.isEmpty()) capacity = parseCapacity(capIn);
                    break;
                }

                default:
                    throw new IllegalArgumentException("Unrecognized field '" + field
                            + "'. Type one of: name, location, capacity, all.");
            }

            Warehouse warehouse = new Warehouse(
                    id,
                    name,
                    location,
                    capacity,
                    currentAccount
            );

            if (warehouseService.update(warehouse, currentAccount)) {
                System.out.println("\n>>>WAREHOUSE UPDATED SUCCESSFULLY<<<");
                System.out.println("    Name     : " + name);
                System.out.println("    Location : " + location);
                System.out.println("    Capacity : " + capacity);
            }

            String again = ApplicationUtil.readString(scanner,
                    "\n>>>Do you want to update one more warehouse? (y/n): ");

            if (!again.equalsIgnoreCase("y")) {
                break;
            }

            System.out.println("===========================================================================================================================================================");

        } catch (Exception e) {
            System.out.println("Error: " + e.getMessage());

            String retry = ApplicationUtil.readString(scanner,
                    "\n>>>Do you want to try again? (y/n): ");
            System.out.println("===========================================================================================================================================================");

            if (!retry.equalsIgnoreCase("y")) {
                break;
            }
        }
    }
}

private static int parseCapacity(String input) {
    try {
        return Integer.parseInt(input.trim());
    } catch (NumberFormatException e) {
        throw new IllegalArgumentException("Invalid capacity entered.");
    }
}

// delete warehouse
private static void deleteWarehouse() throws Exception {
    String id = ApplicationUtil.readString(scanner, ">>>Enter warehouse ID: ");

    if (warehouseService.delete(id, currentAccount)) {
        System.out.println(">>>WAREHOUSE DELETED SUCCESSFULLY<<<");
    }
}
// retrieve one warehouse
private static void retrieveWarehouse() throws Exception {
    String id = ApplicationUtil.readString(scanner, ">>>Enter warehouse ID: ");

    Warehouse warehouse = warehouseService.retrieve(id, currentAccount);

    warehouse.displayWarehouseDetails();
}

// retrieve all warehouses
private static void viewAllWarehouses() throws Exception {
    List<Warehouse> warehouses = warehouseService.retrieveAll(currentAccount);

    if (warehouses.isEmpty()) {
        System.out.println(">>>No warehouses found for this admin account<<<");
        return;
    }

    int count = 1;

    for (Warehouse warehouse : warehouses) {
        System.out.println("\nWarehouse " + count + ":");
        warehouse.displayWarehouseDetails();
        count++;
    }

    System.out.println("===========================================================================================================================================================");
}


//xxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxx
//xxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxx
//transportation actions

private static void transportationMenu() throws Exception {

  while (true) {

      String gap = " ".repeat(50);
      System.out.println(gap + "==============================================");
      System.out.println(gap + "|            TRANSPORTATION MENU             |");
      System.out.println(gap + "==============================================");
      System.out.println(gap + "|  [1] Insert Shipment                       |");
      System.out.println(gap + "|  [2] Update Shipment                       |");
      System.out.println(gap + "|  [3] Delete Shipment                       |");
      System.out.println(gap + "|  [4] Retrieve Shipment                     |");
      System.out.println(gap + "|  [5] Retrieve Shipment By Order ID         |");
      System.out.println(gap + "|  [6] Retrieve All Shipments                |");
      System.out.println(gap + "|  [7] Back                                  |");
      System.out.println(gap + "==============================================");

      System.out.println("===========================================================================================================================================================");
      int choice = ApplicationUtil.readInt(scanner, ">>>Enter your choice: ");
      System.out.println("===========================================================================================================================================================");

      try {
          switch (choice) {
              case 1:
                  insertTransportation();
                  break;

              case 2:
            	  updateTransportationStatus();
                  break;

              case 3:
                  deleteTransportation();
                  break;

              case 4:
                  retrieveTransportation();
                  break;

              case 5:
                  retrieveTransportationByOrderId();
                  break;

              case 6:
                  viewAllTransportation();
                  break;

              case 7:
                  System.out.println(">>>Exit from this block<<<");
                  System.out.println("===========================================================================================================================================================");
                  return;

              default:
                  System.out.println(">>>Invalid choice<<<");
          }
      } catch (Exception e) {
          System.out.println("Error: " + e.getMessage());
          System.out.println("===========================================================================================================================================================");
      }
  }
}
//add shipment
private static void insertTransportation() throws Exception {
    System.out.println(">>>TRANSPORTATION INSERTION\n");

    while (true) {
        try {
            String orderId = ApplicationUtil.readString(scanner, ">>>Enter order ID: ");
            String carrierId = ApplicationUtil.readString(scanner, ">>>Enter carrier ID: ");

            System.out.println(">>>Choose Shipment Status:");
            System.out.println("[1] Pending");
            System.out.println("[2] In Transit");
            System.out.println("[3] Shipped");
            System.out.println("[4] Delivered");
            System.out.println("[5] Cancelled");

            int statusChoice = ApplicationUtil.readInt(scanner, ">>>Enter status choice: ");
            String status = getShipmentStatus(statusChoice);

            String newShipmentId = transportationService.placeShipment(orderId, carrierId, status, currentAccount);

            if (newShipmentId != null) {
                System.out.println("\n>>>SHIPMENT INSERTED SUCCESSFULLY<<<");
                System.out.println("==============================================");
                System.out.println("     Shipment ID : " + newShipmentId);
                System.out.println("     Order ID    : " + orderId);
                System.out.println("     Status      : " + status);
                System.out.println("==============================================");
            }

            String again = ApplicationUtil.readString(scanner,
                    "\n>>>Do you want to add one more shipment? (y/n): ");

            if (!again.equalsIgnoreCase("y")) {
                break;
            }

            System.out.println("===========================================================================================================================================================");

        } catch (Exception e) {
            System.out.println("Error: " + e.getMessage());

            String retry = ApplicationUtil.readString(scanner,
                    "\n>>>Do you want to try again? (y/n): ");
            System.out.println("===========================================================================================================================================================");

            if (!retry.equalsIgnoreCase("y")) {
                break;
            }
        }
    }
}
//update shipment
private static void updateTransportationStatus() throws Exception {
    System.out.println(">>>TRANSPORTATION STATUS UPDATION\n");

    while (true) {
        try {
            String shipmentId = ApplicationUtil.readString(scanner, ">>>Enter shipment ID: ");

            System.out.println(">>>Choose New Shipment Status:");
            System.out.println("[1] Pending");
            System.out.println("[2] In Transit");
            System.out.println("[3] Shipped");
            System.out.println("[4] Delivered");
            System.out.println("[5] Cancelled");

            int statusChoice = ApplicationUtil.readInt(scanner, ">>>Enter status choice: ");
            String status = getShipmentStatus(statusChoice);

            if (transportationService.updateStatus(shipmentId, status, currentAccount)) {
                System.out.println("\n>>>SHIPMENT STATUS UPDATED SUCCESSFULLY<<<");
            }

            String again = ApplicationUtil.readString(scanner,
                    "\n>>>Do you want to update one more shipment status? (y/n): ");

            if (!again.equalsIgnoreCase("y")) {
                break;
            }

            System.out.println("===========================================================================================================================================================");

        } catch (Exception e) {
            System.out.println("Error: " + e.getMessage());

            String retry = ApplicationUtil.readString(scanner,
                    "\n>>>Do you want to try again? (y/n): ");
            System.out.println("===========================================================================================================================================================");

            if (!retry.equalsIgnoreCase("y")) {
                break;
            }
        }
    }
}

//delete shipment
private static void deleteTransportation() throws Exception {
 System.out.println(">>>SHIPMENT DELETION\n");

 while (true) {
     try {
         String id = ApplicationUtil.readString(scanner, ">>>Enter shipment ID: ");

         if (transportationService.delete(id,currentAccount)) {
             System.out.println("\n>>>SHIPMENT DELETED SUCCESSFULLY<<<");
         }

         String again = ApplicationUtil.readString(scanner,
                 "\n>>>Do you want to delete one more shipment? (y/n): ");

         if (!again.equalsIgnoreCase("y")) {
             break;
         }

         System.out.println("===========================================================================================================================================================");

     } catch (Exception e) {
         System.out.println("Error: " + e.getMessage());

         String retry = ApplicationUtil.readString(scanner,
                 "\n>>>Do you want to try again? (y/n): ");
         System.out.println("===========================================================================================================================================================");

         if (!retry.equalsIgnoreCase("y")) {
             break;
         }
     }
 }
}

//view one shipment

//view shipment by order id
private static void retrieveTransportation() throws Exception {
    System.out.println(">>>SHIPMENT RETRIEVAL\n");

    while (true) {
        try {
            String id = ApplicationUtil.readString(scanner, ">>>Enter shipment ID: ");

            Transportation transportation = transportationService.retrieve(id, currentAccount);
            transportation.displayTransportationDetails();

            System.out.println("===========================================================================================================================================================");

            String again = ApplicationUtil.readString(scanner,
                    "\n>>>Do you want to retrieve one more shipment? (y/n): ");

            if (!again.equalsIgnoreCase("y")) {
                break;
            }

            System.out.println("===========================================================================================================================================================");

        } catch (Exception e) {
            System.out.println("Error: " + e.getMessage());

            String retry = ApplicationUtil.readString(scanner,
                    "\n>>>Do you want to try again? (y/n): ");
            System.out.println("===========================================================================================================================================================");

            if (!retry.equalsIgnoreCase("y")) {
                break;
            }
        }
    }
}
//view all shipments
private static void viewAllTransportation() throws Exception {
    List<Transportation> transportationList = transportationService.retrieveAll(currentAccount);

    if (transportationList.isEmpty()) {
        System.out.println(">>>No shipments found for this account<<<");
        return;
    }

    int count = 1;

    for (Transportation transportation : transportationList) {
        System.out.println("\nShipment " + count + ":");
        transportation.displayTransportationDetails();
        count++;
    }

    System.out.println("===========================================================================================================================================================");
}

private static void retrieveTransportationByOrderId() throws Exception {
    System.out.println(">>>SHIPMENT RETRIEVAL BY ORDER ID\n");

    while (true) {
        try {
            String orderId = ApplicationUtil.readString(scanner, ">>>Enter order ID: ");

            Transportation transportation = transportationService.retrieveByOrderId(orderId, currentAccount);
            transportation.displayTransportationDetails();

            System.out.println("===========================================================================================================================================================");

            String again = ApplicationUtil.readString(scanner,
                    "\n>>>Do you want to retrieve one more shipment by order ID? (y/n): ");

            if (!again.equalsIgnoreCase("y")) {
                break;
            }

            System.out.println("===========================================================================================================================================================");

        } catch (Exception e) {
            System.out.println("Error: " + e.getMessage());

            String retry = ApplicationUtil.readString(scanner,
                    "\n>>>Do you want to try again? (y/n): ");
            System.out.println("===========================================================================================================================================================");

            if (!retry.equalsIgnoreCase("y")) {
                break;
            }
        }
    }
}

//shipment status helper
private static String getShipmentStatus(int statusChoice) {
 switch (statusChoice) {
     case 1:
         return "Pending";
     case 2:
         return "In Transit";
     case 3:
         return "Shipped";
     case 4:
         return "Delivered";
     case 5:
         return "Cancelled";
     default:
         throw new IllegalArgumentException("Invalid shipment status choice.");
 }
}
}


