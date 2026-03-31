package com.bank.banking_system.controller;

import com.bank.banking_system.exception.InsufficientFundsException;
import com.bank.banking_system.model.BankAccount;
import com.bank.banking_system.service.BankService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.*;

@RestController
@RequestMapping("/api/bank")
@CrossOrigin(origins = "*")
public class BankController {

    @Autowired
    private BankService bankService;

    @PostMapping("/create")
    public ResponseEntity<?> createAccount(@RequestBody Map<String, Object> body) {
        try {
            String accountId     = (String) body.get("accountId");
            String ownerName     = (String) body.get("ownerName");
            double initialBalance = Double.parseDouble(body.get("initialBalance").toString());
            String type          = body.getOrDefault("type", "Savings").toString();
            double overdraft     = body.containsKey("overdraftLimit")
                    ? Double.parseDouble(body.get("overdraftLimit").toString()) : 0;
            BankAccount account  = bankService.createAccount(accountId, ownerName, initialBalance, type, overdraft);
            return ResponseEntity.ok(accountToMap(account));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @GetMapping("/accounts")
    public ResponseEntity<List<Map<String, Object>>> getAllAccounts() {
        List<Map<String, Object>> list = new ArrayList<>();
        bankService.getAllAccounts().forEach(a -> list.add(accountToMap(a)));
        return ResponseEntity.ok(list);
    }

    @GetMapping("/{accountId}")
    public ResponseEntity<?> getAccount(@PathVariable String accountId) {
        try {
            return ResponseEntity.ok(accountToMap(bankService.getAccount(accountId)));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @PostMapping("/{accountId}/deposit")
    public ResponseEntity<?> deposit(@PathVariable String accountId, @RequestBody Map<String, Object> body) {
        try {
            double amount = Double.parseDouble(body.get("amount").toString());
            bankService.deposit(accountId, amount);
            return ResponseEntity.ok(Map.of(
                "message", "Deposit successful",
                "newBalance", bankService.getAccount(accountId).getBalance()
            ));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @PostMapping("/{accountId}/withdraw")
    public ResponseEntity<?> withdraw(@PathVariable String accountId, @RequestBody Map<String, Object> body) {
        try {
            double amount = Double.parseDouble(body.get("amount").toString());
            bankService.withdraw(accountId, amount);
            return ResponseEntity.ok(Map.of(
                "message", "Withdrawal successful",
                "newBalance", bankService.getAccount(accountId).getBalance()
            ));
        } catch (InsufficientFundsException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @PostMapping("/{accountId}/interest")
    public ResponseEntity<?> applyInterest(@PathVariable String accountId) {
        try {
            String result = bankService.applyInterest(accountId);
            return ResponseEntity.ok(Map.of("message", result));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @GetMapping("/{accountId}/history")
    public ResponseEntity<?> getHistory(@PathVariable String accountId) {
        try {
            return ResponseEntity.ok(bankService.getHistory(accountId));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @PostMapping("/{accountId}/thread-demo")
    public ResponseEntity<?> threadDemo(@PathVariable String accountId) {
        try {
            String result = bankService.runThreadDemo(accountId);
            return ResponseEntity.ok(Map.of("result", result));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    // Helper: convert BankAccount to Map for JSON response
    private Map<String, Object> accountToMap(BankAccount acc) {
        Map<String, Object> map = new LinkedHashMap<>();
        map.put("accountId",   acc.getAccountId());
        map.put("ownerName",   acc.getOwnerName());
        map.put("balance",     acc.getBalance());
        map.put("accountType", acc.getAccountType());
        return map;
    }
}
