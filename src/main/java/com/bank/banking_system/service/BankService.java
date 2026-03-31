package com.bank.banking_system.service;

import com.bank.banking_system.exception.InsufficientFundsException;
import com.bank.banking_system.model.*;
import org.springframework.stereotype.Service;

import java.io.FileWriter;
import java.io.IOException;
import java.util.*;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

@Service
public class BankService {

    private final Map<String, BankAccount> accounts = new HashMap<>();

    // ── Thread-safe CREATE ───────────────────────────
    public synchronized BankAccount createAccount(String accountId, String ownerName,
                                                   double initialBalance, String type,
                                                   double overdraftLimit) {
        if (accounts.containsKey(accountId))
            throw new RuntimeException("Account ID already exists: " + accountId);

        BankAccount account = type.equalsIgnoreCase("Current")
                ? new CurrentAccount(accountId, ownerName, initialBalance, overdraftLimit)
                : new SavingsAccount(accountId, ownerName, initialBalance);

        accounts.put(accountId, account);
        logToFile("CREATED  | " + accountId + " | " + ownerName + " | " + account.getAccountType()
                + " | ₹" + initialBalance);
        return account;
    }

    // ── Thread-safe DEPOSIT ──────────────────────────
    public synchronized void deposit(String accountId, double amount) {
        if (amount <= 0) throw new IllegalArgumentException("Amount must be greater than zero");
        BankAccount account = getAccount(accountId);
        account.deposit(amount);
        logToFile("DEPOSIT  | " + accountId + " | ₹" + amount + " | Balance: ₹" + account.getBalance());
    }

    // ── Thread-safe WITHDRAW ─────────────────────────
    public synchronized void withdraw(String accountId, double amount) {
        if (amount <= 0) throw new IllegalArgumentException("Amount must be greater than zero");
        BankAccount account = getAccount(accountId);
        if (account instanceof SavingsAccount && account.getBalance() < amount)
            throw new InsufficientFundsException(amount);
        account.withdraw(amount);
        logToFile("WITHDRAW | " + accountId + " | ₹" + amount + " | Balance: ₹" + account.getBalance());
    }

    // ── APPLY INTEREST ───────────────────────────────
    public synchronized String applyInterest(String accountId) {
        BankAccount account = getAccount(accountId);
        if (account instanceof SavingsAccount sa) {
            sa.applyInterest();
            logToFile("INTEREST | " + accountId + " | Balance: ₹" + sa.getBalance());
            return "Interest applied! New balance: ₹" + sa.getBalance();
        }
        throw new RuntimeException("Interest only applies to Savings accounts");
    }

    // ── MULTI-THREAD SIMULATION ──────────────────────
    public String runThreadDemo(String accountId) {
        StringBuilder log = new StringBuilder();
        log.append("Simulating 5 concurrent users on ").append(accountId).append("...\n");

        ExecutorService executor = Executors.newFixedThreadPool(5);
        List<String> results = Collections.synchronizedList(new ArrayList<>());

        String[][] tasks = {
            {"User-Alice",   "deposit",  "1000"},
            {"User-Bob",     "withdraw", "500"},
            {"User-Charlie", "deposit",  "2000"},
            {"User-Dave",    "withdraw", "300"},
            {"User-Eve",     "deposit",  "750"},
        };

        for (String[] task : tasks) {
            executor.submit(() -> {
                try {
                    if (task[1].equals("deposit"))  deposit(accountId, Double.parseDouble(task[2]));
                    else                             withdraw(accountId, Double.parseDouble(task[2]));
                    results.add("✅ [" + task[0] + "] " + task[1] + " ₹" + task[2] + " → SUCCESS");
                } catch (Exception e) {
                    results.add("❌ [" + task[0] + "] " + task[1] + " ₹" + task[2] + " → FAILED: " + e.getMessage());
                }
            });
        }

        executor.shutdown();
        try { executor.awaitTermination(5, TimeUnit.SECONDS); }
        catch (InterruptedException e) { Thread.currentThread().interrupt(); }

        results.forEach(r -> log.append(r).append("\n"));
        log.append("Final Balance: ₹").append(getAccount(accountId).getBalance());
        return log.toString();
    }

    public BankAccount getAccount(String accountId) {
        BankAccount account = accounts.get(accountId);
        if (account == null) throw new RuntimeException("Account not found: " + accountId);
        return account;
    }

    public Collection<BankAccount> getAllAccounts() { return accounts.values(); }

    public List<String> getHistory(String accountId) {
        return getAccount(accountId).getTransactionHistory();
    }

    private void logToFile(String message) {
        try (FileWriter fw = new FileWriter("transactions.log", true)) {
            fw.write(new Date() + " | " + message + "\n");
        } catch (IOException e) {
            System.out.println("Logging failed: " + e.getMessage());
        }
    }
}
