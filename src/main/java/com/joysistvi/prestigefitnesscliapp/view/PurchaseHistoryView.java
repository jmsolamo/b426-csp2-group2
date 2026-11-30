package com.joysistvi.prestigefitnesscliapp.view;

import com.joysistvi.prestigefitnesscliapp.model.MembershipCard;
import com.joysistvi.prestigefitnesscliapp.model.PurchaseHistory;
import com.joysistvi.prestigefitnesscliapp.service.MembershipCardService;
import com.joysistvi.prestigefitnesscliapp.service.PurchaseHistoryService;

import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

public class PurchaseHistoryView {

    private final PurchaseHistoryService phService;
    private final MembershipCardService membershipCardService;
    private final Scanner scanner;

    public PurchaseHistoryView(PurchaseHistoryService phService, MembershipCardService membershipCardService, Scanner scanner) {
        this.phService = phService;
        this.membershipCardService = membershipCardService;
        this.scanner = scanner;
    }

    public void handleMemberTransactionHistoryMenu(int userId, TopUpHistoryView topUpHistoryView) {
        while (true) {
            clearScreen();
            System.out.println("\n========================================");
            System.out.println("         TRANSACTION HISTORY");
            System.out.println("========================================");
            System.out.println();
            System.out.println("  [1] Purchase History");
            System.out.println("  [2] Top-Up History");
            System.out.println();
            System.out.println("  [0] Back");
            System.out.println();
            System.out.println("----------------------------------------");

            int txChoice = promptForInt("Enter your choice: ");
            switch (txChoice) {
                case 1 -> handleMemberPurchaseHistory(userId);
                case 2 -> topUpHistoryView.handleMemberTopups(userId);
                case 0 -> { return; }
                default -> {
                    System.out.println("Invalid option.");
                    pressEnterToContinue();
                }
            }
        }
    }

