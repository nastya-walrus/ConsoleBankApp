package org.example.service;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.example.DAO.BankAccountDAO;
import org.example.entity.BankAccount;

import java.io.BufferedReader;
import java.io.IOException;

public class BankAccountService {

    private static final Logger LOGGER = LogManager.getLogger(BankAccountService.class);
    private final BankAccountDAO bankAccountDAO;
    private final BufferedReader reader;
    private boolean isExitCommand = false;

    public BankAccountService(BankAccountDAO bankAccountDAO, BufferedReader reader) {
        this.bankAccountDAO = bankAccountDAO;
        this.reader = reader;
    }


    public void run() throws IOException {
        LOGGER.info("BankAccount service started");
        while (!isExitCommand) {
            welcomeMessage();
        }
        LOGGER.info("BankAccount service stopped");
    }


    public void welcomeMessage() throws IOException {

        LOGGER.info("Printed commands list");

        System.out.println("Ожидаю команды. Напишите число (0-6). " +
                "\n[1]: Создать счёт; " +
                "\n[2]: Пополнить счёт; " +
                "\n[3]: Снять средства со счёта; " +
                "\n[4]: Перевести средства со счёта на счёт; " +
                "\n[5]: Показать информацию о счёте; " +
                "\n[6]: Удалить банковский счёт" +
                "\n[0]: Выход");

        switch (reader.readLine()) {
            case "1" -> createBankAccount();
            case "2" -> depositBankAccount();
            case "3" -> withdrawBankAccount();
            case "4" -> transferBankAccount();
            case "5" -> infoBankAccount();
            case "6" -> deleteBankAccount();
            case "0" -> isExitCommand = true;
            default -> System.out.println("Неизвестная команда");
        }
    }


    public void createBankAccount() throws IOException {

        LOGGER.info("User chose create bank account");

            System.out.print("Имя владельца: ");
            String username = reader.readLine();
            System.out.print("Баланс: ");
            double currantBalance = Double.parseDouble(reader.readLine());
            System.out.print("Валюта (RUB/USD/EUR): ");
            String currency = reader.readLine();

            BankAccount createdBankAccount = new BankAccount(0, username, currantBalance, currency);
            bankAccountDAO.createBankAccount(createdBankAccount);
            System.out.println("Создан банковский счёт. Ваш номер счёта - " + createdBankAccount.getId());

        LOGGER.info("Bank account {} created", createdBankAccount);
    }


    public void depositBankAccount() throws IOException {

        LOGGER.info("User chose deposit bank account");

        System.out.print("Номер счёта: ");
        int foundBankAccount = Integer.parseInt(reader.readLine());

        System.out.print("Сумма для пополнения: ");
        double amount = Double.parseDouble(reader.readLine());

        BankAccount depositedBankAccount = bankAccountDAO.depositBankAccount(foundBankAccount, amount);
        System.out.println("Счёт пополнен. Баланс: " + depositedBankAccount);

        LOGGER.info("Bank account {} deposited", foundBankAccount);
    }


    public void withdrawBankAccount() throws IOException {

        LOGGER.info("User chose withdraw bank account");

        System.out.print("Номер счёта: ");
        int foundBankAccount = Integer.parseInt(reader.readLine());

        System.out.print("Сумма для снятия: ");
        double amount = Double.parseDouble(reader.readLine());

        BankAccount withdrawBankAccount = bankAccountDAO.withdrawBankAccount(foundBankAccount, amount);
        System.out.println("Средства сняты. Баланс: " + withdrawBankAccount);

        LOGGER.info("Funds have been withdraw from bank account {}", foundBankAccount);
    }


    public void transferBankAccount() throws IOException {

        LOGGER.info("User chose transfer funds to another bank account");

        System.out.print("Номер счёта отправителя: ");
        int fromId = Integer.parseInt(reader.readLine());

        System.out.print("Номер счёта получателя: ");
        int toId = Integer.parseInt(reader.readLine());

        System.out.print("Сумма перевода: ");
        double amount = Double.parseDouble(reader.readLine());

        bankAccountDAO.transferBankAccount(fromId, toId, amount);
        System.out.println("Перевод выполнен");

        LOGGER.info("Funds have been transferred from " +
                "bank account {} to bank account {}", fromId, toId);
    }


    public void infoBankAccount() throws IOException {
        LOGGER.info("User chose info bank account");

        System.out.println("Номер счёта: ");
        int id = Integer.parseInt(reader.readLine());

        BankAccount foundBankAccount = bankAccountDAO.infoBankAccount(id);
        if (foundBankAccount == null) {
            System.out.println("Счёт не найден");
        } else {
            System.out.println("""
                ---- Информация о счёте ----
                Номер счёта: %d
                Имя владельца: %s
                Баланс: %.2f
                Валюта: %s
                ---------------------------
                """.formatted(
                    foundBankAccount.getId(),
                    foundBankAccount.getUsername(),
                    foundBankAccount.getCurrantBalance(),
                    foundBankAccount.getCurrency()
            ));
        }
        LOGGER.info("Bank account {} info was found", foundBankAccount);
    }

    public void deleteBankAccount() throws IOException {

        LOGGER.info("User chose delete user");

        System.out.print("Номер удаляемого cчёта: ");
        int deletedId = Integer.parseInt(reader.readLine());
        bankAccountDAO.deleteBankAccount(deletedId);
        System.out.println("Удалено (если существовало)");

        LOGGER.info("BankAccount {} deleted", deletedId);
    }
}
