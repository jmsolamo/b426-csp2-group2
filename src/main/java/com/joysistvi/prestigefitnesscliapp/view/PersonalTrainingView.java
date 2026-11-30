package com.joysistvi.prestigefitnesscliapp.view;

import com.joysistvi.prestigefitnesscliapp.model.PersonalTraining;
import com.joysistvi.prestigefitnesscliapp.model.TrainingBooking;
import com.joysistvi.prestigefitnesscliapp.model.User;
import com.joysistvi.prestigefitnesscliapp.service.PersonalTrainingService;
import com.joysistvi.prestigefitnesscliapp.service.PurchaseHistoryService;
import com.joysistvi.prestigefitnesscliapp.service.TrainingBookingService;
import com.joysistvi.prestigefitnesscliapp.service.UserService;

import java.math.BigDecimal;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

public class PersonalTrainingView {
    private final PersonalTrainingService ptService;
    private final UserService userService;
    private final TrainingBookingService bookingService;
    private final PurchaseHistoryService purchaseHistoryService;
    private final Scanner scanner;

    public PersonalTrainingView(PersonalTrainingService ptService, UserService userService, Scanner scanner) {
        this(ptService, userService, null, null, scanner);
    }

    public PersonalTrainingView(PersonalTrainingService ptService, UserService userService,
                                TrainingBookingService bookingService, Scanner scanner) {
        this(ptService, userService, bookingService, null, scanner);
    }

    public PersonalTrainingView(PersonalTrainingService ptService, UserService userService,
                                TrainingBookingService bookingService, PurchaseHistoryService purchaseHistoryService,
                                Scanner scanner) {
        this.ptService = ptService;
        this.userService = userService;
        this.bookingService = bookingService;
        this.purchaseHistoryService = purchaseHistoryService;
        this.scanner = scanner;
    }

    public void handleMenu() {
        runManagementMenu(null);
    }

    public void handleInstructorMenu(User instructor) {
        runManagementMenu(instructor.getId());
    }

    private void runManagementMenu(Integer scopedInstructorId) {
        boolean isInstructor = scopedInstructorId != null;
        while (true) {
            clearScreen();
            System.out.println("\n========================================");
            System.out.println("  PERSONAL TRAINING PROGRAMS MANAGEMENT");
            System.out.println("========================================");
            System.out.println();
            System.out.println(isInstructor ? "  [1] Show All My Personal Training Program" : "  [1] View All Active PT Programs");
            System.out.println(isInstructor ? "  [2] Create Personal Training Program" : "  [2] Create PT Program");
            System.out.println(isInstructor ? "  [3] Update Personal Training Program" : "  [3] Update PT Program");
            System.out.println(isInstructor ? "  [4] Search Personal Training Program" : "  [4] Search PT Programs");
            System.out.println(isInstructor ? "  [5] Archive Personal Training Program" : "  [5] Archive PT Program");
            System.out.println(isInstructor ? "  [6] Restore Personal Training Program" : "  [6] Restore PT Program");
            System.out.println(isInstructor ? "  [7] Delete Personal Training Program" : "  [7] Delete PT Program");
            if (!isInstructor) {
                System.out.println();
            }
            System.out.println("  [0] Back");
            System.out.println();
            System.out.println("----------------------------------------");

            int choice = promptForInt("Enter your choice: ");
            switch (choice) {
                case 1 -> {
                    displayAll(scopedInstructorId);
                    if (isInstructor) {
                        continue;
                    }
                }
                case 2 -> promptCreate(scopedInstructorId);
                case 3 -> promptUpdate(scopedInstructorId);
                case 4 -> promptSearch(scopedInstructorId);
                case 5 -> promptArchive(scopedInstructorId);
                case 6 -> promptRestore(scopedInstructorId);
                case 7 -> promptDelete(scopedInstructorId);
                case 0 -> { return; }
                default -> System.out.println("Invalid option.");
            }
            pressEnterToContinue();
        }
    }

    public void displayAll() {
        displayAll(null);
    }

    private void displayAll(Integer scopedInstructorId) {
        if (scopedInstructorId == null) {
            showActiveTable(null);
            return;
        }
        showInstructorProgramsMenu(scopedInstructorId);
    }

