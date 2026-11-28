package com.joysistvi.prestigecliapp.view;

import com.joysistvi.prestigecliapp.model.MembershipPlan;
import com.joysistvi.prestigecliapp.service.MembershipPlanService;

import java.math.BigDecimal;
import java.util.List;
import java.util.Scanner;

public class MembershipPlanView {

    private final MembershipPlanService planService;
    private final Scanner scanner;

    public MembershipPlanView(MembershipPlanService planService, Scanner scanner) {
        this.planService = planService;
        this.scanner = scanner;
    }

    public void showActivePlans() {
        List<MembershipPlan> plans = planService.getAllActivePlans();
        printTable("----- Available Membership Plans -----", plans, "No membership plans available.");
    }

    public void handleMenu() {
        while (true) {
            clearScreen();
            System.out.println("\n========================================");
            System.out.println("       MEMBERSHIP PLAN MANAGEMENT");
            System.out.println("========================================");
            System.out.println("1. View All Active Plans");
            System.out.println("2. Create Plan");
            System.out.println("3. Update Plan");
            System.out.println("4. Search Plans");
            System.out.println("5. Archive Plan");
            System.out.println("6. Restore Plan");
            System.out.println("7. Delete Plan Permanently");
            System.out.println("0. Back");

            int choice = promptForInt("Enter your choice: ");
            switch (choice) {
                case 1 -> displayAllActive();
                case 2 -> promptCreatePlan();
                case 3 -> promptUpdatePlan();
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
        List<MembershipPlan> plans = planService.getAllActivePlans();
        printTable("----- Active Membership Plans -----", plans, "No active membership plans found.");
        pressEnterToContinue();
    }

    private void promptCreatePlan() {
        System.out.println("\n----- Create Membership Plan -----");
        System.out.print("Enter Plan Name: ");
        String name = scanner.nextLine();
        System.out.print("Enter Description: ");
        String description = scanner.nextLine();
        int duration = promptForInt("Enter Duration (days): ");
        BigDecimal price = promptForDecimal("Enter Price: ");

        if (planService.createPlan(name, description, duration, price)) {
            System.out.println("Membership plan created successfully.");
        } else {
            System.out.println("Failed to create membership plan.");
        }
        pressEnterToContinue();
    }

    private void promptUpdatePlan() {
        System.out.println("\n----- Update Membership Plan -----");
        int id = promptForInt("Enter Plan ID to update: ");

        MembershipPlan existing = planService.getPlanById(id);
        if (existing == null) {
            System.out.println("Plan not found.");
            pressEnterToContinue();
            return;
        }

        System.out.print("Plan Name [" + existing.getPlanName() + "]: ");
        String name = scanner.nextLine();
        if (name.trim().isEmpty()) name = existing.getPlanName();

        System.out.print("Description [" + existing.getDescription() + "]: ");
        String desc = scanner.nextLine();
        if (desc.trim().isEmpty()) desc = existing.getDescription();

        System.out.print("Duration in days [" + existing.getDuration() + "]: ");
        String durStr = scanner.nextLine();
        int duration = durStr.trim().isEmpty() ? existing.getDuration() : Integer.parseInt(durStr.trim());

        System.out.print("Price [" + existing.getPrice() + "]: ");
        String priceStr = scanner.nextLine();
        BigDecimal price = priceStr.trim().isEmpty() ? existing.getPrice() : new BigDecimal(priceStr.trim());

        if (planService.updatePlan(id, name, desc, duration, price)) {
            System.out.println("Membership plan updated successfully.");
        } else {
            System.out.println("Failed to update membership plan.");
        }
        pressEnterToContinue();
    }

    private void promptSearch() {
        System.out.print("\nEnter search keyword: ");
        String keyword = scanner.nextLine();
        List<MembershipPlan> results = planService.searchPlans(keyword);
        printTable("----- Search Results -----", results, "No matching plans found.");
        pressEnterToContinue();
    }

    private void promptArchive() {
        int id = promptForInt("\nEnter Plan ID to archive: ");
        System.out.print("Are you sure? (Y/N): ");
        String confirm = scanner.nextLine();
        if ("Y".equalsIgnoreCase(confirm)) {
            if (planService.archivePlan(id)) {
                System.out.println("Plan archived successfully.");
            } else {
                System.out.println("Failed to archive plan.");
            }
        } else {
            System.out.println("Archive cancelled.");
        }
        pressEnterToContinue();
    }

    private void promptRestore() {
        List<MembershipPlan> archived = planService.getAllArchivedPlans();
        printTable("----- Archived Membership Plans -----", archived, "No archived plans found.");
        if (archived.isEmpty()) return;

        int id = promptForInt("Enter Plan ID to restore: ");
        if (planService.restorePlan(id)) {
            System.out.println("Plan restored successfully.");
        } else {
            System.out.println("Failed to restore plan.");
        }
        pressEnterToContinue();
    }

    private void promptDelete() {
        int id = promptForInt("\nEnter Plan ID to delete permanently: ");
        System.out.print("Are you sure? This cannot be undone. (Y/N): ");
        String confirm = scanner.nextLine();
        if ("Y".equalsIgnoreCase(confirm)) {
            if (planService.deletePlan(id)) {
                System.out.println("Plan deleted permanently.");
            } else {
                System.out.println("Failed to delete plan.");
            }
        } else {
            System.out.println("Delete cancelled.");
        }
        pressEnterToContinue();
    }

    private void printTable(String header, List<MembershipPlan> plans, String emptyMsg) {
        System.out.println("\n" + header);
        if (plans == null || plans.isEmpty()) {
            System.out.println(emptyMsg);
            return;
        }
        System.out.printf("%-4s %-25s %-12s %-10s%n", "ID", "Plan Name", "Duration", "Price");
        System.out.println("-".repeat(55));
        for (MembershipPlan p : plans) {
            System.out.printf("%-4d %-25s %-12s %-10s%n",
                    p.getId(),
                    p.getPlanName(),
                    p.getDuration() + " days",
                    p.getPrice() != null ? String.format("%.2f", p.getPrice()) : "0.00");
        }
        System.out.println("-".repeat(55));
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
