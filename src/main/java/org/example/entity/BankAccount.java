package org.example.entity;

import org.example.enums.BankAccountType;
import org.example.enums.Currency;

import java.math.BigDecimal;
import java.util.Objects;
import java.util.StringJoiner;

public class BankAccount {

    private int id;
    private BankAccountType type;
    private String username;
    private BigDecimal balance;
    private Currency currency;
    private BigDecimal limit;

    public BankAccount() {
    }

    public BankAccount(
            int id,
            BankAccountType type,
            String username,
            BigDecimal balance,
            Currency currency,
            BigDecimal limit) {

        if (type == null) {
            throw new IllegalArgumentException(
                    "Тип счёта не может быть null"
            );
        }

        if (type == BankAccountType.DEBIT &&
                balance.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException(
                    "Дебетовый счёт не может иметь отрицательный баланс"
            );
        }

        if (username == null || username.isBlank()) {
            throw new IllegalArgumentException(
                    "Имя владельца не может быть пустым"
            );
        }

        if (currency == null) {
            throw new IllegalArgumentException(
                    "Валюта не может быть null"
            );
        }

        this.id = id;
        this.type = type;
        this.username = username;
        this.balance = balance;
        this.currency = currency;
        this.limit = limit;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public BankAccountType getType() {
        return type;
    }

    public void setType(BankAccountType type) {
        this.type = type;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public BigDecimal getBalance() {
        return balance;
    }

    public void setBalance(BigDecimal balance) {
        this.balance = balance;
    }

    public Currency getCurrency() {
        return currency;
    }

    public void setCurrency(Currency currency) {
        this.currency = currency;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        BankAccount that = (BankAccount) o;
        return id == that.id && type == that.type && Objects.equals(username, that.username) && Objects.equals(balance, that.balance) && currency == that.currency;
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, type, username, balance, currency);
    }

    @Override
    public String toString() {
        return new StringJoiner(", ", BankAccount.class.getSimpleName() + "[", "]")
                .add("id=" + id)
                .add("type=" + type)
                .add("username='" + username + "'")
                .add("balance=" + balance)
                .add("currency=" + currency)
                .toString();
    }
}