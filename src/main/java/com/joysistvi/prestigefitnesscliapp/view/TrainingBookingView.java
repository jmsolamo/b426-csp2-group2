package com.joysistvi.prestigefitnesscliapp.view;

import com.joysistvi.prestigefitnesscliapp.model.PersonalTraining;
import com.joysistvi.prestigefitnesscliapp.model.TrainingBooking;
import com.joysistvi.prestigefitnesscliapp.service.TrainingBookingService;
import com.joysistvi.prestigefitnesscliapp.service.PurchaseHistoryService;

import java.math.BigDecimal;
import java.sql.Date;
import java.sql.Time;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

public class TrainingBookingView {
    private final TrainingBookingService bookingService;
    private final PersonalTrainingView ptView;
    private final PurchaseHistoryService purchaseHistoryService;
    private final Scanner scanner;

    public TrainingBookingView(TrainingBookingService bookingService, PersonalTrainingView ptView,
            PurchaseHistoryService purchaseHistoryService, Scanner scanner) {
        this.bookingService = bookingService;
        this.ptView = ptView;
        this.purchaseHistoryService = purchaseHistoryService;
        this.scanner = scanner;
    }

    public void handleMenu() {
        while (true) {
            clearScreen();
            System.out.println("\n========================================");
            System.out.println("      TRAINING BOOKINGS MANAGEMENT");
            System.out.println("========================================");
            System.out.println();
            System.out.println("  [1] View All Active Bookings");
            System.out.println("  [2] Update Booking Status");
            System.out.println("  [3] Cancel Booking");
            System.out.println("  [4] Archive Booking");
            System.out.println("  [5] Restore Booking");
            System.out.println("  [6] Delete Booking");
            System.out.println();
            System.out.println("  [0] Back");
            System.out.println();
            System.out.println("----------------------------------------");

            int choice = promptForInt("Enter your choice: ");
            switch (choice) {
                case 1 -> displayAll();
                case 2 -> promptUpdateStatus();
                case 3 -> promptCancel();
                case 4 -> promptArchive();
                case 5 -> promptRestore();
                case 6 -> promptDelete();
                case 0 -> {
                    return;
                }
                default -> System.out.println("Invalid option.");
            }
            pressEnterToContinue();
        }
    }

    public void handleMemberMenu(int userId) {
        while (true) {
            clearScreen();
            System.out.println("\n========================================");
            System.out.println("       PERSONAL TRAINING SESSIONS");
            System.out.println("========================================");
            System.out.println();
            System.out.println("  [1] My Personal Training Schedule");
            System.out.println("  [2] Browse Personal Trainer");
            System.out.println("  [3] Book a Personal Trainer");
            System.out.println();
            System.out.println("  [0] Back");
            System.out.println();
            System.out.println("----------------------------------------");

            int choice = promptForInt("Enter your choice: ");
            switch (choice) {
                case 1 -> {
                    handleMemberSchedule(userId);
                    continue;
                }
                case 2 -> {
                    handleBrowsePersonalTrainers();
                    continue;
                }
                case 3 -> promptBookSession(userId);
                case 0 -> {
                    return;
                }
                default -> System.out.println("Invalid option.");
            }
            pressEnterToContinue();
        }
    }

    private void handleBrowsePersonalTrainers() {
        while (true) {
            clearScreen();
            ptView.displayAll();
            System.out.println();
            System.out.println("1. Show Trainer Schedule");
            System.out.println("0. Back");
            int choice = promptForInt("Enter your choice: ");
            switch (choice) {
                case 1 -> {
                    int ptId = promptForInt("Enter Personal Training Program ID (0 to back): ");
                    if (ptId <= 0) {
                        continue;
                    }
                    PersonalTraining pt = ptView.getProgramById(ptId);
                    if (pt == null || pt.isArchived()) {
                        System.out.println("Personal training program not found.");
                        pressEnterToContinue();
                        continue;
                    }

                    List<TrainingBooking> allBookings = bookingService.getByInstructorId(pt.getInstructorId());
                    List<TrainingBooking> activeBookings = new ArrayList<>();
                    if (allBookings != null) {
                        for (TrainingBooking b : allBookings) {
                            if (!"CANCELLED".equalsIgnoreCase(b.getStatus())) {
                                activeBookings.add(b);
                            }
                        }
                    }
                    String trainerName = pt.getInstructorName() != null ? pt.getInstructorName()
                            : "Trainer #" + pt.getInstructorId();
                    printTrainerScheduleTable("----- Booked Schedule for " + trainerName + " -----", activeBookings);
                    pressEnterToContinue();
                }
                case 0 -> {
                    return;
                }
                default -> {
                    System.out.println("Invalid option.");
                    pressEnterToContinue();
                }
            }
        }
    }

