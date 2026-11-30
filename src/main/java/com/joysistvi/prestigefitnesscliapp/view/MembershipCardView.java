package com.joysistvi.prestigefitnesscliapp.view;

import com.joysistvi.prestigefitnesscliapp.model.MembershipCard;
import com.joysistvi.prestigefitnesscliapp.model.User;
import com.joysistvi.prestigefitnesscliapp.service.MembershipCardService;
import com.joysistvi.prestigefitnesscliapp.service.UserService;

import java.math.BigDecimal;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Scanner;
import java.util.Set;

public class MembershipCardView {

    private final MembershipCardService cardService;
    private final TopUpHistoryView topUpHistoryView;
    private final UserService userService;
    private final Scanner scanner;

    public MembershipCardView(MembershipCardService cardService, TopUpHistoryView topUpHistoryView,
                              UserService userService, Scanner scanner) {
        this.cardService = cardService;
        this.topUpHistoryView = topUpHistoryView;
        this.userService = userService;
        this.scanner = scanner;
    }

    public void displayMyCard(int userId) {
        MembershipCard card = cardService.getActiveCardByUserId(userId);
        if (card == null) {
            MembershipCard lostCard = cardService.getLostCardByUserId(userId);
            if (lostCard != null) {
                System.out.println("\nYour lost card (" + lostCard.getCardNo() + ") is disabled.");
                System.out.println("Replacement request is currently PENDING admin approval.");
                return;
            }
            System.out.println("\nYou do not have an active membership card.");
            System.out.print("Would you like to activate one? (Y/N): ");
            String answer = scanner.nextLine().trim();
            if ("Y".equalsIgnoreCase(answer)) {
                promptActivateCard(userId);
            }
            return;
        }

        String createdStr = card.getCreatedAt() != null
                ? card.getCreatedAt().toLocalDateTime().format(DateTimeFormatter.ofPattern("MM-dd-yyyy HH:mm:ss"))
                : "N/A";

        System.out.println("\n----- My Membership Card -----");
        System.out.println("Membership Card no : " + card.getCardNo());
        System.out.println("Balance            : PHP " + (card.getBalance() != null ? String.format("%.2f", card.getBalance()) : "0.00"));
        System.out.println("Status             : " + card.getStatus());
        System.out.println("Created            : " + createdStr);

        System.out.println("\n1. Top Up My Card");
        System.out.println("2. Report Lost Card");
        System.out.println("0. Back");
        int choice = promptForInt("Enter your choice: ");
        switch (choice) {
            case 1 -> topUpHistoryView.promptSubmitTopup(userId);
            case 2 -> promptReportLostCard(userId, card);
            case 0 -> { }
            default -> System.out.println("Invalid option.");
        }
    }

    private void promptReportLostCard(int userId, MembershipCard card) {
        System.out.print("\nAre you sure you want to report card " + card.getCardNo() + " as LOST? (Y/N): ");
        if (!"Y".equalsIgnoreCase(scanner.nextLine().trim())) {
            System.out.println("Report cancelled.");
            return;
        }

        System.out.print("Would you like to replace it with a new card? (Y/N): ");
        if ("Y".equalsIgnoreCase(scanner.nextLine().trim())) {
            if (cardService.reportLostForReplacement(userId)) {
                BigDecimal bal = card.getBalance() != null ? card.getBalance() : BigDecimal.ZERO;
                System.out.println("\nCard " + card.getCardNo() + " has been reported as LOST and is now disabled.");
                System.out.println("Your replacement request is PENDING admin approval.");
                System.out.printf("Your balance (PHP %.2f) will be transferred once approved.%n", bal);
            } else {
                System.out.println("Failed to submit lost card replacement request.");
            }
        } else {
            if (cardService.blockLostCard(userId)) {
                System.out.println("\nCard " + card.getCardNo() + " has been permanently BLOCKED and can no longer be used.");
            } else {
                System.out.println("Failed to block membership card.");
            }
        }
    }

