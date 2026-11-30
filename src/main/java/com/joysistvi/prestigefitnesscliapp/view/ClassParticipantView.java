package com.joysistvi.prestigefitnesscliapp.view;

import com.joysistvi.prestigefitnesscliapp.model.ClassParticipant;
import com.joysistvi.prestigefitnesscliapp.model.FitnessClass;
import com.joysistvi.prestigefitnesscliapp.service.ClassParticipantService;
import com.joysistvi.prestigefitnesscliapp.service.FitnessClassService;
import com.joysistvi.prestigefitnesscliapp.service.PurchaseHistoryService;

import java.math.BigDecimal;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Scanner;

public class ClassParticipantView {

    private final ClassParticipantService cpService;
    private final FitnessClassService fitnessClassService;
    private final PurchaseHistoryService purchaseHistoryService;
    private final Scanner scanner;

    public ClassParticipantView(ClassParticipantService cpService, FitnessClassService fitnessClassService,
                                PurchaseHistoryService purchaseHistoryService, Scanner scanner) {
        this.cpService = cpService;
        this.fitnessClassService = fitnessClassService;
        this.purchaseHistoryService = purchaseHistoryService;
        this.scanner = scanner;
    }

    public boolean hasPendingRescheduledClasses(int userId) {
        return !getPendingRescheduledClasses(userId).isEmpty();
    }

    public void displayMemberSchedule(int userId) {
        Map<Integer, String> approvalMap = getMemberApprovalMap(userId);
        printMemberScheduleTable("----- My Fitness Class Schedule -----",
                getMemberEnrolledClasses(userId),
                approvalMap,
                "No enrolled fitness classes found.");
    }

    public void handleMemberSchedule(int userId) {
        String searchKeyword = "";
        while (true) {
            clearScreen();
            List<FitnessClass> fullList = getMemberEnrolledClasses(userId);
            Map<Integer, String> approvalMap = getMemberApprovalMap(userId);
            if (fullList == null || fullList.isEmpty()) {
                printMemberScheduleTable("----- My Fitness Class Schedule -----", fullList, approvalMap, "No enrolled fitness classes found.");
                pressEnterToContinue();
                return;
            }
            boolean filtering = !searchKeyword.isEmpty();
            List<FitnessClass> displayed = filtering ? filterMemberClasses(fullList, approvalMap, searchKeyword) : fullList;
            String header = filtering
                    ? "----- Search My Fitness Class Schedule (\"" + searchKeyword + "\") -----"
                    : "----- My Fitness Class Schedule -----";
            String emptyMsg = filtering ? "No matching fitness classes found." : "No enrolled fitness classes found.";
            printMemberScheduleTable(header, displayed, approvalMap, emptyMsg);

            List<FitnessClass> pendingResched = getPendingRescheduledClasses(userId);
            boolean hasPending = !pendingResched.isEmpty();
            if (hasPending) {
                System.out.println("\n[!] You have " + pendingResched.size() + " rescheduled class(es) pending your approval.");
            }
            System.out.println();
            System.out.println("1. Search");
            if (hasPending) {
                System.out.println("2. Approve / Refund Rescheduled Class");
            }
            System.out.println("0. Back");
            int choice = promptForInt("Enter your choice: ");
            switch (choice) {
                case 1 -> {
                    System.out.print("Enter keyword to search (blank to show all): ");
                    searchKeyword = scanner.nextLine().trim();
                }
                case 2 -> {
                    if (hasPending) {
                        promptRespondRescheduledClasses(userId);
                    } else {
                        System.out.println("Invalid option.");
                        pressEnterToContinue();
                    }
                }
                case 0 -> { return; }
                default -> {
                    System.out.println("Invalid option.");
                    pressEnterToContinue();
                }
            }
        }
    }