    private void printTrainerScheduleTable(String header, List<TrainingBooking> list) {
        String border = "+--------------+------------+----------+-----------+----------------------+------------+";

        System.out.println("\n" + header);
        System.out.println(border);
        System.out.printf("| %-12s | %-10s | %-8s | %-9s | %-20s | %-10s |%n",
                "Date", "Start Time", "End Time", "Duration", "Category", "Status");
        System.out.println(border);

        if (list == null || list.isEmpty()) {
            System.out.printf("| %-84s |%n", truncate("No booked schedules for this trainer.", 84));
            System.out.println(border);
            return;
        }

        DateTimeFormatter dateFmt = DateTimeFormatter.ofPattern("MM-dd-yyyy");
        for (TrainingBooking b : list) {
            String dateStr = b.getBookingDate() != null ? b.getBookingDate().toLocalDate().format(dateFmt) : "-";
            String startStr = b.getStartTime() != null ? b.getStartTime().toString().substring(0, 5) : "-";
            String endStr = b.getEndTime() != null ? b.getEndTime().toString().substring(0, 5) : "-";
            String durationStr = b.getTotalMinutes() + " mins";
            System.out.printf("| %-12s | %-10s | %-8s | %-9s | %-20s | %-10s |%n",
                    dateStr,
                    startStr,
                    endStr,
                    truncate(durationStr, 9),
                    truncate(b.getCategory(), 20),
                    truncate(b.getStatus(), 10));
        }

        System.out.println(border);
    }

    public void displayAll() {
        printTable("----- Active Training Bookings -----", bookingService.getAllActive(),
                "No training bookings found.");
    }

    public void displayByUser(int userId) {
        printTable("----- My Personal Training Schedule -----", bookingService.getByUserId(userId),
                "You have no personal training schedules.");
    }

