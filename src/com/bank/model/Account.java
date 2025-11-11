package com.bank.model;

// Represents a bank account with synchronized operations
public class Account {
    private final String accountNumber;
    private final String name;
    private double balance;

    public Account(String accountNumber, String name) {
        this.accountNumber = accountNumber;
        this.name = name;
        this.balance = 0.0;
    }

    public String getAccountNumber() { return accountNumber; }
    public String getName() { return name; }

    // synchronized methods ensure thread safety during concurrent access
    public synchronized double getBalance() { return balance; }

    public synchronized void deposit(double amount) {
        if (amount <= 0) throw new IllegalArgumentException("Deposit amount must be positive");
        balance += amount;
    }

    public synchronized void withdraw(double amount) {
        if (amount <= 0) throw new IllegalArgumentException("Withdrawal amount must be positive");
        if (amount > balance) throw new IllegalStateException("Insufficient balance");
        balance -= amount;
    }

    @Override
    public String toString() {
        return accountNumber + " | " + name + " | Balance: " + String.format("%.2f", balance);
    }
}