    private void handleMemberPurchaseHistory(int userId) {
        MembershipCard card = membershipCardService.getActiveCardByUserId(userId);
        if (card == null) {
            System.out.println("\nYou do not have an active membership card.");
            pressEnterToContinue();
            return;
        }
        String searchKeyword = "";
        while (true) {
            clearScreen();
            List<PurchaseHistory> fullList = phService.findByMembershipCardId(card.getId());
            boolean filtering = !searchKeyword.isEmpty();
            List<PurchaseHistory> displayed = filtering ? filterMemberPurchases(fullList, searchKeyword) : fullList;
            String header = filtering
                    ? "----- Search Purchase History (\"" + searchKeyword + "\") -----"
                    : "----- My Purchase History -----";
            String emptyMsg = filtering ? "No matching purchase history found." : "No purchase history found.";
            printMemberTable(header, displayed, emptyMsg);
            System.out.println();
            System.out.println("1. Print Receipt");
            System.out.println("2. Search");
            System.out.println("0. Back");
            int choice = promptForInt("Enter your choice: ");
            switch (choice) {
                case 1 -> {
                    if (displayed == null || displayed.isEmpty()) {
                        System.out.println("No purchase records available to print.");
                        pressEnterToContinue();
                        continue;
                    }
                    int id = promptForInt("Enter Purchase ID to print receipt (0 to back): ");
                    if (id <= 0) {
                        continue;
                    }
                    PurchaseHistory match = null;
                    for (PurchaseHistory p : displayed) {
                        if (p.getId() == id) {
                            match = p;
                            break;
                        }
                    }
                    if (match == null) {
                        System.out.println("Purchase record not found.");
                    } else {
                        printPurchaseReceipt(match);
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

    private List<PurchaseHistory> filterMemberPurchases(List<PurchaseHistory> list, String keyword) {
        List<PurchaseHistory> matches = new ArrayList<>();
        if (list == null) {
            return matches;
        }
        String kw = keyword.toLowerCase();
        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("MM-dd-yyyy HH:mm:ss");
        for (PurchaseHistory p : list) {
            String dateStr = p.getPurchaseDate() != null ? p.getPurchaseDate().toLocalDateTime().format(fmt) : "";
            String ref = p.getPurchaseReference() != null ? p.getPurchaseReference().toLowerCase() : "";
            String rawCat = p.getCategory() != null ? p.getCategory().toLowerCase() : "";
            String fmtCat = formatCategory(p.getCategory()).toLowerCase();
            String amtStr = formatSignedAmount(p).toLowerCase();
            String statusStr = p.getStatus() != null ? p.getStatus().toLowerCase() : "success";
            if (String.valueOf(p.getId()).contains(kw)
                    || ref.contains(kw)
                    || rawCat.contains(kw)
                    || fmtCat.contains(kw)
                    || amtStr.contains(kw)
                    || statusStr.contains(kw)
                    || dateStr.toLowerCase().contains(kw)) {
                matches.add(p);
            }
        }
        return matches;
    }

    private void printPurchaseReceipt(PurchaseHistory purchase) {
        DateTimeFormatter dateFmt = DateTimeFormatter.ofPattern("MM-dd-yyyy");
        DateTimeFormatter timeFmt = DateTimeFormatter.ofPattern("HH:mm:ss");
        String txDate = "N/A";
        String txTime = "N/A";
        if (purchase.getPurchaseDate() != null) {
            var ldt = purchase.getPurchaseDate().toLocalDateTime();
            txDate = ldt.format(dateFmt);
            txTime = ldt.format(timeFmt);
        }

        String status = purchase.getStatus() != null ? purchase.getStatus() : "Success";
        String amountLabel = "Refund".equalsIgnoreCase(status) ? "Amount Refunded" : "Amount Paid";

        System.out.println("\n=============================================");
        System.out.println("      PRESTIGE PURCHASE OFFICIAL RECEIPT");
        System.out.println("=============================================");
        System.out.printf("  Reference No        : %s%n", purchase.getPurchaseReference());
        System.out.printf("  Name                : %s%n", purchase.getMemberName() != null ? purchase.getMemberName() : "N/A");
        System.out.printf("  Membership Card no. : %s%n", purchase.getCardNo() != null ? purchase.getCardNo() : "N/A");
        System.out.printf("  Category            : %s%n", formatCategory(purchase.getCategory()));
        System.out.printf("  Status              : %s%n", status);
        System.out.println("---------------------------------------------");
        System.out.printf("  %-19s : PHP %.2f%n", amountLabel, Math.abs(purchase.getAmount()));
        System.out.printf("  Date                : %s%n", txDate);
        System.out.printf("  Time                : %s%n", txTime);
        System.out.println("=============================================");
    }

    public void handlePaymentsAndTransactionsMenu(TopUpHistoryView topUpHistoryView,
                                                    PaymentMethodView paymentMethodView) {
        while (true) {
            clearScreen();
            System.out.println("\n========================================");
            System.out.println("  PAYMENTS & TRANSACTIONS MANAGEMENT");
            System.out.println("========================================");
            System.out.println();
            System.out.println("  [1] Purchase History");
            System.out.println("  [2] Top-Ups");
            System.out.println("  [3] Payment Methods");
            System.out.println();
            System.out.println("  [0] Back");
            System.out.println();
            System.out.println("----------------------------------------");

            int choice = promptForInt("Enter your choice: ");
            switch (choice) {
                case 1 -> handleMenu();
                case 2 -> topUpHistoryView.handleAdminMenu();
                case 3 -> paymentMethodView.handleMenu();
                case 0 -> { return; }
                default -> {
                    System.out.println("Invalid option.");
                    pressEnterToContinue();
                }
            }
        }
    }

    public void handleMenu() {
        while (true) {
            clearScreen();
            System.out.println("\n========================================");
            System.out.println("       PURCHASE HISTORY MANAGEMENT");
            System.out.println("========================================");
            System.out.println();
            System.out.println("  [1] View All Purchase History");
            System.out.println("  [2] Search Purchase History");
            System.out.println("  [3] Delete Purchase History");
            System.out.println();
            System.out.println("  [0] Back");
            System.out.println();
            System.out.println("----------------------------------------");

            int choice = promptForInt("Enter your choice: ");

            switch (choice) {
                case 1 -> displayAll();
                case 2 -> promptSearch();
                case 3 -> promptDelete();
                case 0 -> {
                    return;
                }
                default -> System.out.println("Invalid option.");
            }

            pressEnterToContinue();
        }
    }

    public void displayByCardId(int membershipCardId) {
        printMemberTable("----- My Purchase History -----",
                phService.findByMembershipCardId(membershipCardId),
                "No purchase history found.");
    }

    public void displayAll() {
        printTable("----- All Purchase History -----",
                phService.findAll(),
                "No purchase history found.");
    }

    private void promptSearch() {
        System.out.print("Enter keyword (Card ID / Reference / Category / Member / Amount / Status / Date): ");
        String keyword = scanner.nextLine();

        printTable("----- Search Purchase History -----",
                phService.search(keyword),
                "No matching purchase history found.");
    }

    private void promptDelete() {
        displayAll();

        int id = promptForInt("Enter purchase history ID to delete: ");

        System.out.print("Are you sure? This cannot be undone. (Y/N): ");

        if (!"Y".equalsIgnoreCase(scanner.nextLine().trim())) {
            System.out.println("Delete cancelled.");
            return;
        }

        if (phService.deleteById(id)) {
            System.out.println("Purchase history deleted.");
        } else {
            System.out.println("Failed to delete purchase history.");
        }
    }

    private void printTable(String header, List<PurchaseHistory> list, String emptyMsg) {
        String border = "+-------+----------------------+------------------------+----------------------+-------------+--------------+------------+-------------------------+";

        System.out.println("\n" + header);
        System.out.println(border);
        System.out.printf("| %-5s | %-20s | %-22s | %-20s | %-11s | %12s | %-10s | %-23s |%n",
                "ID", "Member", "Reference", "Category", "Category ID", "Amount", "Status", "Date and Time");
        System.out.println(border);

        if (list == null || list.isEmpty()) {
            System.out.printf("| %-144s |%n", truncate(emptyMsg, 144));
            System.out.println(border);
            return;
        }

        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("MM-dd-yyyy HH:mm:ss");
        for (PurchaseHistory purchase : list) {
            String dateStr = purchase.getPurchaseDate() != null
                    ? purchase.getPurchaseDate().toLocalDateTime().format(fmt) : "";
            String status = purchase.getStatus() != null ? purchase.getStatus() : "Success";
            System.out.printf("| %-5d | %-20s | %-22s | %-20s | %-11d | %12s | %-10s | %-23s |%n",
                    purchase.getId(),
                    truncate(purchase.getMemberName() != null ? purchase.getMemberName() : "Card #" + purchase.getMembershipCardId(), 20),
                    truncate(purchase.getPurchaseReference(), 22),
                    truncate(formatCategory(purchase.getCategory()), 20),
                    purchase.getCategoryId(),
                    truncate(formatSignedAmount(purchase), 12),
                    truncate(status, 10),
                    truncate(dateStr, 23));
        }

        System.out.println(border);
    }

    private void printMemberTable(String header, List<PurchaseHistory> list, String emptyMsg) {
        String border = "+-------+------------------------+----------------------+--------------+------------+-------------------------+";

        System.out.println("\n" + header);
        System.out.println(border);
        System.out.printf("| %-5s | %-22s | %-20s | %12s | %-10s | %-23s |%n",
                "ID", "Reference no.", "Category", "Amount", "Status", "Date and Time");
        System.out.println(border);

        if (list == null || list.isEmpty()) {
            System.out.printf("| %-107s |%n", truncate(emptyMsg, 107));
            System.out.println(border);
            return;
        }

        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("MM-dd-yyyy HH:mm:ss");
        for (PurchaseHistory purchase : list) {
            String dateStr = purchase.getPurchaseDate() != null
                    ? purchase.getPurchaseDate().toLocalDateTime().format(fmt) : "";
            String status = purchase.getStatus() != null ? purchase.getStatus() : "Success";
            System.out.printf("| %-5d | %-22s | %-20s | %12s | %-10s | %-23s |%n",
                    purchase.getId(),
                    truncate(purchase.getPurchaseReference(), 22),
                    truncate(formatCategory(purchase.getCategory()), 20),
                    truncate(formatSignedAmount(purchase), 12),
                    truncate(status, 10),
                    truncate(dateStr, 23));
        }

        System.out.println(border);
    }

    private String formatSignedAmount(PurchaseHistory p) {
        double amt = Math.abs(p.getAmount());
        String status = p.getStatus() != null ? p.getStatus().trim() : "Success";
        if ("Refund".equalsIgnoreCase(status)) {
            return String.format("+%.2f", amt);
        }
        if ("Success".equalsIgnoreCase(status)) {
            return String.format("-%.2f", amt);
        }
        return String.format("%.2f", amt);
    }

    private String formatCategory(String category) {
        if (category == null) return "";
        return switch (category.trim().toUpperCase()) {
            case "CLASS" -> "Fitness Class";
            case "MEMBERSHIP" -> "Membership Plan";
            case "PERSONAL_TRAINING" -> "Personal Instructor";
            default -> category;
        };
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
