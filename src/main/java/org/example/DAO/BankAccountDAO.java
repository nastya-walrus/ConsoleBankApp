package org.example.DAO;

import org.example.entity.BankAccount;
import org.example.enums.BankAccountType;
import org.example.enums.Currency;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;

public class BankAccountDAO {

    private final Map<Integer, BankAccount> bankAccounts = new ConcurrentHashMap<>();
    private final AtomicInteger idCounter = new AtomicInteger();


    public BankAccount createDebitBankAccount(String username, BigDecimal balance, Currency currency) {

        BigDecimal limit = BigDecimal.ZERO;
        int id = idCounter.addAndGet(1);

        BankAccount bankAccount = new BankAccount(
                id,
                BankAccountType.DEBIT,
                username,
                balance,
                currency,
                limit);
        bankAccounts.put(id, bankAccount);
        return bankAccount;
    }

    public BankAccount createCreditBankAccount(String username, BigDecimal balance, Currency currency) {

        BigDecimal limit;
        switch (currency) {
            case RUB -> limit = BigDecimal.valueOf(10000);
            case USD, EUR -> limit = BigDecimal.valueOf(100);
            default -> throw new IllegalArgumentException("Неизвестная валюта");
        }

        int id = idCounter.addAndGet(1);
        BankAccount account = new BankAccount(
                id,
                BankAccountType.CREDIT,
                username,
                balance,
                currency,
                limit);
        bankAccounts.put(id, account);
        return account;
    }


    public BankAccount getBankAccountById(int id) {
        return bankAccounts.get(id);
    }


    public BankAccount depositBankAccount(int accountId, BigDecimal  amountAdded) {
        BankAccount bankAccount = bankAccounts.get(accountId);
        if (bankAccount != null) {
            //TODO: Not tread safe!!!!! Only for console!!!
            bankAccount.setBalance(
                    bankAccount.getBalance().add(amountAdded.setScale(2, RoundingMode.HALF_UP)));
        }
        return bankAccount;
    }

    public BankAccount withdrawBankAccount(int accountId, BigDecimal amountSubtracted) {
        BankAccount bankAccount = bankAccounts.get(accountId);
        if (bankAccount != null) {
            //TODO: Not tread safe!!!!! Only for console!!!
            bankAccount.setBalance(
                    bankAccount.getBalance().subtract(amountSubtracted.setScale(2, RoundingMode.HALF_UP)));
        }
        return bankAccount;
    }

    public void transferBankAccount(int fromId, int toId, BigDecimal amount) {
        BankAccount from = bankAccounts.get(fromId);
        BankAccount to = bankAccounts.get(toId);

        if (from != null && to != null) {
            //TODO: Not tread safe!!!!! Only for console!!!
            from.setBalance(
                    from.getBalance().subtract(amount).setScale(2, RoundingMode.HALF_UP));
            to.setBalance(
                    to.getBalance().add(amount.setScale(2, RoundingMode.HALF_UP)));
        }
    }

    public void deleteBankAccount(int id) {
        bankAccounts.remove(id);
    }
}
