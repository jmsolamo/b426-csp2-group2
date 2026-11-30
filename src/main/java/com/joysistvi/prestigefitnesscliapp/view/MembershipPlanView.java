package com.joysistvi.prestigefitnesscliapp.view;

import com.joysistvi.prestigefitnesscliapp.model.MembershipCard;
import com.joysistvi.prestigefitnesscliapp.model.MembershipPlan;
import com.joysistvi.prestigefitnesscliapp.model.PurchaseHistory;
import com.joysistvi.prestigefitnesscliapp.model.User;
import com.joysistvi.prestigefitnesscliapp.service.MembershipCardService;
import com.joysistvi.prestigefitnesscliapp.service.MembershipPlanService;
import com.joysistvi.prestigefitnesscliapp.service.PurchaseHistoryService;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

public class MembershipPlanView {

    private final MembershipPlanService planService;
    private final PurchaseHistoryService purchaseHistoryService;
    private final MembershipCardService membershipCardService;
    private final Scanner scanner;

    public MembershipPlanView(MembershipPlanService planService, PurchaseHistoryService purchaseHistoryService,
                              MembershipCardService membershipCardService, Scanner scanner) {
        this.planService = planService;
        this.purchaseHistoryService = purchaseHistoryService;
        this.membershipCardService = membershipCardService;
        this.scanner = scanner;
    }

    public void handleMemberMenu(User member, SubscribedMemberView subscribedMemberView) {
        while (true) {
            clearScreen();
            System.out.println("\n========================================");
            System.out.println("            MEMBERSHIP PLAN");
            System.out.println("========================================");
            System.out.println();
            System.out.println("  [1] My Membership Plan");
            System.out.println("  [2] Browse Membership Plan");
            System.out.println("  [3] Buy Membership Plan");
            System.out.println();
            System.out.println("  [0] Back");
            System.out.println();
            System.out.println("----------------------------------------");

            int choice = promptForInt("Enter your choice: ");
            switch (choice) {
                case 1 -> {
                    subscribedMemberView.displayMySubscriptions(member.getId());
                    pressEnterToContinue();
                }
                case 2 -> handleBrowsePlans();
                case 3 -> {
                    promptSubscribe(member);
                    pressEnterToContinue();
                }
                case 0 -> { return; }
                default -> {
                    System.out.println("Invalid option.");
                    pressEnterToContinue();
                }
            }
        }
    }

    public void promptSubscribe(User member) {
        if (purchaseHistoryService.hasActiveSubscription(member.getId())) {
            System.out.println("\nYou already have an active membership plan.");
            System.out.println("Please use your current membership plan until it expires before buying a new one.");
            return;
        }

        System.out.println("\n============================================================");
        System.out.println("                 MEMBERSHIP TERMS & CONDITIONS");
        System.out.println("============================================================");
        System.out.println();
        System.out.println("  1. PAYMENT");
        System.out.println("     Full payment is required before a membership plan");
        System.out.println("     can be activated. Payment will be deducted directly");
        System.out.println("     from the member's card wallet.");
        System.out.println();
        System.out.println("  2. MEMBERSHIP VALIDITY");
        System.out.println("     Membership validity starts upon successful payment");
        System.out.println("     and activation. The membership remains valid for");
        System.out.println("     the duration of the selected plan.");
        System.out.println();
        System.out.println("  3. NO CANCELLATION");
        System.out.println("     Once a membership plan has been successfully");
        System.out.println("     purchased and activated, it cannot be cancelled");
        System.out.println("     before its expiration date.");
        System.out.println();
        System.out.println("  4. NO REFUNDS");
        System.out.println("     All confirmed membership purchases are non-refundable,");
        System.out.println("     including unused membership days or services.");
        System.out.println();
        System.out.println("  5. NON-TRANSFERABLE");
        System.out.println("     Membership plans are strictly non-transferable and");
        System.out.println("     can only be used by the registered member.");
        System.out.println();
        System.out.println("  6. MEMBERSHIP EXPIRATION");
        System.out.println("     Expired memberships cannot be used to access");
        System.out.println("     membership-exclusive services and classes.");
        System.out.println();
        System.out.println("  7. PLAN RENEWAL");
        System.out.println("     Members may purchase a new membership plan upon");
        System.out.println("     expiration or when eligible for renewal.");
        System.out.println();
        System.out.println("  8. POLICY COMPLIANCE");
        System.out.println("     Members must follow PRESTIGE gym rules, regulations,");
        System.out.println("     and facility guidelines at all times.");
        System.out.println();
        System.out.println("============================================================");
        System.out.print("Do you agree and wish to proceed? (Y/N): ");
        if (!"Y".equalsIgnoreCase(scanner.nextLine().trim())) {
            System.out.println("Subscription cancelled.");
            return;
        }

        showActivePlans();
        int planId = promptForInt("\nEnter Membership Plan ID to subscribe (0 to cancel): ");
        if (planId > 0) {
            if (purchaseHistoryService.subscribeToPlan(member.getId(), planId)) {
                System.out.println("\nSuccessfully subscribed and payment deducted!");
                printMembershipPlanReceipt(member, planId);
            }
        } else {
            System.out.println("Subscription cancelled.");
        }
    }

