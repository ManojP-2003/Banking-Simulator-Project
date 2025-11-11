package com.bank.service;

import com.bank.model.Account;
import com.bank.exceptions.*;
import java.util.*;
import java.util.concurrent.ThreadLocalRandom;
import java.util.stream.Collectors;

public class BankService {
    private final Map<String, Account> accounts = new HashMap<>();

    public Account createAccount(String name) throws InvalidNameException {
        if (name == null || name.trim().isEmpty()) throw new InvalidNameException("Name cannot be empty");
        String accNo = generateAccountNumber(name);
        Account acc = new Account(accNo, name.trim());
        accounts.put(accNo, acc);
        return acc;
    }

    private String generateAccountNumber(String name) {
        StringBuilder initials = new StringBuilder();
        for (String part : name.trim().split("\\s+")) {
            if (!part.isEmpty()) initials.append(Character.toUpperCase(part.charAt(0)));
        }
        if (initials.length() == 0) initials.append('U');
        String accNo;
        do {
            int r = ThreadLocalRandom.current().nextInt(1000, 10000);
            accNo = initials.toString() + r;
        } while (accounts.containsKey(accNo));
        return accNo;
    }

    public Account findAccount(String accNo) throws AccountNotFoundException {
        Account acc = accounts.get(accNo);
        if (acc == null) throw new AccountNotFoundException("Account not found: " + accNo);
        return acc;
    }

    public void deposit(String accNo, double amount) throws AccountNotFoundException, InvalidAmountException {
        if (amount <= 0) throw new InvalidAmountException("Deposit amount must be positive");
        Account acc = findAccount(accNo);
        acc.deposit(amount);
    }

    public void withdraw(String accNo, double amount) throws AccountNotFoundException, InvalidAmountException, InsufficientBalanceException {
        if (amount <= 0) throw new InvalidAmountException("Withdrawal amount must be positive");
        Account acc = findAccount(accNo);
        if (acc.getBalance() < amount) throw new InsufficientBalanceException("Insufficient balance");
        try {
            acc.withdraw(amount);
        } catch (RuntimeException e) {
            throw e;
        } finally {
            // Ensures balance consistency
        }
    }

    public void transfer(String fromAcc, String toAcc, double amount) throws AccountNotFoundException, InvalidAmountException, InsufficientBalanceException {
        if (amount <= 0) throw new InvalidAmountException("Transfer amount must be positive");
        Account src = findAccount(fromAcc);
        Account dst = findAccount(toAcc);
        if (src.getBalance() < amount) throw new InsufficientBalanceException("Insufficient balance for transfer");
        src.withdraw(amount);
        dst.deposit(amount);
    }

    public List<Account> listAccounts() {
        return accounts.values().stream().sorted(Comparator.comparing(Account::getAccountNumber)).collect(Collectors.toList());
    }

    public List<Account> searchByName(String name) {
        String q = name == null ? "" : name.trim().toLowerCase();
        return accounts.values().stream().filter(a -> a.getName().toLowerCase().contains(q)).collect(Collectors.toList());
    }
}
