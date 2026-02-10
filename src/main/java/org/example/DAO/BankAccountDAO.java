package org.example.DAO;

import org.example.entity.BankAccount;

import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.atomic.AtomicInteger;

public class BankAccountDAO {

    private final Map<Integer, BankAccount> bankAccounts = new HashMap<>();
    private final AtomicInteger idCounter = new AtomicInteger();


    public void createBankAccount(BankAccount bankAccount) {

        int id = idCounter.addAndGet(1);
        bankAccount.setId(id);
        bankAccounts.put(id, bankAccount);
    }

    public BankAccount infoBankAccount(int id) {
        return bankAccounts.get(id);
    }


    public BankAccount depositBankAccount(int accountId, double amountAdded) {
        BankAccount bankAccount = bankAccounts.get(accountId);
        if (bankAccount != null) {
            //TODO: Not tread safe!!!!! Only for console!!!
            bankAccount.setCurrantBalance(
                    bankAccount.getCurrantBalance() + amountAdded);
        }
        return bankAccount;
    }

    public BankAccount withdrawBankAccount(int accountId, double amountAdded) {
        BankAccount bankAccount = bankAccounts.get(accountId);
        if (bankAccount != null) {
            //TODO: Not tread safe!!!!! Only for console!!!
            bankAccount.setCurrantBalance(
                    bankAccount.getCurrantBalance() - amountAdded);
        }
        return bankAccount;
    }

    public void transferBankAccount(int fromId, int toId, double amount) {
        BankAccount from = bankAccounts.get(fromId);
        BankAccount to = bankAccounts.get(toId);

        if (from != null && to != null) {
            //TODO: Not tread safe!!!!! Only for console!!!
            from.setCurrantBalance(
                    from.getCurrantBalance() - amount);
            to.setCurrantBalance(
                    to.getCurrantBalance() + amount);
        }
    }

    public void deleteBankAccount(int id) {
        bankAccounts.remove(id);
    }
}
