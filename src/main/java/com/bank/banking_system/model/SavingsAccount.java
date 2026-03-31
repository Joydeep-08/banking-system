package com.bank.banking_system.model;

// ── SUBCLASS 1: Savings Account ───────────────────
public class SavingsAccount extends BankAccount {
    private static final double INTEREST_RATE = 0.04;

    public SavingsAccount(String accountId, String ownerName, double initialBalance) {
        super(accountId, ownerName, initialBalance);
    }

    @Override
    public String getAccountType() { return "Savings"; }

    public void applyInterest() {
        double interest = balance * INTEREST_RATE;
        balance += interest;
        transactionHistory.add("Interest Applied: ₹" + String.format("%.2f", interest)
                + " | Balance: ₹" + balance);
    }

    public double getInterestRate() { return INTEREST_RATE; }
}