    private void promptRespondRescheduledClasses(int userId) {
        List<FitnessClass> pending = getPendingRescheduledClasses(userId);
        if (pending.isEmpty()) {
            System.out.println("No rescheduled classes pending your approval.");
            pressEnterToContinue();
            return;
        }
        Map<Integer, String> approvalMap = getMemberApprovalMap(userId);
        printMemberScheduleTable("----- Rescheduled Classes Pending Approval -----", pending, approvalMap,
                "No rescheduled classes pending your approval.");
        int classId = promptForInt("Enter Class ID to respond (0 to back): ");
        if (classId <= 0) {
            return;
        }
        FitnessClass selected = null;
        for (FitnessClass fc : pending) {
            if (fc.getId() == classId) {
                selected = fc;
                break;
            }
        }
        if (selected == null) {
            System.out.println("Pending rescheduled class #" + classId + " not found.");
            pressEnterToContinue();
            return;
        }

        ClassParticipant cp = cpService.findByUserIdAndClassId(userId, classId);
        if (cp == null || !"PENDING".equalsIgnoreCase(cp.getStatus())) {
            System.out.println("No pending reschedule decision found for this class.");
            pressEnterToContinue();
            return;
        }

        DateTimeFormatter dateFmt = DateTimeFormatter.ofPattern("MM-dd-yyyy");
        String newDate = selected.getScheduleDate() != null ? selected.getScheduleDate().toLocalDate().format(dateFmt) : "N/A";
        String newStart = selected.getStartTime() != null ? selected.getStartTime().toString().substring(0, 5) : "N/A";
        String newEnd = selected.getEndTime() != null ? selected.getEndTime().toString().substring(0, 5) : "N/A";
        BigDecimal fee = selected.getClassFee() != null ? selected.getClassFee() : BigDecimal.ZERO;

        System.out.println("\n----- Rescheduled Class Details -----");
        System.out.println("Class Name   : " + selected.getClassName());
        System.out.println("New Date     : " + newDate);
        System.out.println("New Time     : " + newStart + " - " + newEnd);
        System.out.printf("Class Fee    : PHP %.2f%n", fee);
        System.out.println();
        System.out.println("1. Approve Rescheduled Schedule (Keep Fee)");
        System.out.println("2. Decline & Request Refund");
        System.out.println("0. Back");
        int decision = promptForInt("Enter your choice: ");
        switch (decision) {
            case 1 -> {
                if (cpService.updateStatus(cp.getId(), "CONFIRMED")) {
                    System.out.println("Rescheduled schedule approved! Your enrollment stays confirmed and fee is retained.");
                } else {
                    System.out.println("Failed to approve rescheduled schedule.");
                }
                pressEnterToContinue();
            }
            case 2 -> {
                if (purchaseHistoryService.refundRescheduledClass(userId, classId)) {
                    System.out.println("Rescheduled class declined. Your class participation fee has been refunded to your membership card.");
                } else {
                    System.out.println("Failed to process refund.");
                }
                pressEnterToContinue();
            }
            case 0 -> {}
            default -> {
                System.out.println("Invalid option.");
                pressEnterToContinue();
            }
        }
    }

    private List<FitnessClass> getPendingRescheduledClasses(int userId) {
        List<ClassParticipant> enrollments = cpService.findByUserId(userId);
        List<FitnessClass> pending = new ArrayList<>();
        if (enrollments == null) {
            return pending;
        }
        for (ClassParticipant cp : enrollments) {
            if (!cp.isArchived() && "PENDING".equalsIgnoreCase(cp.getStatus())) {
                FitnessClass fc = fitnessClassService.getClassById(cp.getFitnessClassId());
                if (fc != null && !fc.isArchived() && "RESCHED".equalsIgnoreCase(fc.getStatus())) {
                    pending.add(fc);
                }
            }
        }
        return pending;
    }