    private void promptActivateCard(int userId) {
        System.out.println("\n----- Activate Membership Card -----");
        System.out.println("A minimum initial top-up of PHP 250.00 is required.");
        System.out.print("Enter initial top-up amount (PHP): ");
        try {
            BigDecimal amount = new BigDecimal(scanner.nextLine().trim());
            if (cardService.activateCardForMember(userId, amount)) {
                System.out.println("Membership card activated successfully!");
            }
        } catch (NumberFormatException e) {
            System.out.println("Invalid amount.");
        }
    }

    public void handleMenu() {
        while (true) {
            clearScreen();
            System.out.println("\n========================================");
            System.out.println("       MEMBERSHIP CARD MANAGEMENT");
            System.out.println("========================================");
            System.out.println("1. View All Membership Card");
            System.out.println("2. Approve Lost Card Replacement");
            System.out.println("3. Search Cards");
            System.out.println("4. Archive Card");
            System.out.println("5. Restore Card");
            System.out.println("6. Delete Card Permanently");
            System.out.println("0. Back");

            int choice = promptForInt("Enter your choice: ");
            switch (choice) {
                case 1 -> displayAllActive();
                case 2 -> promptApproveLostCardReplacement();
                case 3 -> promptSearch();
                case 4 -> promptArchive();
                case 5 -> promptRestore();
                case 6 -> promptDelete();
                case 0 -> { return; }
                default -> System.out.println("Invalid option. Please try again.");
            }
        }
    }

    private void displayAllActive() {
        showActiveTable();
        pressEnterToContinue();
    }

    private void showActiveTable() {
        List<MembershipCard> cards = cardService.getAllActiveCards();
        printTable("----- Active Membership Cards -----", cards, "No active membership cards found.");
    }

    private void promptCreateCard() {
        showMembersTable();
        System.out.println("\n----- Create Membership Card -----");
        int userId = promptForInt("Enter User ID: ");

        if (cardService.createCard(userId)) {
            System.out.println("Membership card created successfully.");
        } else {
            System.out.println("Failed to create membership card.");
        }
        pressEnterToContinue();
    }

    private void promptUpdateStatus() {
        showActiveTable();
        System.out.println("\n----- Update Card Status -----");
        int id = promptForInt("Enter Card ID: ");
        System.out.println();
        System.out.println("  Select New Status:");
        System.out.println("  [1] ACTIVE");
        System.out.println("  [2] LOST");
        System.out.println("  [3] BLOCKED");
        System.out.println("  [4] REPLACED");
        System.out.println();

        int choice = promptForInt("Enter your choice: ");
        String status;
        switch (choice) {
            case 1 -> status = "ACTIVE";
            case 2 -> status = "LOST";
            case 3 -> status = "BLOCKED";
            case 4 -> status = "REPLACED";
            default -> {
                System.out.println("Invalid option.");
                pressEnterToContinue();
                return;
            }
        }

        if (cardService.updateCardStatus(id, status)) {
            System.out.println("Card status updated successfully.");
        } else {
            System.out.println("Failed to update card status.");
        }
        pressEnterToContinue();
    }

    private void promptApproveLostCardReplacement() {
        List<MembershipCard> lostCards = cardService.getLostCards();
        printTable("----- Pending Lost Card Replacements -----", lostCards, "No pending lost card replacements.");
        if (lostCards == null || lostCards.isEmpty()) {
            pressEnterToContinue();
            return;
        }

        int id = promptForInt("Enter Card ID to approve replacement: ");
        System.out.print("Confirm approve replacement and block old card? (Y/N): ");
        if (!"Y".equalsIgnoreCase(scanner.nextLine().trim())) {
            System.out.println("Approval cancelled.");
            pressEnterToContinue();
            return;
        }

        String newCardNo = cardService.approveLostCardReplacement(id);
        if (newCardNo != null) {
            System.out.println("Replacement approved! Old card is now BLOCKED.");
            System.out.println("New Replaced Card No: " + newCardNo + " (status: REPLACED, balance transferred).");
        } else {
            System.out.println("Failed to approve lost card replacement.");
        }
        pressEnterToContinue();
    }

    private void promptSearch() {
        System.out.print("\nEnter search keyword: ");
        String keyword = scanner.nextLine();
        List<MembershipCard> results = cardService.searchCards(keyword);
        printTable("----- Search Results -----", results, "No matching cards found.");
        pressEnterToContinue();
    }

