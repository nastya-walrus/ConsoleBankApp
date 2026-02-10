package org.example;

import org.example.DAO.BankAccountDAO;
import org.example.service.BankAccountService;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;

public class Main {
    public static void main(String[] args) throws IOException {

        BufferedReader reader =
                new BufferedReader(new InputStreamReader(System.in));

        BankAccountDAO bankAccountDAO = new BankAccountDAO();

        BankAccountService bankAccountService =
                new BankAccountService(bankAccountDAO, reader);

        try {
            bankAccountService.run();
        } catch (Exception e) {
            System.out.println("Ошибка приложения: " + e.getMessage());
        }
    }
}