    private void printMembershipPlanReceipt(User member, int planId) {
        MembershipPlan plan = planService.getPlanById(planId);
        MembershipCard card = membershipCardService.getActiveCardByUserId(member.getId());
        DateTimeFormatter dateFmt = DateTimeFormatter.ofPattern("MM-dd-yyyy");
        DateTimeFormatter timeFmt = DateTimeFormatter.ofPattern("HH:mm:ss");
        String refNo = "N/A";
        String txDate = "N/A";
        String txTime = "N/A";
        double amountPaid = plan != null && plan.getPrice() != null ? plan.getPrice().doubleValue() : 0.0;

        if (card != null) {
            List<PurchaseHistory> history = purchaseHistoryService.findByMembershipCardId(card.getId());
            if (history != null && !history.isEmpty()) {
                PurchaseHistory latest = history.get(0);
                refNo = latest.getPurchaseReference();
                if (latest.getPurchaseDate() != null) {
                    var ldt = latest.getPurchaseDate().toLocalDateTime();
                    txDate = ldt.format(dateFmt);
                    txTime = ldt.format(timeFmt);
                }
                amountPaid = latest.getAmount();
            }
        }

        LocalDate startDate = LocalDate.now();
        LocalDate expirationDate = plan != null ? startDate.plusDays(plan.getDuration()) : startDate;

        System.out.println("\n=============================================");
        System.out.println("  PRESTIGE MEMBERSHIP PLAN OFFICIAL RECEIPT");
        System.out.println("=============================================");
        System.out.printf("  Reference No        : %s%n", refNo);
        System.out.printf("  Name                : %s%n", member.getFullName());
        if (card != null) {
            System.out.printf("  Membership Card no. : %s%n", card.getCardNo());
        }
        if (plan != null) {
            System.out.printf("  Membership Plan     : %s%n", plan.getPlanName());
            System.out.printf("  Duration            : %d days%n", plan.getDuration());
            System.out.printf("  Start Date          : %s%n", startDate.format(dateFmt));
            System.out.printf("  Expiration Date     : %s%n", expirationDate.format(dateFmt));
        }
        System.out.println("---------------------------------------------");
        System.out.printf("  Amount Paid         : PHP %.2f%n", amountPaid);
        if (card != null && card.getBalance() != null) {
            System.out.printf("  Remaining Balance   : PHP %.2f%n", card.getBalance());
        }
        System.out.printf("  Date                : %s%n", txDate);
        System.out.printf("  Time                : %s%n", txTime);
        System.out.println("=============================================");
    }

    public void showActivePlans() {
        List<MembershipPlan> plans = planService.getAllActivePlans();
        printTable("----- Available Membership Plans -----", plans, "No membership plans available.");
    }

