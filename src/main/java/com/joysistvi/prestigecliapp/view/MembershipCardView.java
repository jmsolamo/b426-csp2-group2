package com.joysistvi.prestigecliapp.view;

import com.joysistvi.prestigecliapp.model.MembershipCard;
import com.joysistvi.prestigecliapp.service.MembershipCardService;

import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

public class MembershipCardView {

    private final MembershipCardService cardService;
    private final Scanner scanner;

    public MembershipCardView(MembershipCardService cardService, Scanner scanner) {
        this.cardService = cardService;
        this.scanner = scanner;
    }

    public void displayMyCard(int userId) {
        MembershipCard card = cardService.getActiveCardByUserId(userId);
        if (card == null) {
            System.out.println("\nYou do not have an active membership card.");
            return;
        }

        System.out.println("\n----- My Membership Card -----");
        System.out.println("Card ID    : " + card.getId());
        System.out.println("Card No    : " + card.getCardNo());
        System.out.println("Owner      : " + (card.getOwnerName() != null ? card.getOwnerName() : "N/A"));
        System.out.println("Balance    : PHP " + (card.getBalance() != null ? String.format("%.2f", card.getBalance()) : "0.00"));
        System.out.println("Status     : " + card.getStatus());
        System.out.println("Created    : " + card.getCreatedAt());
    }

    public void handleMenu() {
        while (true) {
            clearScreen();
            System.out.println("\n========================================");
            System.out.println("       MEMBERSHIP CARD MANAGEMENT");
            System.out.println("========================================");
            System.out.println("1. View All Active Cards");
            System.out.println("2. Create Card");
            System.out.println("3. Update Card Status");
            System.out.println("4. Search Cards");
            System.out.println("5. Archive Card");
            System.out.println("6. Restore Card");
            System.out.println("7. Delete Card Permanently");
            System.out.println("0. Back");

            int choice = promptForInt("Enter your choice: ");
            switch (choice) {
                case 1 -> displayAllActive();
                case 2 -> promptCreateCard();
                case 3 -> promptUpdateStatus();
                case 4 -> promptSearch();
                case 5 -> promptArchive();
                case 6 -> promptRestore();
                case 7 -> promptDelete();
                case 0 -> { return; }
                default -> System.out.println("Invalid option. Please try again.");
            }
        }
    }

    private void displayAllActive() {
        List<MembershipCard> cards = cardService.getAllActiveCards();
        printTable("----- Active Membership Cards -----", cards, "No active membership cards found.");
        pressEnterToContinue();
    }

    private void promptCreateCard() {
        System.out.println("\n----- Create Membership Card -----");
        int userId = promptForInt("Enter User ID: ");
        System.out.print("Enter Card Number: ");
        String cardNo = scanner.nextLine();

        if (cardService.createCard(userId, cardNo)) {
            System.out.println("Membership card created successfully.");
        } else {
            System.out.println("Failed to create membership card.");
        }
        pressEnterToContinue();
    }

    private void promptUpdateStatus() {
        System.out.println("\n----- Update Card Status -----");
        int id = promptForInt("Enter Card ID: ");
        System.out.print("Enter New Status (ACTIVE / LOST / BLOCKED / REPLACED): ");
        String status = scanner.nextLine();

        if (cardService.updateCardStatus(id, status)) {
            System.out.println("Card status updated successfully.");
        } else {
            System.out.println("Failed to update card status.");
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
        System.out.println("\n" + header);
        if (cards == null || cards.isEmpty()) {
            System.out.println(emptyMsg);
            return;
        }
        System.out.printf("%-4s %-16s %-20s %-12s %-10s%n", "ID", "Card No", "Owner", "Balance", "Status");
        System.out.println("-".repeat(65));
        for (MembershipCard c : cards) {
            System.out.printf("%-4d %-16s %-20s %-12s %-10s%n",
                    c.getId(),
                    c.getCardNo(),
                    c.getOwnerName() != null ? c.getOwnerName() : "N/A",
                    c.getBalance() != null ? String.format("%.2f", c.getBalance()) : "0.00",
                    c.getStatus());
        }
        System.out.println("-".repeat(65));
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
