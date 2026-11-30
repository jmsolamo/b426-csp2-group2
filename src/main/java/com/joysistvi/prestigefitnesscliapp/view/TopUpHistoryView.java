package com.joysistvi.prestigefitnesscliapp.view;

import com.joysistvi.prestigefitnesscliapp.model.PaymentMethod;
import com.joysistvi.prestigefitnesscliapp.model.TopUpHistory;
import com.joysistvi.prestigefitnesscliapp.service.PaymentMethodService;
import com.joysistvi.prestigefitnesscliapp.service.TopUpHistoryService;

import java.math.BigDecimal;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

public class TopUpHistoryView {
    private final TopUpHistoryService topupService;
    private final PaymentMethodService paymentMethodService;
    private final Scanner scanner;

    public TopUpHistoryView(TopUpHistoryService topupService, PaymentMethodService paymentMethodService, Scanner scanner) {
        this.topupService = topupService;
        this.paymentMethodService = paymentMethodService;
        this.scanner = scanner;
    }

    public void handleAdminMenu() {
        while (true) {
            clearScreen();
            System.out.println("\n========================================");
            System.out.println("       TOP-UP HISTORY MANAGEMENT");
            System.out.println("========================================");
            System.out.println();
            System.out.println("  [1] View All Top-Up Records");
            System.out.println("  [2] View Pending Top-Ups");
            System.out.println("  [3] Complete Pending Top-Up (Verify & Credit Card)");
            System.out.println("  [4] Mark Pending Top-Up as FAILED");
            System.out.println("  [5] Refund Completed Top-Up");
            System.out.println("  [6] Delete Top-Up Record");
            System.out.println();
            System.out.println("  [0] Back");
            System.out.println();
            System.out.println("----------------------------------------");

            int choice = promptForInt("Enter your choice: ");
            switch (choice) {
                case 1 -> displayAll();
                case 2 -> displayPending();
                case 3 -> promptCompleteTopup();
                case 4 -> promptFailTopup();
                case 5 -> promptRefundTopup();
                case 6 -> promptDelete();
                case 0 -> { return; }
                default -> System.out.println("Invalid option.");
            }
            pressEnterToContinue();
        }
    }

    private void displayPending() {
        printTable("----- Pending Top-Up Requests -----", topupService.getPending(), "No pending top-ups.");
    }

    private void promptFailTopup() {
        displayPending();
        int id = promptForInt("Enter Top-Up ID to mark FAILED: ");
        if (topupService.failTopup(id)) {
            System.out.println("Top-up marked FAILED.");
        }
    }

    private void promptRefundTopup() {
        displayAll();
        int id = promptForInt("Enter Top-Up ID to refund: ");
        if (topupService.refundTopup(id)) {
            System.out.println("Top-up refunded and card balance deducted.");
        }
    }

    private void promptDelete() {
        displayAll();
        int id = promptForInt("Enter Top-Up ID to delete: ");
        System.out.print("Are you sure? This cannot be undone. (Y/N): ");
        if (!"Y".equalsIgnoreCase(scanner.nextLine().trim())) {
            System.out.println("Delete cancelled.");
        } else if (topupService.delete(id)) {
            System.out.println("Top-up record deleted.");
        }
    }

