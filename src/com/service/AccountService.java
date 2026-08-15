package com.service;

import java.util.List;

import com.exception.SupplyChainException;
import com.management.AccountManagement;
import com.model.Account;
import com.util.ApplicationUtil;

public class AccountService {

    private AccountManagement accountManagement = new AccountManagement();

    public String generateAccountId(String username, String role) {
        return ApplicationUtil.generateUniqueId(role, username);
    }

    public boolean createAccount(Account account) throws Exception {

        if (account.getUsername() == null || account.getUsername().trim().isEmpty()) {
            throw new SupplyChainException("Username cannot be empty.");
        }

        if (account.getPassword() == null || account.getPassword().trim().isEmpty()) {
            throw new SupplyChainException("Password cannot be empty.");
        }

        if (accountManagement.isUsernameExists(account.getUsername())) {
            throw new SupplyChainException("Username already exists. Try another username.");
        }

        if (!account.getRole().equalsIgnoreCase("ADMIN")
                && !account.getRole().equalsIgnoreCase("USER")) {
            throw new SupplyChainException("Role must be ADMIN or USER.");
        }

        return accountManagement.insertAccount(account);
    }

    public Account login(String username, String password, String role) throws Exception {
        Account account = accountManagement.login(username, password, role);

        if (account == null) {
            throw new SupplyChainException("Invalid username or password.");
        }

        return account;
    }

    public List<Account> retrieveAdmins() throws Exception {
        return accountManagement.retrieveAccountsByRole("ADMIN");
    }

    public List<Account> retrieveUsers() throws Exception {
        return accountManagement.retrieveAccountsByRole("USER");
    }
}