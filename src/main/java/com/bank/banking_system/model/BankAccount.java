package com.bank.banking_system.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

// ── BASE CLASS (Inheritance) ──────────────────────
public abstract class BankAccount {
    protected final String accountId;
    protected final String ownerName;
    protected double balance;
    protected final List<String> transactionHistory = new ArrayList<>();

    public BankAccount(String accountId, String ownerName, double initialBalance) {
        this.accountId = accountId;
        this.ownerName = ownerName;
        this.balance   = initialBalance;
        transactionHistory.add("Account created with balance: ₹" + initialBalance);
    }

    public abstract String getAccountType();

    public void deposit(double amount) {
        balance += amount;
        transactionHistory.add("Deposited: ₹" + amount + " | Balance: ₹" + balance);
    }

    public void withdraw(double amount) {
        balance -= amount;
        transactionHistory.add("Withdrew: ₹" + amount + " | Balance: ₹" + balance);
    }

    public String getAccountId()                { return accountId; }
    public String getOwnerName()                { return ownerName; }
    public double getBalance()                  { return balance; }
    public List<String> getTransactionHistory() { return Collections.unmodifiableList(transactionHistory); }
}
