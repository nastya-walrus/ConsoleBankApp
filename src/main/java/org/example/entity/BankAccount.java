package org.example.entity;

import java.util.StringJoiner;

public class BankAccount {

    private int id;
    private String username;
    private double currantBalance;
    private String currency;

    public BankAccount() {}

    public BankAccount(int id, String username, double currantBalance, String currency) {
        this.id = id;
        this.username = username;
        this.currantBalance = currantBalance;
        this.currency = currency;
    }

    public int getId() {return id;}
    public void setId(int id) {this.id = id;}
    public String getUsername() {return username;}
    public void setUsername(String username) {this.username = username;}
    public double getCurrantBalance() {return currantBalance;}
    public void setCurrantBalance(double currantBalance) {this.currantBalance = currantBalance;}
    public String getCurrency() {return currency;}
    public void setCurrency(String currency) {this.currency = currency;}

    @Override
    public String toString() {
        return new StringJoiner(", ", BankAccount.class.getSimpleName() + "[", "]")
                .add("id=" + id)
                .add("username='" + username + "'")
                .add("currantBalance=" + currantBalance)
                .add("currency='" + currency + "'")
                .toString();
    }
}