    private Map<Integer, String> getMemberApprovalMap(int userId) {
        Map<Integer, String> map = new HashMap<>();
        List<ClassParticipant> enrollments = cpService.findByUserId(userId);
        if (enrollments != null) {
            for (ClassParticipant cp : enrollments) {
                map.put(cp.getFitnessClassId(), cp.getStatus() != null ? cp.getStatus() : "");
            }
        }
        return map;
    }

    private List<FitnessClass> getMemberEnrolledClasses(int userId) {
        List<ClassParticipant> enrollments = cpService.findByUserId(userId);
        List<FitnessClass> classes = new ArrayList<>();
        if (enrollments == null) {
            return classes;
        }
        for (ClassParticipant cp : enrollments) {
            if ("CANCELLED".equalsIgnoreCase(cp.getStatus())) {
                continue;
            }
            FitnessClass fc = fitnessClassService.getClassById(cp.getFitnessClassId());
            if (fc != null) {
                classes.add(fc);
            }
        }
        return classes;
    }

    private List<FitnessClass> filterMemberClasses(List<FitnessClass> list, Map<Integer, String> approvalMap, String keyword) {
        List<FitnessClass> matches = new ArrayList<>();
        if (list == null) {
            return matches;
        }
        String kw = keyword.toLowerCase();
        DateTimeFormatter dateFormatter = DateTimeFormatter.ofPattern("MM-dd-yyyy");
        for (FitnessClass fc : list) {
            String className = fc.getClassName() != null ? fc.getClassName().toLowerCase() : "";
            String category = fc.getCategory() != null ? fc.getCategory().toLowerCase() : "";
            String instructor = fc.getInstructorName() != null ? fc.getInstructorName().toLowerCase() : "";
            String dateStr = fc.getScheduleDate() != null ? fc.getScheduleDate().toLocalDate().format(dateFormatter).toLowerCase() : "";
            String startStr = fc.getStartTime() != null ? fc.getStartTime().toString().substring(0, 5) : "";
            String endStr = fc.getEndTime() != null ? fc.getEndTime().toString().substring(0, 5) : "";
            String durationStr = (fc.getDurationMinutes() + " mins").toLowerCase();
            String status = fc.getStatus() != null ? fc.getStatus().toLowerCase() : "";
            String approval = approvalMap.getOrDefault(fc.getId(), "").toLowerCase();
            if (String.valueOf(fc.getId()).contains(kw)
                    || className.contains(kw)
                    || category.contains(kw)
                    || instructor.contains(kw)
                    || dateStr.contains(kw)
                    || startStr.contains(kw)
                    || endStr.contains(kw)
                    || durationStr.contains(kw)
                    || status.contains(kw)
                    || approval.contains(kw)) {
                matches.add(fc);
            }
        }
        return matches;
    }

    private void printMemberScheduleTable(String header, List<FitnessClass> classes,
                                          Map<Integer, String> approvalMap, String emptyMsg) {
        String border = "+------+--------------------+--------------+-----------------+------------+------------+----------+-----------+------------+------------+";

        System.out.println("\n" + header);
        System.out.println(border);
        System.out.printf("| %-4s | %-18s | %-12s | %-15s | %-10s | %-10s | %-8s | %-9s | %-10s | %-10s |%n",
                "ID", "Class Name", "Category", "Instructor", "Date", "Start Time", "End Time", "Duration", "Status", "Approval");
        System.out.println(border);

        if (classes == null || classes.isEmpty()) {
            System.out.printf("| %-133s |%n", truncate(emptyMsg, 133));
            System.out.println(border);
            return;
        }

        DateTimeFormatter dateFormatter = DateTimeFormatter.ofPattern("MM-dd-yyyy");
        for (FitnessClass fc : classes) {
            String dateStr = fc.getScheduleDate() != null ? fc.getScheduleDate().toLocalDate().format(dateFormatter) : "N/A";
            String startStr = fc.getStartTime() != null ? fc.getStartTime().toString().substring(0, 5) : "N/A";
            String endStr = fc.getEndTime() != null ? fc.getEndTime().toString().substring(0, 5) : "N/A";
            String durationStr = fc.getDurationMinutes() + " mins";
            String approval = approvalMap.getOrDefault(fc.getId(), "CONFIRMED");
            System.out.printf("| %-4d | %-18s | %-12s | %-15s | %-10s | %-10s | %-8s | %-9s | %-10s | %-10s |%n",
                    fc.getId(),
                    truncate(fc.getClassName(), 18),
                    truncate(fc.getCategory(), 12),
                    truncate(fc.getInstructorName() != null ? fc.getInstructorName() : "N/A", 15),
                    dateStr,
                    startStr,
                    endStr,
                    truncate(durationStr, 9),
                    truncate(fc.getStatus(), 10),
                    truncate(approval, 10));
        }

        System.out.println(border);
    }