    private void promptCompleteTopup() {
        List<TopUpHistory> pending = topupService.getPending();
        printTable("----- Pending Top-Up Requests -----", pending, "No pending top-ups.");
        if (pending == null || pending.isEmpty()) return;

        int id = promptForInt("Enter Top-Up ID to complete: ");
        TopUpHistory th = topupService.getById(id);
        if (th == null) {
            System.out.println("Error: Top-up record #" + id + " not found.");
            return;
        }
        if (!"PENDING".equalsIgnoreCase(th.getStatus())) {
            System.out.println("Error: Top-up #" + id + " is not PENDING (status: " + th.getStatus() + ").");
            return;
        }

        BigDecimal amt = th.getAmount() != null ? th.getAmount() : BigDecimal.ZERO;
        System.out.println("\n----- Top-Up Verification Details -----");
        System.out.println("Member                : " + (th.getMemberName() != null ? th.getMemberName() : "-"));
        System.out.println("Card No               : " + (th.getCardNo() != null ? th.getCardNo() : "-"));
        System.out.println("Topup Ref             : " + th.getTopupReference());
        System.out.println("Payment Method        : " + th.getPaymentMethodName());
        System.out.printf("Amount                : PHP %.2f%n", amt);
        System.out.println("Submitted Payment Ref : " + (th.getPaymentReference() != null && !th.getPaymentReference().isBlank() ? th.getPaymentReference() : "(none)"));

        String expectedRef = th.getPaymentReference() != null ? th.getPaymentReference().trim() : "";
        if (!expectedRef.isEmpty()) {
            System.out.print("Re-enter payment reference to verify: ");
            String enteredRef = scanner.nextLine().trim();
            if (!expectedRef.equalsIgnoreCase(enteredRef)) {
                System.out.println("Verification failed: Payment reference does not match. Top-up remains PENDING.");
                return;
            }
        } else {
            System.out.printf("Confirm complete top-up and credit PHP %.2f to card? (Y/N): ", amt);
            if (!"Y".equalsIgnoreCase(scanner.nextLine().trim())) {
                System.out.println("Top-up completion cancelled.");
                return;
            }
        }

        if (topupService.completeTopup(id)) {
            System.out.println("Top-up verified, completed, and membership card credited!");
        }
    }

    public void displayAll() {
        printTable("----- Top-Up History -----", topupService.getAll(), "No top-up records found.");
    }

    public void displayUserTopups(int userId) {
        printMemberTable("----- My Top-Up History -----", topupService.getByUserId(userId), "No top-up history found.");
    }

    public void handleMemberTopups(int userId) {
        String searchKeyword = "";
        while (true) {
            clearScreen();
            List<TopUpHistory> fullList = topupService.getByUserId(userId);
            boolean filtering = !searchKeyword.isEmpty();
            List<TopUpHistory> displayed = filtering ? filterMemberTopups(fullList, searchKeyword) : fullList;
            String header = filtering
                    ? "----- Search Top-Up History (\"" + searchKeyword + "\") -----"
                    : "----- My Top-Up History -----";
            String emptyMsg = filtering ? "No matching top-up history found." : "No top-up history found.";
            printMemberTable(header, displayed, emptyMsg);
            System.out.println();
            System.out.println("1. Print Receipt");
            System.out.println("2. Search");
            System.out.println("0. Back");
            int choice = promptForInt("Enter your choice: ");
            switch (choice) {
                case 1 -> {
                    if (displayed == null || displayed.isEmpty()) {
                        System.out.println("No top-up records available to print.");
                        pressEnterToContinue();
                        continue;
                    }
                    int id = promptForInt("Enter Top-Up ID to print receipt (0 to back): ");
                    if (id <= 0) {
                        continue;
                    }
                    TopUpHistory match = null;
                    for (TopUpHistory th : displayed) {
                        if (th.getId() == id) {
                            match = th;
                            break;
                        }
                    }
                    if (match == null) {
                        System.out.println("Top-up record not found.");
                    } else {
                        printTopupReceipt(match);
                    }
                    pressEnterToContinue();
                }
                case 2 -> {
                    System.out.print("Enter keyword to search (blank to show all): ");
                    searchKeyword = scanner.nextLine().trim();
                }
                case 0 -> { return; }
                default -> {
                    System.out.println("Invalid option.");
                    pressEnterToContinue();
                }
            }
        }
    }

