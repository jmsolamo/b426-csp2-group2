package com.joysistvi.prestigecliapp.view;

import com.joysistvi.prestigecliapp.model.ClassParticipant;
import com.joysistvi.prestigecliapp.service.ClassParticipantService;

import java.util.List;
import java.util.Scanner;

public class ClassParticipantView {

    private final ClassParticipantService cpService;
    private final Scanner scanner;

    public ClassParticipantView(ClassParticipantService cpService, Scanner scanner) {
        this.cpService = cpService;
        this.scanner = scanner;
    }

    public void handleMenu() {
        while (true) {
            clearScreen();
            System.out.println("\n========================================");
            System.out.println("      CLASS PARTICIPANTS MANAGEMENT");
            System.out.println("========================================");
            System.out.println();
            System.out.println("  [1] View All Active Class Participants");
            System.out.println("  [2] Add Class Participant");
            System.out.println("  [3] Update Participant Status");
            System.out.println("  [4] Search Participants");
            System.out.println("  [5] Archive Class Participant");
            System.out.println("  [6] Restore Class Participant");
            System.out.println("  [7] Delete Class Participant");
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
        printTable("----- Active Class Participants -----",
                cpService.findAllActive(),
                "No active class participants found.");
    }

    private void promptAdd() {
        int userId = promptForInt("Enter user ID: ");
        int fitnessClassId = promptForInt("Enter fitness class ID: ");

        System.out.print("Enter participant status (PENDING/CONFIRMED/CANCELLED): ");
        String status = scanner.nextLine().trim().toUpperCase();

        ClassParticipant classParticipant = new ClassParticipant(
                userId,
                fitnessClassId,
                status
        );

        if (cpService.save(classParticipant)) {
            System.out.println("Class participant added successfully!");
        } else {
            System.out.println("Failed to add class participant.");
        }
    }

    private void promptUpdateStatus() {
        displayAllActive();

        int id = promptForInt("Enter class participant ID: ");

        System.out.print("Enter new participant status (PENDING/CONFIRMED/CANCELLED): ");
        String status = scanner.nextLine().trim().toUpperCase();

        if (cpService.updateStatus(id, status)) {
            System.out.println("Participant status updated successfully!");
        } else {
            System.out.println("Failed to update participant status.");
        }
    }

    private void promptSearch() {
        System.out.print("Enter keyword: ");
        String keyword = scanner.nextLine();

        printTable("----- Search Results -----",
                cpService.search(keyword),
                "No matching class participants found.");
    }

    private void promptArchive() {
        displayAllActive();

        int id = promptForInt("Enter class participant ID to archive: ");

        System.out.print("Confirm archive ID " + id + "? (Y/N): ");

        if (!"Y".equalsIgnoreCase(scanner.nextLine().trim())) {
            System.out.println("Archive cancelled.");
            return;
        }

        if (cpService.archiveById(id)) {
            System.out.println("Class participant archived.");
        } else {
            System.out.println("Failed to archive class participant.");
        }
    }

    private void promptRestore() {
        List<ClassParticipant> archived = cpService.findAllArchived();

        printTable("----- Archived Class Participants -----",
                archived,
                "No archived class participants found.");

        if (archived.isEmpty()) {
            return;
        }

        int id = promptForInt("Enter class participant ID to restore: ");

        if (cpService.restoreById(id)) {
            System.out.println("Class participant restored.");
        } else {
            System.out.println("Failed to restore class participant.");
        }
    }

    private void promptDelete() {
        displayAllActive();

        int id = promptForInt("Enter class participant ID to delete: ");

        System.out.print("Are you sure? This cannot be undone. (Y/N): ");

        if (!"Y".equalsIgnoreCase(scanner.nextLine().trim())) {
            System.out.println("Delete cancelled.");
            return;
        }

        if (cpService.deleteById(id)) {
            System.out.println("Class participant deleted.");
        } else {
            System.out.println("Failed to delete class participant.");
        }
    }

    private void printTable(String header, List<ClassParticipant> list, String emptyMsg) {
        System.out.println("\n" + header);

        if (list == null || list.isEmpty()) {
            System.out.println(emptyMsg);
            return;
        }

        System.out.printf("%-5s | %-20s | %-20s | %-22s | %-15s%n",
                "ID", "Member", "Class", "Enrollment Date", "Status");

        System.out.println("-".repeat(95));

        for (ClassParticipant cp : list) {
            System.out.printf("%-5d | %-20s | %-20s | %-22s | %-15s%n",
                    cp.getId(),
                    cp.getMemberName() != null ? cp.getMemberName() : "User #" + cp.getUserId(),
                    cp.getClassName() != null ? cp.getClassName() : "Class #" + cp.getFitnessClassId(),
                    cp.getEnrollmentDate(),
                    cp.getStatus());
        }

        System.out.println("-".repeat(95));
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
