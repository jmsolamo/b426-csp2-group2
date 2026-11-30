package com.joysistvi.prestigefitnesscliapp.view;

import com.joysistvi.prestigefitnesscliapp.model.PaymentMethod;
import com.joysistvi.prestigefitnesscliapp.service.PaymentMethodService;

import java.util.List;
import java.util.Scanner;

public class PaymentMethodView {

    private final PaymentMethodService paymentMethodService;
    private final Scanner scanner;

    public PaymentMethodView(PaymentMethodService paymentMethodService, Scanner scanner) {
        this.paymentMethodService = paymentMethodService;
        this.scanner = scanner;
    }

    public void handleMenu() {
        while (true) {
            clearScreen();
            System.out.println("\n========================================");
            System.out.println("     PAYMENT METHOD MANAGEMENT");
            System.out.println("========================================");
            System.out.println();
            System.out.println("  [1] View All Active Payment Methods");
            System.out.println("  [2] Create Payment Method");
            System.out.println("  [3] Update Payment Method");
            System.out.println("  [4] Search Payment Methods");
            System.out.println("  [5] Archive Payment Method");
            System.out.println("  [6] Restore Payment Method");
            System.out.println("  [7] Delete Payment Method");
            System.out.println();
            System.out.println("  [0] Back");
            System.out.println();
            System.out.println("----------------------------------------");

            int choice = promptForInt("Enter your choice: ");
            switch (choice) {
                case 1 -> displayAllActive();
                case 2 -> promptCreate();
                case 3 -> promptUpdate();
                case 4 -> promptSearch();
                case 5 -> promptArchive();
                case 6 -> promptRestore();
                case 7 -> promptDelete();
                case 0 -> { return; }
                default -> {
                    System.out.println("Invalid option.");
                    pressEnterToContinue();
                }
            }
        }
    }

    private void displayAllActive() {
        showActiveTable();
        pressEnterToContinue();
    }

    private void showActiveTable() {
        List<PaymentMethod> list = paymentMethodService.getAllActive();
        printTable("----- Active Payment Methods -----", list, "No active payment methods found.");
    }

    private void promptCreate() {
        System.out.println("\n----- Create Payment Method -----");
        System.out.print("Method Name (e.g. GCash, Paymaya, BPI): ");
        String name = scanner.nextLine();
        System.out.println();
        System.out.println("  [1] E_WALLET");
        System.out.println("  [2] BANK_TRANSFER");
        int typeChoice = promptForInt("Select Method Type: ");
        String type;
        switch (typeChoice) {
            case 1 -> type = "E_WALLET";
            case 2 -> type = "BANK_TRANSFER";
            default -> {
                System.out.println("Invalid type.");
                pressEnterToContinue();
                return;
            }
        }
        System.out.print("Account Number: ");
        String accNo = scanner.nextLine();
        System.out.print("Account Name: ");
        String accName = scanner.nextLine();

        if (paymentMethodService.createPaymentMethod(name, type, accNo, accName)) {
            System.out.println("Payment method created successfully.");
        } else {
            System.out.println("Failed to create payment method.");
        }
        pressEnterToContinue();
    }

    private void promptUpdate() {
        showActiveTable();
        int id = promptForInt("Enter Payment Method ID to update: ");
        PaymentMethod existing = paymentMethodService.getById(id);
        if (existing == null) {
            System.out.println("Payment method not found.");
            pressEnterToContinue();
            return;
        }

        System.out.println("\nLeave blank to keep current value.");
        System.out.print("Method Name [" + existing.getMethodName() + "]: ");
        String name = scanner.nextLine().trim();
        if (name.isEmpty()) name = existing.getMethodName();

        System.out.println();
        System.out.println("  Current Type: " + existing.getMethodType());
        System.out.println("  [1] E_WALLET");
        System.out.println("  [2] BANK_TRANSFER");
        System.out.print("Select Method Type (0 to keep current): ");
        String typeInput = scanner.nextLine().trim();
        String type = existing.getMethodType();
        if ("1".equals(typeInput)) type = "E_WALLET";
        else if ("2".equals(typeInput)) type = "BANK_TRANSFER";

        System.out.print("Account Number [" + existing.getAccountNumber() + "]: ");
        String accNo = scanner.nextLine().trim();
        if (accNo.isEmpty()) accNo = existing.getAccountNumber();

        System.out.print("Account Name [" + existing.getAccountName() + "]: ");
        String accName = scanner.nextLine().trim();
        if (accName.isEmpty()) accName = existing.getAccountName();

        if (paymentMethodService.updatePaymentMethod(id, name, type, accNo, accName)) {
            System.out.println("Payment method updated successfully.");
        } else {
            System.out.println("Failed to update payment method.");
        }
        pressEnterToContinue();
    }

