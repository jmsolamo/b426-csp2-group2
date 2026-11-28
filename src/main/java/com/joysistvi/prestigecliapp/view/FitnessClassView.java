package com.joysistvi.prestigecliapp.view;

import com.joysistvi.prestigecliapp.model.FitnessClass;
import com.joysistvi.prestigecliapp.service.FitnessClassService;

import java.math.BigDecimal;
import java.sql.Date;
import java.sql.Time;
import java.util.List;
import java.util.Scanner;

public class FitnessClassView {

    private final FitnessClassService classService;
    private final Scanner scanner;

    public FitnessClassView(FitnessClassService classService, Scanner scanner) {
        this.classService = classService;
        this.scanner = scanner;
    }

    public void showActiveClasses() {
        List<FitnessClass> classes = classService.getAllActiveClasses();
        printTable("----- Available Fitness Classes -----", classes, "No fitness classes available.");
    }

    public void handleMenu() {
        while (true) {
            clearScreen();
            System.out.println("\n========================================");
            System.out.println("        FITNESS CLASS MANAGEMENT");
            System.out.println("========================================");
            System.out.println("1. View All Active Classes");
            System.out.println("2. Create Class");
            System.out.println("3. Update Class");
            System.out.println("4. Search Classes");
            System.out.println("5. Archive Class");
            System.out.println("6. Restore Class");
            System.out.println("7. Delete Class Permanently");
            System.out.println("0. Back");

            int choice = promptForInt("Enter your choice: ");
            switch (choice) {
                case 1 -> displayAllActive();
                case 2 -> promptCreateClass();
                case 3 -> promptUpdateClass();
                case 4 -> promptSearch();
                case 5 -> promptArchive();
                case 6 -> promptRestore();
                case 7 -> promptDelete();
                case 0 -> { return; }
                default -> System.out.println("Invalid option. Please try again.");
            }
        }
    }

    public void displayAllActive() {
        List<FitnessClass> classes = classService.getAllActiveClasses();
        printTable("----- Active Fitness Classes -----", classes, "No active fitness classes found.");
        pressEnterToContinue();
    }

    private void promptCreateClass() {
        System.out.println("\n----- Create Fitness Class -----");
        int instructorId = promptForInt("Enter Instructor ID: ");
        System.out.print("Enter Class Name: ");
        String name = scanner.nextLine();
        System.out.print("Enter Category: ");
        String category = scanner.nextLine();
        System.out.print("Enter Description: ");
        String description = scanner.nextLine();
        int duration = promptForInt("Enter Duration (minutes): ");
        BigDecimal fee = promptForDecimal("Enter Class Fee: ");
        int capacity = promptForInt("Enter Capacity: ");
        System.out.print("Enter Schedule Date (YYYY-MM-DD): ");
        String dateStr = scanner.nextLine();
        System.out.print("Enter Start Time (HH:MM): ");
        String startStr = scanner.nextLine();
        System.out.print("Enter End Time (HH:MM): ");
        String endStr = scanner.nextLine();

        try {
            Date scheduleDate = Date.valueOf(dateStr.trim());
            Time startTime = Time.valueOf(startStr.trim() + ":00");
            Time endTime = Time.valueOf(endStr.trim() + ":00");

            if (classService.createClass(instructorId, name, category, description,
                    duration, fee, capacity, scheduleDate, startTime, endTime)) {
                System.out.println("Fitness class created successfully.");
            } else {
                System.out.println("Failed to create fitness class.");
            }
        } catch (IllegalArgumentException e) {
            System.out.println("Invalid date or time format.");
        }
        pressEnterToContinue();
    }