    private void showInstructorProgramsMenu(int instructorId) {
        while (true) {
            clearScreen();
            showActiveTable(instructorId);
            System.out.println();
            System.out.println("1. My Schedule");
            System.out.println("0. Back");
            int subChoice = promptForInt("Enter your choice: ");
            switch (subChoice) {
                case 1 -> showInstructorSchedule(instructorId);
                case 0 -> { return; }
                default -> {
                    System.out.println("Invalid option.");
                    pressEnterToContinue();
                }
            }
        }
    }

    private void showInstructorSchedule(int instructorId) {
        String searchKeyword = "";
        while (true) {
            clearScreen();
            List<TrainingBooking> fullList = bookingService != null
                    ? bookingService.getByInstructorId(instructorId)
                    : List.of();
            boolean filtering = !searchKeyword.isEmpty();
            List<TrainingBooking> displayed = filtering
                    ? filterInstructorSchedules(fullList, searchKeyword)
                    : fullList;
            String header = filtering
                    ? "----- Search My Schedule (\"" + searchKeyword + "\") -----"
                    : "----- My Schedule -----";
            String emptyMsg = filtering ? "No matching schedules found." : "No trainees scheduled.";
            printTraineeScheduleTable(header, displayed, emptyMsg);
            System.out.println();
            System.out.println("1. Approve Schedule");
            System.out.println("2. Cancel Schedule");
            System.out.println("3. Search");
            System.out.println("0. Back");
            int choice = promptForInt("Enter your choice: ");
            switch (choice) {
                case 1 -> promptApproveSchedule(instructorId, displayed);
                case 2 -> promptCancelSchedule(instructorId, displayed);
                case 3 -> {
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

    private void promptApproveSchedule(int instructorId, List<TrainingBooking> displayed) {
        if (bookingService == null || displayed == null || displayed.isEmpty()) {
            System.out.println("No trainee schedules available to approve.");
            pressEnterToContinue();
            return;
        }
        int id = promptForInt("Enter Booking ID to approve (0 to back): ");
        if (id <= 0) {
            return;
        }
        TrainingBooking tb = bookingService.getById(id);
        if (tb == null || tb.isArchived() || tb.getInstructorId() != instructorId) {
            System.out.println("Training schedule #" + id + " not found.");
            pressEnterToContinue();
            return;
        }
        String status = tb.getStatus() != null ? tb.getStatus().trim().toUpperCase() : "";
        if ("CONFIRMED".equals(status)) {
            System.out.println("Schedule #" + id + " is already confirmed.");
            pressEnterToContinue();
            return;
        }
        if ("CANCELLED".equals(status)) {
            System.out.println("Error: Cannot approve a cancelled schedule.");
            pressEnterToContinue();
            return;
        }
        if ("COMPLETED".equals(status)) {
            System.out.println("Error: Schedule #" + id + " is already completed.");
            pressEnterToContinue();
            return;
        }
        if (bookingService.updateStatus(id, "CONFIRMED")) {
            System.out.println("Schedule #" + id + " approved (status: CONFIRMED)!");
        } else {
            System.out.println("Failed to approve schedule #" + id + ".");
        }
        pressEnterToContinue();
    }

    private void promptCancelSchedule(int instructorId, List<TrainingBooking> displayed) {
        if (bookingService == null || displayed == null || displayed.isEmpty()) {
            System.out.println("No trainee schedules available to cancel.");
            pressEnterToContinue();
            return;
        }
        int id = promptForInt("Enter Booking ID to cancel (0 to back): ");
        if (id <= 0) {
            return;
        }
        TrainingBooking tb = bookingService.getById(id);
        if (tb == null || tb.isArchived() || tb.getInstructorId() != instructorId) {
            System.out.println("Training schedule #" + id + " not found.");
            pressEnterToContinue();
            return;
        }
        String status = tb.getStatus() != null ? tb.getStatus().trim().toUpperCase() : "";
        if ("CANCELLED".equals(status)) {
            System.out.println("Error: Schedule is already cancelled.");
            pressEnterToContinue();
            return;
        }
        if ("COMPLETED".equals(status)) {
            System.out.println("Error: Cannot cancel a completed schedule.");
            pressEnterToContinue();
            return;
        }
        System.out.print("Confirm cancel schedule #" + id + " and refund member? (Y/N): ");
        if (!"Y".equalsIgnoreCase(scanner.nextLine().trim())) {
            System.out.println("Cancel aborted.");
            pressEnterToContinue();
            return;
        }
        boolean cancelled = purchaseHistoryService != null
                ? purchaseHistoryService.cancelInstructorTrainingSchedule(instructorId, id)
                : bookingService.cancelBooking(id);
        if (cancelled) {
            System.out.println("Schedule #" + id + " cancelled and payment refunded to the member's card!");
        } else {
            System.out.println("Failed to cancel schedule #" + id + ".");
        }
        pressEnterToContinue();
    }

    private List<TrainingBooking> filterInstructorSchedules(List<TrainingBooking> list, String keyword) {
        List<TrainingBooking> matches = new ArrayList<>();
        if (list == null) {
            return matches;
        }
        String kw = keyword.toLowerCase();
        DateTimeFormatter usFmt = DateTimeFormatter.ofPattern("MM-dd-yyyy");
        for (TrainingBooking b : list) {
            String trainee = b.getMemberName() != null ? b.getMemberName().toLowerCase() : "";
            String category = b.getCategory() != null ? b.getCategory().toLowerCase() : "";
            String isoDate = b.getBookingDate() != null ? b.getBookingDate().toString().toLowerCase() : "";
            String usDate = b.getBookingDate() != null ? b.getBookingDate().toLocalDate().format(usFmt).toLowerCase() : "";
            String startStr = b.getStartTime() != null ? b.getStartTime().toString().substring(0, 5) : "";
            String endStr = b.getEndTime() != null ? b.getEndTime().toString().substring(0, 5) : "";
            String timeRange = (!startStr.isEmpty() && !endStr.isEmpty()) ? startStr + "-" + endStr : "";
            String durationStr = (b.getTotalMinutes() + " mins").toLowerCase();
            String status = b.getStatus() != null ? b.getStatus().toLowerCase() : "";
            if (String.valueOf(b.getId()).contains(kw)
                    || trainee.contains(kw)
                    || category.contains(kw)
                    || isoDate.contains(kw)
                    || usDate.contains(kw)
                    || startStr.contains(kw)
                    || endStr.contains(kw)
                    || timeRange.contains(kw)
                    || durationStr.contains(kw)
                    || status.contains(kw)) {
                matches.add(b);
            }
        }
        return matches;
    }

    private List<PersonalTraining> showActiveTable(Integer scopedInstructorId) {
        List<PersonalTraining> list = scopedInstructorId == null
                ? ptService.getAllActive()
                : ptService.getByInstructorId(scopedInstructorId);
        String header = scopedInstructorId == null
                ? "----- Active Personal Training Programs -----"
                : "----- My Personal Training Programs -----";
        String emptyMsg = scopedInstructorId == null
                ? "No PT programs found."
                : "No personal training programs found.";
        printTable(header, list, emptyMsg);
        return list != null ? list : List.of();
    }

    private PersonalTraining findScopedProgram(int id, Integer scopedInstructorId) {
        PersonalTraining pt = ptService.getById(id);
        if (pt == null || (scopedInstructorId != null && pt.getInstructorId() != scopedInstructorId)) {
            System.out.println(scopedInstructorId == null ? "PT program not found." : "Personal training program not found.");
            return null;
        }
        return pt;
    }

    private List<PersonalTraining> filterByInstructor(List<PersonalTraining> list, Integer scopedInstructorId) {
        if (list == null) {
            return List.of();
        }
        if (scopedInstructorId == null) {
            return list;
        }
        List<PersonalTraining> filtered = new ArrayList<>();
        for (PersonalTraining pt : list) {
            if (pt.getInstructorId() == scopedInstructorId) {
                filtered.add(pt);
            }
        }
        return filtered;
    }

    public PersonalTraining getProgramById(int id) {
        return ptService.getById(id);
    }

    private void promptCreate(Integer scopedInstructorId) {
        int instructorId;
        if (scopedInstructorId == null) {
            List<User> instructors = showInstructorsTable();
            if (instructors.isEmpty()) {
                return;
            }
            instructorId = promptValidInstructorId();
        } else {
            instructorId = scopedInstructorId;
        }
        System.out.print("Enter category / specialization: ");
        String category = scanner.nextLine();
        System.out.print("Enter description: ");
        String desc = scanner.nextLine();
        BigDecimal rate = promptForDecimal("Enter hourly rate (PHP): ");
        if (ptService.create(instructorId, category, desc, rate)) {
            System.out.println("Personal training program created successfully!");
        } else {
            System.out.println("Failed to create PT program.");
        }
    }

    private void promptUpdate(Integer scopedInstructorId) {
        if (showActiveTable(scopedInstructorId).isEmpty()) {
            return;
        }
        int id = promptForInt("Enter PT program ID to update: ");
        PersonalTraining existing = findScopedProgram(id, scopedInstructorId);
        if (existing == null) {
            return;
        }

        int instructorId;
        if (scopedInstructorId == null) {
            showInstructorsTable();
            System.out.println("\nLeave blank to keep current value.");
            while (true) {
                instructorId = promptOptionalInt("Instructor ID [" + existing.getInstructorId() + "]: ", existing.getInstructorId());
                User instructor = userService.findById(instructorId);
                if (instructor != null && !instructor.isArchived() && "INSTRUCTOR".equalsIgnoreCase(instructor.getRole())) {
                    break;
                }
                System.out.println("Invalid Instructor ID. Please enter an ID from the instructors table.");
            }
        } else {
            instructorId = scopedInstructorId;
            System.out.println("\nLeave blank to keep current value.");
        }

        System.out.print("Category [" + existing.getCategory() + "]: ");
        String category = scanner.nextLine();
        if (category.trim().isEmpty()) category = existing.getCategory();

        String currentDesc = existing.getDescription() != null ? existing.getDescription() : "";
        System.out.print("Description [" + currentDesc + "]: ");
        String desc = scanner.nextLine();
        if (desc.trim().isEmpty()) desc = existing.getDescription();

        BigDecimal rate = promptOptionalDecimal("Hourly Rate (PHP) [" + existing.getHourlyRate() + "]: ", existing.getHourlyRate());

        if (ptService.update(id, instructorId, category, desc, rate)) {
            System.out.println("PT program updated successfully!");
        } else {
            System.out.println("Failed to update PT program.");
        }
    }

    private int promptValidInstructorId() {
        while (true) {
            int instructorId = promptForInt("Enter instructor user ID: ");
            User instructor = userService.findById(instructorId);
            if (instructor != null && !instructor.isArchived() && "INSTRUCTOR".equalsIgnoreCase(instructor.getRole())) {
                return instructorId;
            }
            System.out.println("Invalid Instructor ID. Please enter an ID from the instructors table.");
        }
    }

    private void promptSearch(Integer scopedInstructorId) {
        System.out.print("Enter keyword: ");
        String kw = scanner.nextLine();
        List<PersonalTraining> results = filterByInstructor(ptService.search(kw), scopedInstructorId);
        String header = scopedInstructorId == null ? "----- Search PT Programs -----" : "----- Search Personal Training Program -----";
        printTable(header, results, "No matching PT programs found.");
    }

    private void promptArchive(Integer scopedInstructorId) {
        if (showActiveTable(scopedInstructorId).isEmpty()) {
            return;
        }
        int id = promptForInt("Enter PT ID to archive: ");
        if (findScopedProgram(id, scopedInstructorId) == null) {
            return;
        }
        System.out.print("Confirm archive PT ID " + id + "? (Y/N): ");
        if (!"Y".equalsIgnoreCase(scanner.nextLine().trim())) {
            System.out.println("Archive cancelled.");
            return;
        }
        if (ptService.archive(id)) {
            System.out.println("PT program archived.");
        }
    }

    private void promptRestore(Integer scopedInstructorId) {
        List<PersonalTraining> archived = filterByInstructor(ptService.getAllArchived(), scopedInstructorId);
        printTable("----- Archived PT Programs -----", archived, "No archived PT programs.");
        if (archived.isEmpty()) return;
        int id = promptForInt("Enter PT ID to restore: ");
        if (findScopedProgram(id, scopedInstructorId) == null) {
            return;
        }
        if (ptService.restore(id)) {
            System.out.println("PT program restored.");
        }
    }

    private void promptDelete(Integer scopedInstructorId) {
        if (showActiveTable(scopedInstructorId).isEmpty()) {
            return;
        }
        int id = promptForInt("Enter PT ID to delete: ");
        if (findScopedProgram(id, scopedInstructorId) == null) {
            return;
        }
        System.out.print("Are you sure? This cannot be undone. (Y/N): ");
        if (!"Y".equalsIgnoreCase(scanner.nextLine().trim())) {
            System.out.println("Delete cancelled.");
            return;
        }
        if (ptService.delete(id)) {
            System.out.println("PT program deleted.");
        }
    }

    private void printTable(String header, List<PersonalTraining> list, String emptyMsg) {
        String border = "+------+--------------------+----------------------------+------------------------------------+--------------+";

        System.out.println("\n" + header);
        System.out.println(border);
        System.out.printf("| %-4s | %-18s | %-26s | %-34s | %-12s |%n",
                "ID", "Instructor", "Category", "Description", "Hourly Rate");
        System.out.println(border);

        if (list == null || list.isEmpty()) {
            System.out.printf("| %-103s |%n", truncate(emptyMsg, 103));
            System.out.println(border);
            return;
        }

        for (PersonalTraining pt : list) {
            BigDecimal rate = pt.getHourlyRate() != null ? pt.getHourlyRate() : BigDecimal.ZERO;
            System.out.printf("| %-4d | %-18s | %-26s | %-34s | %-12s |%n",
                    pt.getId(),
                    truncate(pt.getInstructorName(), 18),
                    truncate(pt.getCategory(), 26),
                    truncate(pt.getDescription(), 34),
                    String.format("%.2f", rate));
        }

        System.out.println(border);
    }

    private void printTraineeScheduleTable(String header, List<TrainingBooking> list, String emptyMsg) {
        String border = "+------+----------------------+----------------------+------------+------------+----------+-----------+------------+";

        System.out.println("\n" + header);
        System.out.println(border);
        System.out.printf("| %-4s | %-20s | %-20s | %-10s | %-10s | %-8s | %-9s | %-10s |%n",
                "ID", "Trainee", "Category", "Date", "Start Time", "End Time", "Duration", "Status");
        System.out.println(border);

        if (list == null || list.isEmpty()) {
            System.out.printf("| %-112s |%n", truncate(emptyMsg, 112));
            System.out.println(border);
            return;
        }

        DateTimeFormatter dateFmt = DateTimeFormatter.ofPattern("MM-dd-yyyy");
        for (TrainingBooking b : list) {
            String dateStr = b.getBookingDate() != null ? b.getBookingDate().toLocalDate().format(dateFmt) : "-";
            String startStr = b.getStartTime() != null ? b.getStartTime().toString().substring(0, 5) : "-";
            String endStr = b.getEndTime() != null ? b.getEndTime().toString().substring(0, 5) : "-";
            String durationStr = b.getTotalMinutes() + " mins";
            String traineeName = b.getMemberName() != null ? b.getMemberName() : "User #" + b.getUserId();
            System.out.printf("| %-4d | %-20s | %-20s | %-10s | %-10s | %-8s | %-9s | %-10s |%n",
                    b.getId(),
                    truncate(traineeName, 20),
                    truncate(b.getCategory(), 20),
                    dateStr,
                    startStr,
                    endStr,
                    truncate(durationStr, 9),
                    truncate(b.getStatus(), 10));
        }

        System.out.println(border);
    }

    private List<User> showInstructorsTable() {
        List<User> instructors = userService.getUsersByRole("INSTRUCTOR");
        String border = "+-------+---------------------------+-------------------+---------------------------+";

        System.out.println("\n----- Active Instructors -----");
        System.out.println(border);
        System.out.printf("| %-5s | %-25s | %-17s | %-25s |%n",
                "ID", "Name", "Username", "Email");
        System.out.println(border);

        if (instructors == null || instructors.isEmpty()) {
            System.out.printf("| %-81s |%n", truncate("No active instructors found.", 81));
            System.out.println(border);
            return List.of();
        }

        for (User u : instructors) {
            System.out.printf("| %-5d | %-25s | %-17s | %-25s |%n",
                    u.getId(),
                    truncate(u.getFullName(), 25),
                    truncate(u.getUsername(), 17),
                    truncate(u.getEmail(), 25));
        }

        System.out.println(border);
        return instructors;
    }

    private String truncate(String text, int maxLength) {
        if (text == null) return "";
        if (text.length() <= maxLength) return text;
        if (maxLength <= 3) return text.substring(0, maxLength);
        return text.substring(0, maxLength - 3) + "...";
    }

    private int promptOptionalInt(String msg, int defaultVal) {
        while (true) {
            System.out.print(msg);
            String input = scanner.nextLine().trim();
            if (input.isEmpty()) {
                return defaultVal;
            }
            try {
                return Integer.parseInt(input);
            } catch (NumberFormatException e) {
                System.out.println("Invalid number. Try again.");
            }
        }
    }

    private BigDecimal promptOptionalDecimal(String msg, BigDecimal defaultVal) {
        while (true) {
            System.out.print(msg);
            String input = scanner.nextLine().trim();
            if (input.isEmpty()) {
                return defaultVal;
            }
            try {
                return new BigDecimal(input);
            } catch (NumberFormatException e) {
                System.out.println("Invalid decimal amount. Try again.");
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