    private void promptSearch() {
        System.out.print("\nEnter search keyword: ");
        String keyword = scanner.nextLine();
        List<PaymentMethod> results = paymentMethodService.search(keyword);
        printTable("----- Search Results -----", results, "No matching payment methods found.");
        pressEnterToContinue();
    }

    private void promptArchive() {
        showActiveTable();
        int id = promptForInt("Enter Payment Method ID to archive: ");
        System.out.print("Are you sure? (Y/N): ");
        String confirm = scanner.nextLine();
        if ("Y".equalsIgnoreCase(confirm)) {
            if (paymentMethodService.archive(id)) {
                System.out.println("Payment method archived successfully.");
            } else {
                System.out.println("Failed to archive payment method.");
            }
        } else {
            System.out.println("Archive cancelled.");
        }
        pressEnterToContinue();
    }

    private void promptRestore() {
        List<PaymentMethod> archived = paymentMethodService.getAllArchived();
        printTable("----- Archived Payment Methods -----", archived, "No archived payment methods found.");
        if (archived.isEmpty()) return;

        int id = promptForInt("Enter Payment Method ID to restore: ");
        if (paymentMethodService.restore(id)) {
            System.out.println("Payment method restored successfully.");
        } else {
            System.out.println("Failed to restore payment method.");
        }
        pressEnterToContinue();
    }

    private void promptDelete() {
        showActiveTable();
        int id = promptForInt("\nEnter Payment Method ID to delete permanently: ");
        System.out.print("Are you sure? This cannot be undone. (Y/N): ");
        String confirm = scanner.nextLine();
        if ("Y".equalsIgnoreCase(confirm)) {
            if (paymentMethodService.delete(id)) {
                System.out.println("Payment method deleted permanently.");
            } else {
                System.out.println("Failed to delete payment method.");
            }
        } else {
            System.out.println("Delete cancelled.");
        }
        pressEnterToContinue();
    }

    private void printTable(String header, List<PaymentMethod> list, String emptyMsg) {
        String border = "+------+------------------+------------------+----------------------+----------------------+";

        System.out.println("\n" + header);
        System.out.println(border);
        System.out.printf("| %-4s | %-16s | %-16s | %-20s | %-20s |%n",
                "ID", "Method Name", "Type", "Account Number", "Account Name");
        System.out.println(border);

        if (list == null || list.isEmpty()) {
            System.out.printf("| %-87s |%n", truncate(emptyMsg, 87));
            System.out.println(border);
            return;
        }

        for (PaymentMethod pm : list) {
            System.out.printf("| %-4d | %-16s | %-16s | %-20s | %-20s |%n",
                    pm.getId(),
                    truncate(pm.getMethodName(), 16),
                    truncate(pm.getMethodType(), 16),
                    truncate(pm.getAccountNumber(), 20),
                    truncate(pm.getAccountName(), 20));
        }

        System.out.println(border);
    }

    private String truncate(String text, int maxLength) {
        if (text == null) return "";
        if (text.length() <= maxLength) return text;
        if (maxLength <= 3) return text.substring(0, maxLength);
        return text.substring(0, maxLength - 3) + "...";
    }

    private int promptForInt(String msg) {
        while (true) {
            System.out.print(msg);
            try {
                return Integer.parseInt(scanner.nextLine().trim());
            } catch (NumberFormatException e) {
                System.out.println("Invalid number. Try again.");
            }
        }
    }

    private void pressEnterToContinue() {
        System.out.print("\nPress Enter to continue...");
        scanner.nextLine();
    }

    private void clearScreen() {
        System.out.print("\033[H\033[2J");
        System.out.flush();
    }
}
