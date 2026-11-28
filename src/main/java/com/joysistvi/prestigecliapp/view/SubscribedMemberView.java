package com.joysistvi.prestigecliapp.view;

import com.joysistvi.prestigecliapp.model.SubscribedMember;
import com.joysistvi.prestigecliapp.service.SubscribedMemberService;

import java.sql.Date;
import java.util.List;
import java.util.Scanner;

public class SubscribedMemberView {

    private final SubscribedMemberService smService;
    private final Scanner scanner;

    public SubscribedMemberView(SubscribedMemberService smService, Scanner scanner) {
        this.smService = smService;
        this.scanner = scanner;
    }

    public void handleMenu() {
        while (true) {
            clearScreen();
            System.out.println("\n========================================");
            System.out.println("     SUBSCRIBED MEMBERS MANAGEMENT");
            System.out.println("========================================");
            System.out.println();
            System.out.println("  [1] View All Active Subscribed Members");
            System.out.println("  [2] Add Subscribed Member");
            System.out.println("  [3] Update Subscription Status");
            System.out.println("  [4] Search Subscribed Members");
            System.out.println("  [5] Archive Subscribed Member");
            System.out.println("  [6] Restore Subscribed Member");
            System.out.println("  [7] Delete Subscribed Member");
            System.out.println();
            System.out.println("  [0] Back");
            System.out.println();
            System.out.println("----------------------------------------");

            int choice = promptForInt("Enter your choice: ");

            switch (choice) {
                case 1 -> displayAllActive();
                case 2 -> promptAdd();
                case 3 -> promptUpdateStatus();
                case 4 -> promptSearch();
                case 5 -> promptArchive();
                case 6 -> promptRestore();
                case 7 -> promptDelete();
                case 0 -> {
                    return;
                }
                default -> System.out.println("Invalid option.");
            }

            pressEnterToContinue();
        }
    }

    public void displayAllActive() {
        printTable("----- Active Subscribed Members -----",
                smService.findAllActive(),
                "No active subscribed members found.");
    }

    private void promptAdd() {
        int userId = promptForInt("Enter user ID: ");
        int membershipPlanId = promptForInt("Enter membership plan ID: ");

        System.out.print("Enter start date (YYYY-MM-DD): ");
        Date startDate = promptForDate();

        System.out.print("Enter expiration date (YYYY-MM-DD): ");
        Date expirationDate = promptForDate();

        System.out.print("Enter subscription status (PENDING/ACTIVE/EXPIRED/CANCELLED): ");
        String status = scanner.nextLine().trim().toUpperCase();

        SubscribedMember subscribedMember = new SubscribedMember(
                userId,
                membershipPlanId,
                startDate,
                expirationDate,
                status
        );

        if (smService.save(subscribedMember)) {
            System.out.println("Subscribed member added successfully!");
        } else {
            System.out.println("Failed to add subscribed member.");
        }
    }

    private void promptUpdateStatus() {
        displayAllActive();

        int id = promptForInt("Enter subscribed member ID: ");

        System.out.print("Enter new subscription status (PENDING/ACTIVE/EXPIRED/CANCELLED): ");
        String status = scanner.nextLine().trim().toUpperCase();

        if (smService.updateStatus(id, status)) {
            System.out.println("Subscription status updated successfully!");
        } else {
            System.out.println("Failed to update subscription status.");
        }
    }

    private void promptSearch() {
        System.out.print("Enter keyword: ");
        String keyword = scanner.nextLine();

        printTable("----- Search Results -----",
                smService.search(keyword),
                "No matching subscribed members found.");
    }

    private void promptArchive() {
        displayAllActive();

        int id = promptForInt("Enter subscribed member ID to archive: ");

        System.out.print("Confirm archive ID " + id + "? (Y/N): ");

        if (!"Y".equalsIgnoreCase(scanner.nextLine().trim())) {
            System.out.println("Archive cancelled.");
            return;
        }

        if (smService.archiveById(id)) {
            System.out.println("Subscribed member archived.");
        } else {
            System.out.println("Failed to archive subscribed member.");
        }
    }

    private void promptRestore() {
        List<SubscribedMember> archived = smService.findAllArchived();

        printTable("----- Archived Subscribed Members -----",
                archived,
                "No archived subscribed members found.");

        if (archived.isEmpty()) {
            return;
        }

        int id = promptForInt("Enter subscribed member ID to restore: ");

        if (smService.restoreById(id)) {
            System.out.println("Subscribed member restored.");
        } else {
            System.out.println("Failed to restore subscribed member.");
        }
    }

    private void promptDelete() {
        displayAllActive();

        int id = promptForInt("Enter subscribed member ID to delete: ");

        System.out.print("Are you sure? This cannot be undone. (Y/N): ");

        if (!"Y".equalsIgnoreCase(scanner.nextLine().trim())) {
            System.out.println("Delete cancelled.");
            return;
        }

        if (smService.deleteById(id)) {
            System.out.println("Subscribed member deleted.");
        } else {
            System.out.println("Failed to delete subscribed member.");
        }
    }

    private void printTable(String header, List<SubscribedMember> list, String emptyMsg) {
        System.out.println("\n" + header);

        if (list == null || list.isEmpty()) {
            System.out.println(emptyMsg);
            return;
        }

        System.out.printf("%-5s | %-20s | %-20s | %-12s | %-12s | %-12s%n",
                "ID", "Member", "Plan", "Start Date", "Expiration", "Status");

        System.out.println("-".repeat(95));

        for (SubscribedMember member : list) {
            System.out.printf("%-5d | %-20s | %-20s | %-12s | %-12s | %-12s%n",
                    member.getId(),
                    member.getMemberName() != null ? member.getMemberName() : "User #" + member.getUserId(),
                    member.getPlanName() != null ? member.getPlanName() : "Plan #" + member.getMembershipPlanId(),
                    member.getStartDate(),
                    member.getExpirationDate(),
                    member.getStatus());
        }

        System.out.println("-".repeat(95));
    }

    private Date promptForDate() {
        while (true) {
            try {
                return Date.valueOf(scanner.nextLine().trim());
            } catch (IllegalArgumentException e) {
                System.out.print("Invalid date. Enter YYYY-MM-DD: ");
            }
        }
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