    private void handleMemberSchedule(int userId) {
        String searchKeyword = "";
        while (true) {
            clearScreen();
            List<TrainingBooking> fullList = bookingService.getByUserId(userId);
            if (fullList == null || fullList.isEmpty()) {
                printTable("----- My Personal Training Schedule -----", fullList,
                        "You have no personal training schedules.");
                pressEnterToContinue();
                return;
            }
            boolean filtering = !searchKeyword.isEmpty();
            List<TrainingBooking> displayed = filtering ? filterMemberBookings(fullList, searchKeyword) : fullList;
            String header = filtering
                    ? "----- Search My Personal Training Schedule (\"" + searchKeyword + "\") -----"
                    : "----- My Personal Training Schedule -----";
            String emptyMsg = filtering
                    ? "No matching personal training schedules found."
                    : "You have no personal training schedules.";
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

    private List<TrainingBooking> filterMemberBookings(List<TrainingBooking> list, String keyword) {
        List<TrainingBooking> matches = new ArrayList<>();
        if (list == null) {
            return matches;
        }
        String kw = keyword.toLowerCase();
        DateTimeFormatter usFmt = DateTimeFormatter.ofPattern("MM-dd-yyyy");
        for (TrainingBooking b : list) {
            String instructor = b.getInstructorName() != null ? b.getInstructorName().toLowerCase() : "";
            String category = b.getCategory() != null ? b.getCategory().toLowerCase() : "";
            String isoDate = b.getBookingDate() != null ? b.getBookingDate().toString().toLowerCase() : "";
            String usDate = b.getBookingDate() != null ? b.getBookingDate().toLocalDate().format(usFmt).toLowerCase() : "";
            String timeRange = b.getStartTime() != null && b.getEndTime() != null
                    ? b.getStartTime().toString().substring(0, 5) + "-" + b.getEndTime().toString().substring(0, 5)
                    : "";
            String durationStr = (b.getTotalMinutes() + " mins").toLowerCase();
            String totalStr = b.getTotalAmount() != null ? String.format("%.2f", b.getTotalAmount()) : "0.00";
            String status = b.getStatus() != null ? b.getStatus().toLowerCase() : "";
            if (String.valueOf(b.getId()).contains(kw)
                    || instructor.contains(kw)
                    || category.contains(kw)
                    || isoDate.contains(kw)
                    || usDate.contains(kw)
                    || timeRange.contains(kw)
                    || durationStr.contains(kw)
                    || totalStr.contains(kw)
                    || status.contains(kw)) {
                matches.add(b);
            }
        }
        return matches;
    }

    private void promptBookSession(int userId) {
        System.out.println("\n============================================================");
        System.out.println("              PERSONAL TRAINER TERMS & CONDITIONS");
        System.out.println("============================================================");
        System.out.println();
        System.out.println("  1. PAYMENT");
        System.out.println("     Full payment is required before a personal training");
        System.out.println("     booking can be confirmed. Payment will be deducted");
        System.out.println("     directly from the member's card wallet.");
        System.out.println();
        System.out.println("  2. BOOKING CONFIRMATION");
        System.out.println("     Personal training bookings are subject to instructor");
        System.out.println("     availability and schedule confirmation.");
        System.out.println();
        System.out.println("  3. NO CANCELLATION");
        System.out.println("     Once a personal training booking has been confirmed,");
        System.out.println("     it cannot be cancelled by the member.");
        System.out.println();
        System.out.println("  4. NO REFUNDS");
        System.out.println("     All confirmed personal training payments are");
        System.out.println("     non-refundable, including unused training sessions.");
        System.out.println();
        System.out.println("  5. NON-TRANSFERABLE");
        System.out.println("     Personal training sessions are exclusive to the");
        System.out.println("     registered member and cannot be transferred to");
        System.out.println("     another person.");
        System.out.println();
        System.out.println("  6. SCHEDULE COMMITMENT");
        System.out.println("     Members must attend their scheduled training sessions");
        System.out.println("     at the agreed date and time.");
        System.out.println();
        System.out.println("  7. LATE ARRIVAL");
        System.out.println("     Members who arrive late may have their training");
        System.out.println("     duration reduced. The instructor is not required");
        System.out.println("     to extend the scheduled session.");
        System.out.println();
        System.out.println("  8. MISSED SESSIONS");
        System.out.println("     Failure to attend a scheduled session without prior");
        System.out.println("     notice will be considered a missed session.");
        System.out.println("     Missed sessions are non-refundable and cannot be");
        System.out.println("     automatically rescheduled.");
        System.out.println();
        System.out.println("  9. INSTRUCTOR AVAILABILITY");
        System.out.println("     If an instructor becomes unavailable, PRESTIGE may");
        System.out.println("     arrange a replacement instructor or an alternative");
        System.out.println("     schedule with the member.");
        System.out.println();
        System.out.println("  10. POLICY COMPLIANCE");
        System.out.println("      Members must follow the instructor's guidance,");
        System.out.println("      gym safety procedures, and facility regulations");
        System.out.println("      throughout the training session.");
        System.out.println();
        System.out.println("============================================================");
        System.out.print("Do you agree and wish to proceed? (Y/N): ");
        if (!"Y".equalsIgnoreCase(scanner.nextLine().trim())) {
            System.out.println("Booking cancelled.");
            return;
        }

        ptView.displayAll();
        int ptId = promptForInt("Enter Personal Training Program ID to book (0 to cancel): ");
        if (ptId <= 0) {
            System.out.println("Booking cancelled.");
            return;
        }
        PersonalTraining pt = ptView.getProgramById(ptId);
        if (pt == null || pt.isArchived()) {
            System.out.println("Personal training program not found.");
            return;
        }

        Date bookingDate;
        Time startTime;
        Time endTime = null;
        while (true) {
            bookingDate = promptForDate("Enter booking date (MM-DD-YYYY or YYYY-MM-DD): ");
            while (true) {
                startTime = promptForTime("Enter start time (HH:MM): ");
                LocalTime startLocal = startTime.toLocalTime();
                if (!startLocal.isBefore(LocalTime.of(23, 0))) {
                    System.out.println("Validation Error: Start time must be before 23:00 (minimum session is 60 minutes).");
                    continue;
                }
                if (bookingService.hasScheduleConflict(
                        pt.getInstructorId(), bookingDate, startTime, Time.valueOf(startLocal.plusMinutes(1)))) {
                    if (promptYesNo("Do you want to choose another start time on this date? (Y/N): ")) {
                        continue;
                    }
                    startTime = null;
                    break;
                }
                endTime = promptEndTimeByMinutes(startTime);
                if (bookingService.hasScheduleConflict(pt.getInstructorId(), bookingDate, startTime, endTime)) {
                    if (promptYesNo("Do you want to choose another start time on this date? (Y/N): ")) {
                        continue;
                    }
                    startTime = null;
                    break;
                }
                break;
            }
            if (startTime != null) {
                break;
            }
            if (!promptYesNo("Do you want to choose another booking date? (Y/N): ")) {
                System.out.println("Booking cancelled.");
                return;
            }
        }

        if (purchaseHistoryService.bookTraining(userId, ptId, bookingDate, startTime, endTime)) {
            System.out.println("Personal training session booked and payment deducted (status: PENDING instructor approval)!");
        } else {
            System.out.println("Failed to book PT session.");
        }
    }

    private void promptCancelByUser(int userId) {
        displayByUser(userId);
        int id = promptForInt("Enter Booking ID to cancel: ");
        if (bookingService.cancelBooking(id)) {
            System.out.println("Booking cancelled.");
        } else {
            System.out.println("Failed to cancel booking.");
        }
    }

    private void promptUpdateStatus() {
        displayAll();
        int id = promptForInt("Enter booking ID: ");
        System.out.print("Enter new status (PENDING / CONFIRMED / CANCELLED / COMPLETED): ");
        String status = scanner.nextLine();
        if (bookingService.updateStatus(id, status)) {
            System.out.println("Booking status updated.");
        }
    }

    private void promptCancel() {
        displayAll();
        int id = promptForInt("Enter booking ID to cancel: ");
        if (bookingService.cancelBooking(id)) {
            System.out.println("Booking cancelled.");
        }
    }

    private void promptArchive() {
        displayAll();
        int id = promptForInt("Enter booking ID to archive: ");
        System.out.print("Confirm archive booking ID " + id + "? (Y/N): ");
        if (!"Y".equalsIgnoreCase(scanner.nextLine().trim())) {
            System.out.println("Archive cancelled.");
            return;
        }
        if (bookingService.archive(id)) {
            System.out.println("Booking archived.");
        }
    }

    private void promptRestore() {
        List<TrainingBooking> archived = bookingService.getAllArchived();
        printTable("----- Archived Training Bookings -----", archived, "No archived bookings.");
        if (archived == null || archived.isEmpty())
            return;
        int id = promptForInt("Enter booking ID to restore: ");
        if (bookingService.restore(id)) {
            System.out.println("Booking restored.");
        }
    }

    private void promptDelete() {
        displayAll();
        int id = promptForInt("Enter booking ID to delete: ");
        System.out.print("Are you sure? This cannot be undone. (Y/N): ");
        if (!"Y".equalsIgnoreCase(scanner.nextLine().trim())) {
            System.out.println("Delete cancelled.");
            return;
        }
        if (bookingService.delete(id)) {
            System.out.println("Booking deleted.");
        }
    }

    private void printTable(String header, List<TrainingBooking> list, String emptyMsg) {
        String border = "+------+------------------+------------------+----------------------+--------------+---------------+-----------+----------+------------+";

        System.out.println("\n" + header);
        System.out.println(border);
        System.out.printf("| %-4s | %-16s | %-16s | %-20s | %-12s | %-13s | %-9s | %-8s | %-10s |%n",
                "ID", "Member", "Instructor", "Category", "Date", "Time", "Duration", "Total", "Status");
        System.out.println(border);

        if (list == null || list.isEmpty()) {
            System.out.printf("| %-132s |%n", truncate(emptyMsg, 132));
            System.out.println(border);
            return;
        }

        for (TrainingBooking b : list) {
            String timeRange = b.getStartTime() != null && b.getEndTime() != null
                    ? b.getStartTime().toString().substring(0, 5) + "-" + b.getEndTime().toString().substring(0, 5)
                    : "-";
            String durationStr = b.getTotalMinutes() + " mins";
            BigDecimal total = b.getTotalAmount() != null ? b.getTotalAmount() : BigDecimal.ZERO;
            System.out.printf("| %-4d | %-16s | %-16s | %-20s | %-12s | %-13s | %-9s | %-8s | %-10s |%n",
                    b.getId(),
                    truncate(b.getMemberName(), 16),
                    truncate(b.getInstructorName(), 16),
                    truncate(b.getCategory(), 20),
                    b.getBookingDate() != null ? b.getBookingDate().toString() : "-",
                    timeRange,
                    truncate(durationStr, 9),
                    String.format("%.2f", total),
                    truncate(b.getStatus(), 10));
        }

        System.out.println(border);
    }

    private String truncate(String text, int maxLength) {
        if (text == null)
            return "";
        if (text.length() <= maxLength)
            return text;
        if (maxLength <= 3)
            return text.substring(0, maxLength);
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

    private Date promptForDate(String msg) {
        DateTimeFormatter usFmt = DateTimeFormatter.ofPattern("MM-dd-yyyy");
        while (true) {
            System.out.print(msg);
            String raw = scanner.nextLine().trim();
            LocalDate parsed = null;
            try {
                parsed = LocalDate.parse(raw);
            } catch (DateTimeParseException e1) {
                try {
                    parsed = LocalDate.parse(raw, usFmt);
                } catch (DateTimeParseException e2) {
                    System.out.println("Invalid date format. Use MM-DD-YYYY or YYYY-MM-DD.");
                    continue;
                }
            }
            if (!parsed.isAfter(LocalDate.now())) {
                System.out.println("Validation Error: Booking date must be a future date (not today or in the past).");
                continue;
            }
            return Date.valueOf(parsed);
        }
    }

    private Time promptEndTimeByMinutes(Time startTime) {
        LocalTime startLocal = startTime.toLocalTime();
        while (true) {
            System.out.print("Enter duration in minutes (e.g. 60, 90): ");
            try {
                int minutes = Integer.parseInt(scanner.nextLine().trim());
                if (minutes < 60) {
                    System.out.println("Validation Error: Minimum booking duration is 60 minutes.");
                    continue;
                }
                if (startLocal.toSecondOfDay() + (long) minutes * 60 >= 86400) {
                    System.out.println(
                            "Validation Error: Session cannot extend past midnight (23:59). Try fewer minutes.");
                    continue;
                }
                Time endTime = Time.valueOf(startLocal.plusMinutes(minutes));
                System.out.println("End Time: " + endTime.toString().substring(0, 5));
                return endTime;
            } catch (NumberFormatException e) {
                System.out.println("Invalid number. Try again.");
            }
        }
    }

    private Time promptForTime(String msg) {
        while (true) {
            System.out.print(msg);
            String raw = scanner.nextLine().trim();
            if (raw.matches("\\d{2}:\\d{2}"))
                raw += ":00";
            try {
                return Time.valueOf(raw);
            } catch (IllegalArgumentException e) {
                System.out.println("Invalid time format. Use HH:MM (e.g. 08:00).");
            }
        }
    }

    private boolean promptYesNo(String msg) {
        System.out.print(msg);
        return "Y".equalsIgnoreCase(scanner.nextLine().trim());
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