    private void handleBrowsePlans() {
        String searchKeyword = "";
        while (true) {
            clearScreen();
            List<MembershipPlan> fullList = planService.getAllActivePlans();
            if (fullList == null || fullList.isEmpty()) {
                printTable("----- Available Membership Plans -----", fullList, "No membership plans available.");
                pressEnterToContinue();
                return;
            }
            boolean filtering = !searchKeyword.isEmpty();
            List<MembershipPlan> displayed = filtering ? filterPlans(fullList, searchKeyword) : fullList;
            String header = filtering
                    ? "----- Search Membership Plans (\"" + searchKeyword + "\") -----"
                    : "----- Available Membership Plans -----";
            String emptyMsg = filtering ? "No matching membership plans found." : "No membership plans available.";
            printTable(header, displayed, emptyMsg);
            System.out.println();
            System.out.println("1. Search");
            System.out.println("0. Back");
            int choice = promptForInt("Enter your choice: ");
            switch (choice) {
                case 1 -> {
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

    private List<MembershipPlan> filterPlans(List<MembershipPlan> plans, String keyword) {
        List<MembershipPlan> matches = new ArrayList<>();
        if (plans == null) {
            return matches;
        }
        String kw = keyword.toLowerCase();
        for (MembershipPlan p : plans) {
            String name = p.getPlanName() != null ? p.getPlanName().toLowerCase() : "";
            String desc = p.getDescription() != null ? p.getDescription().toLowerCase() : "";
            String durationStr = (p.getDuration() + " days").toLowerCase();
            String priceStr = p.getPrice() != null ? String.format("%.2f", p.getPrice()) : "0.00";
            if (String.valueOf(p.getId()).contains(kw)
                    || name.contains(kw)
                    || desc.contains(kw)
                    || durationStr.contains(kw)
                    || priceStr.contains(kw)) {
                matches.add(p);
            }
        }
        return matches;
    }

    public void handleProductsAndServicesMenu(FitnessClassView fitnessClassView,
                                              PersonalTrainingView personalTrainingView) {
        while (true) {
            clearScreen();
            System.out.println("\n========================================");
            System.out.println("    PRODUCTS & SERVICES MANAGEMENT");
            System.out.println("========================================");
            System.out.println();
            System.out.println("  [1] Membership Plans");
            System.out.println("  [2] Fitness Classes");
            System.out.println("  [3] Personal Training");
            System.out.println();
            System.out.println("  [0] Back");
            System.out.println();
            System.out.println("----------------------------------------");

            int choice = promptForInt("Enter your choice: ");
            switch (choice) {
                case 1 -> handleMenu();
                case 2 -> fitnessClassView.handleMenu();
                case 3 -> personalTrainingView.handleMenu();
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
        showActiveTable();
        pressEnterToContinue();
    }

    private void showActiveTable() {
        List<MembershipPlan> plans = planService.getAllActivePlans();
        printTable("----- Active Membership Plans -----", plans, "No active membership plans found.");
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
        showActiveTable();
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
        showActiveTable();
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
        showActiveTable();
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
        String border = "+------+---------------------------+--------------+------------+";

        System.out.println("\n" + header);
        System.out.println(border);
        System.out.printf("| %-4s | %-25s | %-12s | %-10s |%n",
                "ID", "Plan Name", "Duration", "Price");
        System.out.println(border);

        if (plans == null || plans.isEmpty()) {
            System.out.printf("| %-58s |%n", truncate(emptyMsg, 58));
            System.out.println(border);
            return;
        }

        for (MembershipPlan p : plans) {
            System.out.printf("| %-4d | %-25s | %-12s | %-10s |%n",
                    p.getId(),
                    truncate(p.getPlanName(), 25),
                    p.getDuration() + " days",
                    p.getPrice() != null ? String.format("%.2f", p.getPrice()) : "0.00");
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