    private void promptArchive() {
        showActiveTable();
        int id = promptForInt("\nEnter Card ID to archive: ");
        System.out.print("Are you sure? (Y/N): ");
        String confirm = scanner.nextLine();
        if ("Y".equalsIgnoreCase(confirm)) {
            if (cardService.archiveCard(id)) {
                System.out.println("Card archived successfully.");
            } else {
                System.out.println("Failed to archive card.");
            }
        } else {
            System.out.println("Archive cancelled.");
        }
        pressEnterToContinue();
    }

    private void promptRestore() {
        List<MembershipCard> archived = cardService.getAllArchivedCards();
        printTable("----- Archived Membership Cards -----", archived, "No archived cards found.");
        if (archived.isEmpty()) return;

        int id = promptForInt("Enter Card ID to restore: ");
        if (cardService.restoreCard(id)) {
            System.out.println("Card restored successfully.");
        } else {
            System.out.println("Failed to restore card.");
        }
        pressEnterToContinue();
    }

    private void promptDelete() {
        showActiveTable();
        int id = promptForInt("\nEnter Card ID to delete permanently: ");
        System.out.print("Are you sure? This cannot be undone. (Y/N): ");
        String confirm = scanner.nextLine();
        if ("Y".equalsIgnoreCase(confirm)) {
            if (cardService.deleteCard(id)) {
                System.out.println("Card deleted permanently.");
            } else {
                System.out.println("Failed to delete card.");
            }
        } else {
            System.out.println("Delete cancelled.");
        }
        pressEnterToContinue();
    }

    private void printTable(String header, List<MembershipCard> cards, String emptyMsg) {
        String border = "+------+------------------+----------------------+--------------+------------+";

        System.out.println("\n" + header);
        System.out.println(border);
        System.out.printf("| %-4s | %-16s | %-20s | %-12s | %-10s |%n",
                "ID", "Card No", "Owner", "Balance", "Status");
        System.out.println(border);

        if (cards == null || cards.isEmpty()) {
            System.out.printf("| %-73s |%n", truncate(emptyMsg, 73));
            System.out.println(border);
            return;
        }

        for (MembershipCard c : cards) {
            System.out.printf("| %-4d | %-16s | %-20s | %-12s | %-10s |%n",
                    c.getId(),
                    truncate(c.getCardNo(), 16),
                    truncate(c.getOwnerName() != null ? c.getOwnerName() : "N/A", 20),
                    c.getBalance() != null ? String.format("%.2f", c.getBalance()) : "0.00",
                    truncate(c.getStatus(), 10));
        }

        System.out.println(border);
    }

    private void showMembersTable() {
        List<User> allMembers = userService.getUsersByRole("MEMBER");
        Set<Integer> activeCardUserIds = new HashSet<>();
        for (MembershipCard card : cardService.getAllActiveCards()) {
            activeCardUserIds.add(card.getUserId());
        }

        List<User> membersWithoutCard = new ArrayList<>();
        if (allMembers != null) {
            for (User u : allMembers) {
                if (!activeCardUserIds.contains(u.getId())) {
                    membersWithoutCard.add(u);
                }
            }
        }

        String border = "+-------+---------------------------+-------------------+---------------------------+";

        System.out.println("\n----- Members Without Active Card -----");
        System.out.println(border);
        System.out.printf("| %-5s | %-25s | %-17s | %-25s |%n",
                "ID", "Name", "Username", "Email");
        System.out.println(border);

        if (membersWithoutCard.isEmpty()) {
            System.out.printf("| %-81s |%n", truncate("All members already have an active card.", 81));
            System.out.println(border);
            return;
        }

        for (User u : membersWithoutCard) {
            System.out.printf("| %-5d | %-25s | %-17s | %-25s |%n",
                    u.getId(),
                    truncate(u.getFullName(), 25),
                    truncate(u.getUsername(), 17),
                    truncate(u.getEmail(), 25));
        }

        System.out.println(border);
    }

    private String truncate(String text, int maxLength) {
        if (text == null) return "";
        if (text.length() <= maxLength) return text;
        if (maxLength <= 3) return text.substring(0, maxLength);
        return text.substring(0, maxLength - 3) + "...";
    }

    private int promptForInt(String prompt) {
        while (true) {
            System.out.print(prompt);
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
