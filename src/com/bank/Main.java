package com.bank;

import com.bank.service.*;
import com.bank.model.Account;
import com.bank.exceptions.*;
import java.util.*;

public class Main {
    private static final Scanner scanner = new Scanner(System.in);
    private static final BankService bank = new BankService();

    public static void main(String[] args) {
        while (true) {
            System.out.println("\nMain Menu:");
            System.out.println("1. Create an account");
            System.out.println("2. Perform account operations");
            System.out.println("3. Multithreading demo");
            System.out.println("4. Exit");
            System.out.print("Enter choice: ");
            try {
                int choice = scanner.nextInt();
                scanner.nextLine();
                switch (choice) {
                    case 1 -> createAccount();
                    case 2 -> accountOperations();
                    case 3 -> multithreadingDemo();
                    case 4 -> { System.out.println("Thank you!"); return; }
                    default -> System.out.println("Invalid choice.");
                }
            } catch (InputMismatchException e) {
                System.out.println("Please enter a valid number.");
                scanner.nextLine();
            }
        }
    }

    private static void createAccount() {
        System.out.print("Enter account holder name: ");
        String name = scanner.nextLine();
        try {
            Account acc = bank.createAccount(name);
            System.out.println("Account created successfully. Account number: " + acc.getAccountNumber());
        } catch (InvalidNameException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    private static void accountOperations() {
        System.out.print("Enter account number (or type 'list'/'search'): ");
        String input = scanner.nextLine().trim();
        try {
            if (input.equalsIgnoreCase("list")) {
                List<Account> all = bank.listAccounts();
                if (all.isEmpty()) System.out.println("No accounts available.");
                else all.forEach(System.out::println);
                return;
            } else if (input.equalsIgnoreCase("search")) {
                System.out.print("Enter name to search: ");
                String query = scanner.nextLine();
                List<Account> results = bank.searchByName(query);
                if (results.isEmpty()) System.out.println("No matching accounts.");
                else results.forEach(System.out::println);
                return;
            }

            bank.findAccount(input);

            while (true) {
                System.out.println("\nAccount Menu:");
                System.out.println("1. Deposit");
                System.out.println("2. Withdraw");
                System.out.println("3. Transfer");
                System.out.println("4. Show balance");
                System.out.println("5. Return to main menu");
                System.out.print("Enter choice: ");
                try {
                    int ch = scanner.nextInt();
                    scanner.nextLine();
                    switch (ch) {
                        case 1 -> deposit(input);
                        case 2 -> withdraw(input);
                        case 3 -> transfer(input);
                        case 4 -> showBalance(input);
                        case 5 -> { return; }
                        default -> System.out.println("Invalid choice.");
                    }
                } catch (InputMismatchException e) {
                    System.out.println("Please enter a valid number.");
                    scanner.nextLine();
                }
            }
        } catch (AccountNotFoundException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    private static void deposit(String accNo) {
        System.out.print("Enter amount to deposit: ");
        try {
            double amount = Double.parseDouble(scanner.nextLine().trim());
            bank.deposit(accNo, amount);
            System.out.println("Deposited successfully. Current balance: " + bank.findAccount(accNo).getBalance());
        } catch (Exception e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    private static void withdraw(String accNo) {
        System.out.print("Enter amount to withdraw: ");
        try {
            double amount = Double.parseDouble(scanner.nextLine().trim());
            bank.withdraw(accNo, amount);
            System.out.println("Withdrawal successful. Current balance: " + bank.findAccount(accNo).getBalance());
        } catch (Exception e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    private static void transfer(String fromAcc) {
        System.out.print("Enter destination account number: ");
        String toAcc = scanner.nextLine().trim();
        System.out.print("Enter amount to transfer: ");
        try {
            double amt = Double.parseDouble(scanner.nextLine().trim());
            bank.transfer(fromAcc, toAcc, amt);
            System.out.println("Transfer completed successfully.");
        } catch (Exception e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    private static void showBalance(String accNo) {
        try {
            Account acc = bank.findAccount(accNo);
            System.out.println(acc.toString());
        } catch (AccountNotFoundException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    // Multithreading demo: automatically starts 2 threads (deposit + withdraw) on the same account
    private static void multithreadingDemo() {
        System.out.println("\nStarting Multithreading Demo...");
        try {
            Account demo = bank.createAccount("Demo User");
            String accNo = demo.getAccountNumber();
            bank.deposit(accNo, 1000); // initial balance
            System.out.println("Demo account created: " + accNo + " with balance 1000");

            Thread t1 = new TransactionThread(bank, accNo, 100, true);  // deposit thread
            Thread t2 = new TransactionThread(bank, accNo, 50, false);  // withdraw thread

            t1.start();
            t2.start();

            t1.join();
            t2.join();

            System.out.println("Demo finished. Final balance: " + bank.findAccount(accNo).getBalance());
        } catch (Exception e) {
            System.out.println("Error in demo: " + e.getMessage());
        }
    }
}