    private List<TopUpHistory> filterMemberTopups(List<TopUpHistory> list, String keyword) {
        List<TopUpHistory> matches = new ArrayList<>();
        if (list == null) {
            return matches;
        }
        String kw = keyword.toLowerCase();
        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("MM-dd-yyyy HH:mm:ss");
        for (TopUpHistory th : list) {
            String dateStr = th.getTopupDate() != null ? th.getTopupDate().toLocalDateTime().format(fmt) : "";
            String topupRef = th.getTopupReference() != null ? th.getTopupReference().toLowerCase() : "";
            String method = th.getPaymentMethodName() != null ? th.getPaymentMethodName().toLowerCase() : "";
            String payRef = th.getPaymentReference() != null ? th.getPaymentReference().toLowerCase() : "";
            String status = th.getStatus() != null ? th.getStatus().toLowerCase() : "";
            BigDecimal amt = th.getAmount() != null ? th.getAmount() : BigDecimal.ZERO;
            String amtStr = String.format("%.2f", amt);
            if (String.valueOf(th.getId()).contains(kw)
                    || topupRef.contains(kw)
                    || method.contains(kw)
                    || payRef.contains(kw)
                    || status.contains(kw)
                    || amtStr.contains(kw)
                    || dateStr.toLowerCase().contains(kw)) {
                matches.add(th);
            }
        }
        return matches;
    }

    private void printTopupReceipt(TopUpHistory th) {
        DateTimeFormatter dateFmt = DateTimeFormatter.ofPattern("MM-dd-yyyy");
        DateTimeFormatter timeFmt = DateTimeFormatter.ofPattern("HH:mm:ss");
        String txDate = "N/A";
        String txTime = "N/A";
        if (th.getTopupDate() != null) {
            var ldt = th.getTopupDate().toLocalDateTime();
            txDate = ldt.format(dateFmt);
            txTime = ldt.format(timeFmt);
        }
        BigDecimal amt = th.getAmount() != null ? th.getAmount() : BigDecimal.ZERO;

        System.out.println("\n=============================================");
        System.out.println("       PRESTIGE TOP-UP OFFICIAL RECEIPT");
        System.out.println("=============================================");
        System.out.printf("  Top-Up Reference    : %s%n", th.getTopupReference());
        System.out.printf("  Name                : %s%n", th.getMemberName() != null ? th.getMemberName() : "N/A");
        System.out.printf("  Membership Card no. : %s%n", th.getCardNo() != null ? th.getCardNo() : "N/A");
        System.out.printf("  Payment Method      : %s%n", th.getPaymentMethodName() != null ? th.getPaymentMethodName() : "N/A");
        System.out.printf("  Payment Reference   : %s%n", th.getPaymentReference() != null && !th.getPaymentReference().isBlank() ? th.getPaymentReference() : "-");
        System.out.printf("  Status              : %s%n", th.getStatus() != null ? th.getStatus() : "N/A");
        System.out.println("---------------------------------------------");
        System.out.printf("  Amount              : PHP %.2f%n", amt);
        System.out.printf("  Date                : %s%n", txDate);
        System.out.printf("  Time                : %s%n", txTime);
        System.out.println("=============================================");
    }