    public void promptMemberCancelClass(int userId) {
        List<ClassParticipant> myClasses = cpService.findByUserId(userId);
        printTable("----- My Enrolled Fitness Classes -----", myClasses, "You are not enrolled in any fitness classes.");
        if (myClasses == null || myClasses.isEmpty()) {
            return;
        }

        int id = promptForInt("Enter Enrollment ID to cancel (0 to back): ");
        if (id <= 0) {
            System.out.println("Cancellation aborted.");
            return;
        }

        ClassParticipant target = null;
        for (ClassParticipant cp : myClasses) {
            if (cp.getId() == id) {
                target = cp;
                break;
            }
        }
        if (target == null) {
            System.out.println("Error: Enrollment ID #" + id + " not found in your enrollments.");
            return;
        }
        if ("CANCELLED".equalsIgnoreCase(target.getStatus())) {
            System.out.println("This fitness class enrollment is already cancelled.");
            return;
        }

        System.out.print("Are you sure you want to cancel this class enrollment? (Y/N): ");
        if (!"Y".equalsIgnoreCase(scanner.nextLine().trim())) {
            System.out.println("Cancellation aborted.");
            return;
        }

        if (cpService.updateStatus(id, "CANCELLED")) {
            System.out.println("Fitness class enrollment cancelled successfully.");
        } else {
            System.out.println("Failed to cancel fitness class enrollment.");
        }
    }

    public void handleBookingsMenu(TrainingBookingView trainingBookingView) {
        while (true) {
            clearScreen();
            System.out.println("\n========================================");
            System.out.println("  BOOKINGS & RESERVATIONS MANAGEMENT");
            System.out.println("========================================");
            System.out.println();
            System.out.println("  [1] Class Participants");
            System.out.println("  [2] Training Bookings");
            System.out.println();
            System.out.println("  [0] Back");
            System.out.println();
            System.out.println("----------------------------------------");

            int choice = promptForInt("Enter your choice: ");
            switch (choice) {
                case 1 -> handleMenu();
                case 2 -> trainingBookingView.handleMenu();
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
        String border = "+-------+----------------------+----------------------+------------------------+-----------------+";

        System.out.println("\n" + header);
        System.out.println(border);
        System.out.printf("| %-5s | %-20s | %-20s | %-22s | %-15s |%n",
                "ID", "Member", "Class", "Enrollment Date", "Status");
        System.out.println(border);

        if (list == null || list.isEmpty()) {
            System.out.printf("| %-93s |%n", truncate(emptyMsg, 93));
            System.out.println(border);
            return;
        }

        for (ClassParticipant cp : list) {
            System.out.printf("| %-5d | %-20s | %-20s | %-22s | %-15s |%n",
                    cp.getId(),
                    truncate(cp.getMemberName() != null ? cp.getMemberName() : "User #" + cp.getUserId(), 20),
                    truncate(cp.getClassName() != null ? cp.getClassName() : "Class #" + cp.getFitnessClassId(), 20),
                    cp.getEnrollmentDate(),
                    truncate(cp.getStatus(), 15));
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
