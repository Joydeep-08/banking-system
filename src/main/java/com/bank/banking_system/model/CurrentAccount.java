package com.bank.banking_system.model;

import com.bank.banking_system.exception.InsufficientFundsException;

// ── SUBCLASS 2: Current Account (overdraft) ───────
public class CurrentAccount extends BankAccount {
    private final double overdraftLimit;

    public CurrentAccount(String accountId, String ownerName, double initialBalance, double overdraftLimit) {
        super(accountId, ownerName, initialBalance);
        this.overdraftLimit = overdraftLimit;
    }

    @Override
    public String getAccountType() { return "Current"; }

    @Override
    public void withdraw(double amount) {
        if (balance + overdraftLimit < amount)
            throw new InsufficientFundsException(amount);
        balance -= amount;
        transactionHistory.add("Withdrew: ₹" + amount + " | Balance: ₹" + balance
                + (balance < 0 ? " [OVERDRAFT]" : ""));
    }

    public double getOverdraftLimit() { return overdraftLimit; }
}
