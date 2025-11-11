package com.bank.service;

import com.bank.exceptions.*;

public class TransactionThread extends Thread {
    private final BankService bank;
    private final String accNo;
    private final double amount;
    private final boolean isDeposit;

    public TransactionThread(BankService bank, String accNo, double amount, boolean isDeposit) {
        this.bank = bank;
        this.accNo = accNo;
        this.amount = amount;
        this.isDeposit = isDeposit;
    }

    public void run() {
        for (int i = 0; i < 5; i++) { // run 5 times automatically
            try {
                if (isDeposit) bank.deposit(accNo, amount);
                else bank.withdraw(accNo, amount);
                Thread.sleep(10);
            } catch (AccountNotFoundException | InvalidAmountException | InsufficientBalanceException e) {
                System.out.println("Transaction error: " + e.getMessage());
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }
    }
}