    private void promptUpdateClass() {
        System.out.println("\n----- Update Fitness Class -----");
        int id = promptForInt("Enter Class ID to update: ");

        FitnessClass existing = classService.getClassById(id);
        if (existing == null) {
            System.out.println("Class not found.");
            pressEnterToContinue();
            return;
        }

        int instructorId = promptForInt("Instructor ID [" + existing.getInstructorId() + "]: ");
        if (instructorId <= 0) instructorId = existing.getInstructorId();

        System.out.print("Class Name [" + existing.getClassName() + "]: ");
        String name = scanner.nextLine();
        if (name.trim().isEmpty()) name = existing.getClassName();

        System.out.print("Category [" + existing.getCategory() + "]: ");
        String category = scanner.nextLine();
        if (category.trim().isEmpty()) category = existing.getCategory();

        System.out.print("Description [" + existing.getDescription() + "]: ");
        String desc = scanner.nextLine();
        if (desc.trim().isEmpty()) desc = existing.getDescription();

        int duration = promptForInt("Duration [" + existing.getDurationMinutes() + "]: ");
        if (duration <= 0) duration = existing.getDurationMinutes();

        BigDecimal fee = promptForDecimal("Class Fee [" + existing.getClassFee() + "]: ");
        int capacity = promptForInt("Capacity [" + existing.getCapacity() + "]: ");
        if (capacity <= 0) capacity = existing.getCapacity();

        System.out.print("Status [" + existing.getStatus() + "] (UPCOMING/ONGOING/COMPLETED/CANCELLED): ");
        String status = scanner.nextLine();
        if (status.trim().isEmpty()) status = existing.getStatus();

        if (classService.updateClass(id, instructorId, name, category, desc,
                duration, fee, capacity, existing.getScheduleDate(),
                existing.getStartTime(), existing.getEndTime(), status)) {
            System.out.println("Fitness class updated successfully.");
        } else {
            System.out.println("Failed to update fitness class.");
        }
        pressEnterToContinue();
    }

    private void promptSearch() {
        System.out.print("\nEnter search keyword: ");
        String keyword = scanner.nextLine();
        List<FitnessClass> results = classService.searchClasses(keyword);
        printTable("----- Search Results -----", results, "No matching classes found.");
        pressEnterToContinue();
    }

    private void promptArchive() {
        int id = promptForInt("\nEnter Class ID to archive: ");
        System.out.print("Are you sure? (Y/N): ");
        String confirm = scanner.nextLine();
        if ("Y".equalsIgnoreCase(confirm)) {
            if (classService.archiveClass(id)) {
                System.out.println("Class archived successfully.");
            } else {
                System.out.println("Failed to archive class.");
            }
        } else {
            System.out.println("Archive cancelled.");
        }
        pressEnterToContinue();
    }

    private void promptRestore() {
        List<FitnessClass> archived = classService.getAllArchivedClasses();
        printTable("----- Archived Fitness Classes -----", archived, "No archived classes found.");
        if (archived.isEmpty()) return;

        int id = promptForInt("Enter Class ID to restore: ");
        if (classService.restoreClass(id)) {
            System.out.println("Class restored successfully.");
        } else {
            System.out.println("Failed to restore class.");
        }
        pressEnterToContinue();
    }

    private void promptDelete() {
        int id = promptForInt("\nEnter Class ID to delete permanently: ");
        System.out.print("Are you sure? This cannot be undone. (Y/N): ");
        String confirm = scanner.nextLine();
        if ("Y".equalsIgnoreCase(confirm)) {
            if (classService.deleteClass(id)) {
                System.out.println("Class deleted permanently.");
            } else {
                System.out.println("Failed to delete class.");
            }
        } else {
            System.out.println("Delete cancelled.");
        }
        pressEnterToContinue();
    }

    private void printTable(String header, List<FitnessClass> classes, String emptyMsg) {
        System.out.println("\n" + header);
        if (classes == null || classes.isEmpty()) {
            System.out.println(emptyMsg);
            return;
        }
        System.out.printf("%-4s %-20s %-14s %-16s %-6s %-10s %-6s %-12s %-10s%n",
                "ID", "Class Name", "Category", "Instructor", "Mins", "Fee", "Cap", "Date", "Status");
        System.out.println("-".repeat(105));
        for (FitnessClass fc : classes) {
            System.out.printf("%-4d %-20s %-14s %-16s %-6d %-10s %-6d %-12s %-10s%n",
                    fc.getId(),
                    fc.getClassName(),
                    fc.getCategory(),
                    fc.getInstructorName() != null ? fc.getInstructorName() : "N/A",
                    fc.getDurationMinutes(),
                    fc.getClassFee() != null ? String.format("%.2f", fc.getClassFee()) : "0.00",
                    fc.getCapacity(),
                    fc.getScheduleDate() != null ? fc.getScheduleDate().toString() : "N/A",
                    fc.getStatus());
        }
        System.out.println("-".repeat(105));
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

    private BigDecimal promptForDecimal(String prompt) {
        while (true) {
            System.out.print(prompt);
            try {
                return new BigDecimal(scanner.nextLine().trim());
            } catch (NumberFormatException e) {
                System.out.println("Invalid amount. Try again.");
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