    public void promptSubmitTopup(int userId) {
        System.out.println("\n----- Submit Wallet Top-Up -----");
        System.out.println();
        System.out.println("  Select Payment Method");
        System.out.println("  [1] E-Wallet");
        System.out.println("  [2] Bank Transfer");
        System.out.println();

        int methodChoice = promptForInt("Enter your choice: ");
        String methodType;

        switch (methodChoice) {
            case 1 -> methodType = "E_WALLET";
            case 2 -> methodType = "BANK_TRANSFER";
            default -> {
                System.out.println("Invalid option.");
                return;
            }
        }

        List<PaymentMethod> methods = paymentMethodService.getByType(methodType);
        if (methods.isEmpty()) {
            System.out.println("\nNo available payment methods for this type. Contact admin.");
            return;
        }

        System.out.println();
        for (int i = 0; i < methods.size(); i++) {
            System.out.println("  [" + (i + 1) + "] " + methods.get(i).getMethodName());
        }
        System.out.println();

        int providerChoice = promptForInt("Select provider: ");
        if (providerChoice < 1 || providerChoice > methods.size()) {
            System.out.println("Invalid option.");
            return;
        }

        PaymentMethod selected = methods.get(providerChoice - 1);
        System.out.println();
        System.out.println("  Send your payment to");
        System.out.printf("  %-14s : %s%n", selected.getMethodName() + " No", selected.getAccountNumber());
        System.out.printf("  %-14s : %s%n", "Name", selected.getAccountName());
        System.out.println();

        BigDecimal amount = promptForDecimal("Enter top-up amount (PHP): ");
        System.out.print("Enter Payment Reference No: ");
        String payRef = scanner.nextLine();

        if (topupService.submitTopup(userId, selected.getId(), payRef, amount)) {
            System.out.println("Top-up request submitted (status: PENDING admin verification)!");
        } else {
            System.out.println("Failed to submit top-up.");
        }
    }

    private void printTable(String header, List<TopUpHistory> list, String emptyMsg) {
        String border = "+------+--------------------+------------------+------------------+----------------+-----------+---------------+------------+";

        System.out.println("\n" + header);
        System.out.println(border);
        System.out.printf("| %-4s | %-18s | %-16s | %-16s | %-14s | %9s | %-13s | %-10s |%n",
                "ID", "Topup Ref", "Payment Ref", "Member", "Card No", "Amount", "Method", "Status");
        System.out.println(border);

        if (list == null || list.isEmpty()) {
            System.out.printf("| %-120s |%n", truncate(emptyMsg, 120));
            System.out.println(border);
            return;
        }

        for (TopUpHistory th : list) {
            BigDecimal amt = th.getAmount() != null ? th.getAmount() : BigDecimal.ZERO;
            System.out.printf("| %-4d | %-18s | %-16s | %-16s | %-14s | %9s | %-13s | %-10s |%n",
                    th.getId(),
                    truncate(th.getTopupReference(), 18),
                    truncate(th.getPaymentReference() != null ? th.getPaymentReference() : "-", 16),
                    truncate(th.getMemberName(), 16),
                    truncate(th.getCardNo(), 14),
                    String.format("%.2f", amt),
                    truncate(th.getPaymentMethodName(), 13),
                    truncate(th.getStatus(), 10));
        }

        System.out.println(border);
    }

    private void printMemberTable(String header, List<TopUpHistory> list, String emptyMsg) {
        String border = "+------+----------------------+-----------------+-----------------------+------------+------------+";

        System.out.println("\n" + header);
        System.out.println(border);
        System.out.printf("| %-4s | %-20s | %-15s | %-21s | %10s | %-10s |%n",
                "ID", "Topup Reference no.", "Payment Method", "Payment Reference no.", "Amount", "Status");
        System.out.println(border);

        if (list == null || list.isEmpty()) {
            System.out.printf("| %-95s |%n", truncate(emptyMsg, 95));
            System.out.println(border);
            return;
        }

        for (TopUpHistory th : list) {
            BigDecimal amt = th.getAmount() != null ? th.getAmount() : BigDecimal.ZERO;
            System.out.printf("| %-4d | %-20s | %-15s | %-21s | %10s | %-10s |%n",
                    th.getId(),
                    truncate(th.getTopupReference(), 20),
                    truncate(th.getPaymentMethodName(), 15),
                    truncate(th.getPaymentReference() != null ? th.getPaymentReference() : "-", 21),
                    String.format("%.2f", amt),
                    truncate(th.getStatus(), 10));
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

    private BigDecimal promptForDecimal(String msg) {
        while (true) {
            System.out.print(msg);
            try {
                return new BigDecimal(scanner.nextLine().trim());
            } catch (NumberFormatException e) {
                System.out.println("Invalid decimal amount. Try again.");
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
