package org.example.service;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.example.DAO.BankAccountDAO;
import org.example.entity.BankAccount;
import org.example.enums.BankAccountType;
import org.example.enums.Currency;

import java.io.BufferedReader;
import java.io.IOException;
import java.math.BigDecimal;
import java.math.RoundingMode;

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

        try {
            System.out.print("Тип счёта (DEBIT/CREDIT): ");
            BankAccountType bankAccountType;
            try {
                bankAccountType = BankAccountType.valueOf(reader.readLine().toUpperCase());
            } catch (IllegalArgumentException e) {
                System.out.println("Некорректный тип счёта. Используйте DEBIT или CREDIT");
                return;

            }

            System.out.print("Имя владельца: ");
            String username = reader.readLine().trim();
            if (username.isEmpty() || !username.matches("^[^0-9]+$")) {
                System.out.println("Имя владельца не может быть пустым и не должно содержать цифры");
                return;
            }

            System.out.print("Баланс: ");
            BigDecimal balance = new BigDecimal(reader.readLine());
            if (bankAccountType == BankAccountType.DEBIT && balance.compareTo(BigDecimal.ZERO) < 0) {
                System.out.println("Дебетовый счёт не может иметь отрицательный баланс");
                return;
            }

            if (bankAccountType == BankAccountType.CREDIT) {
                if (balance.compareTo(BigDecimal.ZERO) < 0) {
                    System.out.println("Кредитный счёт не может иметь отрицательный баланс при создании");
                    return;
                }

                if (balance.compareTo(BigDecimal.valueOf(10000)) > 0) {
                    System.out.println("Кредитный лимит - 10000.00 RUB, или 100.00 USD, или 100.00 EUR");
                    return;
                }
            }

            System.out.print("Валюта (RUB/USD/EUR): ");
            Currency currency;
            try {
                currency = Currency.valueOf(reader.readLine().toUpperCase());
            } catch (IllegalArgumentException e) {
                System.out.println("Некорректная валюта. Используйте RUB, USD или EUR.");
                return;
            }

            BankAccount createdBankAccount;
            if (bankAccountType == BankAccountType.DEBIT) {
                createdBankAccount = bankAccountDAO.createDebitBankAccount(username, balance, currency);
            } else {
                createdBankAccount = bankAccountDAO.createCreditBankAccount(username, balance, currency);
            }

            System.out.println("Создан банковский счёт. Ваш номер счёта - " + createdBankAccount.getId());
            LOGGER.info("Bank account {} created", createdBankAccount);

        } catch (Exception e) {
            LOGGER.error("Ошибка при создании банковского счёта", e);
            System.out.println("Произошла ошибка при создании банковского счёта" + e.getMessage());
        }
    }


    public void depositBankAccount() throws IOException {

        LOGGER.info("User chose deposit bank account");

        try {
            System.out.print("Номер счёта: ");
            int id = Integer.parseInt(reader.readLine().trim());

            BankAccount foundBankAccount =
                    bankAccountDAO.getBankAccountById(id);

            if (foundBankAccount == null) {
                System.out.println("Счёт не найден");
                return;
            }

            System.out.print("Сумма для пополнения: ");
            BigDecimal amount =
                    new BigDecimal(reader.readLine().trim());

            if (amount.compareTo(BigDecimal.ZERO) <= 0) {
                System.out.println("Сумма пополнения должна быть больше 0");
                return;
            }

            if (foundBankAccount.getType() == BankAccountType.CREDIT) {

                BigDecimal newBalance =
                        foundBankAccount.getBalance().add(amount);

                BigDecimal limit;

                switch (foundBankAccount.getCurrency()) {
                    case RUB -> limit = BigDecimal.valueOf(10000);
                    case USD -> limit = BigDecimal.valueOf(100);
                    case EUR -> limit = BigDecimal.valueOf(100);
                    default -> throw new IllegalStateException("Неизвестная валюта");
                }

                if (newBalance.compareTo(limit) > 0) {
                    System.out.println("Превышен лимит кредитного счёта: 10000.00 RUB / 100.00 USD / 100.00 EUR");
                    return;
                }
            }

            BankAccount depositedBankAccount =
                    bankAccountDAO.depositBankAccount(id, amount);

            System.out.println("Счёт пополнен. Баланс: "
                    + depositedBankAccount.getBalance());

            LOGGER.info("Bank account {} deposited", id);

        } catch (NumberFormatException e) {
            System.out.println("Ошибка ввода. Введите корректные числовые значения.");
            LOGGER.error("Invalid number format during deposit", e);
        }
    }


    public void withdrawBankAccount() throws IOException {

        LOGGER.info("User chose withdraw bank account");

        try {
            System.out.print("Номер счёта: ");
            int id = Integer.parseInt(reader.readLine().trim());

            BankAccount foundBankAccount =
                    bankAccountDAO.getBankAccountById(id);

            if (foundBankAccount == null) {
                System.out.println("Счёт не найден");
                return;
            }

            System.out.print("Сумма для снятия: ");
            BigDecimal amount =
                    new BigDecimal(reader.readLine().trim());

            if (amount.compareTo(BigDecimal.ZERO) <= 0) {
                System.out.println("Сумма снятия должна быть больше 0");
                return;
            }

            BigDecimal newBalance = foundBankAccount.getBalance().subtract(amount);

            if (foundBankAccount.getType() == BankAccountType.DEBIT) {
                if (newBalance.compareTo(BigDecimal.ZERO) < 0) {
                    System.out.println("Недостаточно средств");
                    return;
                }
            } else if (foundBankAccount.getType() == BankAccountType.CREDIT) {

                BigDecimal limit;

                switch (foundBankAccount.getCurrency()) {
                    case RUB -> limit = BigDecimal.valueOf(-10000);
                    case USD -> limit = BigDecimal.valueOf(-100);
                    case EUR -> limit = BigDecimal.valueOf(-100);
                    default -> throw new IllegalStateException("Неизвестная валюта");
                }

                if (newBalance.compareTo(limit) < 0) {
                    System.out.println(
                            "Превышен кредитный лимит: -10000 RUB / -100 USD / -100 EUR"
                    );
                    return;
                }
            }

            BankAccount updatedBankAccount =
                    bankAccountDAO.withdrawBankAccount(id, amount);

            System.out.println("Средства сняты. Баланс: "
                    + updatedBankAccount.getBalance());

            LOGGER.info("Funds withdrawn from bank account {}", id);

        } catch (NumberFormatException e) {
            System.out.println("Ошибка ввода. Введите корректные числовые значения.");
            LOGGER.error("Invalid number format during withdraw", e);
        }
    }


    public void transferBankAccount() throws IOException {

        LOGGER.info("User chose transfer funds to another bank account");

        try {
            System.out.print("Номер счёта отправителя: ");
            int fromId = Integer.parseInt(reader.readLine().trim());

            BankAccount fromAccount =
                    bankAccountDAO.getBankAccountById(fromId);

            if (fromAccount == null) {
                System.out.println("Счёт отправителя не найден");
                return;
            }

            System.out.print("Номер счёта получателя: ");
            int toId = Integer.parseInt(reader.readLine().trim());

            BankAccount toAccount =
                    bankAccountDAO.getBankAccountById(toId);

            if (toAccount == null) {
                System.out.println("Счёт получателя не найден");
                return;
            }

            if (fromAccount.getCurrency() != toAccount.getCurrency()) {
                System.out.println("Невозможно выполнить перевод: разные валюты счетов");
                return;
            }

            System.out.print("Сумма перевода: ");
            BigDecimal amount =
                    new BigDecimal(reader.readLine().trim());

            if (amount.compareTo(BigDecimal.ZERO) <= 0) {
                System.out.println("Сумма перевода должна быть больше 0");
                return;
            }

            if (fromAccount.getBalance().compareTo(amount) < 0) {
                System.out.println("Недостаточно средств на счёте отправителя");
                return;
            }

            bankAccountDAO.transferBankAccount(fromId, toId, amount);

            System.out.println("Перевод выполнен успешно");
            LOGGER.info("Funds transferred from {} to {}", fromId, toId);

        } catch (NumberFormatException e) {
            System.out.println("Ошибка ввода. Введите корректные числовые значения.");
            LOGGER.error("Invalid number format during transfer", e);
        }
    }


    public void infoBankAccount() throws IOException {
        LOGGER.info("User chose info bank account");

        System.out.println("Номер счёта: ");
        int id = Integer.parseInt(reader.readLine());

        BankAccount foundBankAccount = bankAccountDAO.getBankAccountById(id);
        if (foundBankAccount == null) {
            System.out.println("Счёт не найден");
        } else {
            BigDecimal formattedBalance =
                    foundBankAccount.getBalance()
                            .setScale(2, RoundingMode.HALF_UP);

            System.out.println("""
                    ---- Информация о счёте ----
                    Номер счёта: %d
                    Имя владельца: %s
                    Баланс: %s %s
                    ---------------------------
                    """.formatted(
                    foundBankAccount.getId(),
                    foundBankAccount.getUsername(),
                    formattedBalance,
                    foundBankAccount.getCurrency()
            ));
        }
        LOGGER.info("Bank account {} info was found", foundBankAccount);
    }

    public void deleteBankAccount() throws IOException {

        LOGGER.info("User chose delete user");

        System.out.print("Номер удаляемого cчёта: ");
        int deletedId = Integer.parseInt(reader.readLine());

        BankAccount foundBankAccount = bankAccountDAO.getBankAccountById(deletedId);
        if (foundBankAccount == null) {
            System.out.println("Счёт не найден");
        } else {
        bankAccountDAO.deleteBankAccount(deletedId);
        System.out.println("Счёт удалён");
        }

        LOGGER.info("BankAccount {} deleted", deletedId);
    }
}