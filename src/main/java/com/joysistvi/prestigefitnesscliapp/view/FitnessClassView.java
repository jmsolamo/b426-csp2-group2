package com.joysistvi.prestigefitnesscliapp.view;

import com.joysistvi.prestigefitnesscliapp.model.ClassParticipant;
import com.joysistvi.prestigefitnesscliapp.model.FitnessClass;
import com.joysistvi.prestigefitnesscliapp.model.MembershipCard;
import com.joysistvi.prestigefitnesscliapp.model.PurchaseHistory;
import com.joysistvi.prestigefitnesscliapp.model.User;
import com.joysistvi.prestigefitnesscliapp.service.ClassParticipantService;
import com.joysistvi.prestigefitnesscliapp.service.FitnessClassService;
import com.joysistvi.prestigefitnesscliapp.service.MembershipCardService;
import com.joysistvi.prestigefitnesscliapp.service.PurchaseHistoryService;
import com.joysistvi.prestigefitnesscliapp.service.UserService;

import java.math.BigDecimal;
import java.sql.Date;
import java.sql.Time;
import java.time.Duration;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Scanner;
import java.util.Set;

public class FitnessClassView {

    private final FitnessClassService classService;
    private final ClassParticipantService cpService;
    private final UserService userService;
    private final PurchaseHistoryService purchaseHistoryService;
    private final MembershipCardService membershipCardService;
    private final Scanner scanner;

    public FitnessClassView(FitnessClassService classService, ClassParticipantService cpService,
                            UserService userService, PurchaseHistoryService purchaseHistoryService,
                            MembershipCardService membershipCardService, Scanner scanner) {
        this.classService = classService;
        this.cpService = cpService;
        this.userService = userService;
        this.purchaseHistoryService = purchaseHistoryService;
        this.membershipCardService = membershipCardService;
        this.scanner = scanner;
    }

    public void handleMemberMenu(User member, ClassParticipantView classParticipantView) {
        while (true) {
            clearScreen();
            System.out.println("\n========================================");
            System.out.println("            FITNESS CLASS");
            System.out.println("========================================");
            System.out.println();
            System.out.println("  [1] My Fitness Class Schedule");
            System.out.println("  [2] Browse Fitness Class");
            System.out.println("  [3] Enroll Fitness Class");
            System.out.println();
            System.out.println("  [0] Back");
            System.out.println();
            if (classParticipantView.hasPendingRescheduledClasses(member.getId())) {
                System.out.println("  [!] You have rescheduled class(es) awaiting approval in [1].");
            }
            System.out.println("----------------------------------------");

            int choice = promptForInt("Enter your choice: ");
            switch (choice) {
                case 1 -> classParticipantView.handleMemberSchedule(member.getId());
                case 2 -> displayAvailableClasses(member.getId());
                case 3 -> {
                    System.out.println("\n============================================================");
                    System.out.println("              FITNESS CLASS TERMS & CONDITIONS");
                    System.out.println("============================================================");
                    System.out.println();
                    System.out.println("  1. PAYMENT");
                    System.out.println("     Class fees are automatically deducted from the");
                    System.out.println("     member's card wallet upon booking confirmation.");
                    System.out.println();
                    System.out.println("  2. SLOT RESERVATION");
                    System.out.println("     Bookings are subject to class capacity and availability.");
                    System.out.println();
                    System.out.println("  3. CANCELLATION");
                    System.out.println("     Members cannot cancel or withdraw once a booking is");
                    System.out.println("     confirmed.");
                    System.out.println();
                    System.out.println("  4. NO-SHOW");
                    System.out.println("     Members who fail to attend forfeit their payment.");
                    System.out.println();
                    System.out.println("  5. GYM CANCELLATION");
                    System.out.println("     If the admin or instructor cancels the class, the");
                    System.out.println("     deducted amount will be refunded to the member's");
                    System.out.println("     card wallet.");
                    System.out.println();
                    System.out.println("  6. ATTENDANCE");
                    System.out.println("     Members must arrive at least 10 minutes before the");
                    System.out.println("     scheduled class.");
                    System.out.println();
                    System.out.println("============================================================");
                    System.out.print("Do you agree and wish to proceed? (Y/N): ");
                    if (!"Y".equalsIgnoreCase(scanner.nextLine().trim())) {
                        System.out.println("Enrollment cancelled.");
                        pressEnterToContinue();
                        break;
                    }
                    List<FitnessClass> available = showActiveClasses(member.getId());
                    if (available == null || available.isEmpty()) {
                        pressEnterToContinue();
                        break;
                    }
                    int classId = promptForInt("\nEnter Fitness Class ID to enroll (0 to cancel): ");
                    if (classId > 0) {
                        if (purchaseHistoryService.enrollInClass(member.getId(), classId)) {
                            System.out.println("\nSuccessfully enrolled and payment deducted!");
                            printClassEnrollmentReceipt(member, classId);
                        }
                    } else {
                        System.out.println("Enrollment cancelled.");
                    }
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

    private void printClassEnrollmentReceipt(User member, int classId) {
        FitnessClass fc = classService.getClassById(classId);
        MembershipCard card = membershipCardService.getActiveCardByUserId(member.getId());
        DateTimeFormatter dateFmt = DateTimeFormatter.ofPattern("MM-dd-yyyy");
        DateTimeFormatter timeFmt = DateTimeFormatter.ofPattern("HH:mm:ss");
        String refNo = "N/A";
        String txDate = "N/A";
        String txTime = "N/A";
        double amountPaid = fc != null && fc.getClassFee() != null ? fc.getClassFee().doubleValue() : 0.0;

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

        String schedDate = fc != null && fc.getScheduleDate() != null
                ? fc.getScheduleDate().toLocalDate().format(dateFmt) : "N/A";
        String timeRange = (fc != null && fc.getStartTime() != null && fc.getEndTime() != null)
                ? fc.getStartTime().toString().substring(0, 5) + " - " + fc.getEndTime().toString().substring(0, 5)
                : "N/A";

        System.out.println("\n============================================");
        System.out.println("  PRESTIGE FITNESS CLASS OFFICIAL RECEIPT");
        System.out.println("============================================");
        System.out.printf("  Reference No        : %s%n", refNo);
        System.out.printf("  Name                : %s%n", member.getFullName());
        if (card != null) {
            System.out.printf("  Membership Card no. : %s%n", card.getCardNo());
        }
        if (fc != null) {
            System.out.printf("  Class Name          : %s (%s)%n", fc.getClassName(), fc.getCategory());
            System.out.printf("  Instructor          : %s%n", fc.getInstructorName() != null ? fc.getInstructorName() : "N/A");
            System.out.printf("  Schedule Date       : %s%n", schedDate);
            System.out.printf("  Time                : %s%n", timeRange);
        }
        System.out.println("----------------------------------------");
        System.out.printf("  Amount Paid         : PHP %.2f%n", amountPaid);
        if (card != null && card.getBalance() != null) {
            System.out.printf("  Remaining Balance   : PHP %.2f%n", card.getBalance());
        }
        System.out.printf("  Date                : %s%n", txDate);
        System.out.printf("  Time                : %s%n", txTime);
        System.out.println("========================================");
    }

    public List<FitnessClass> showActiveClasses(int userId) {
        List<FitnessClass> classes = getAvailableClasses(userId);
        printMemberTable("----- Enroll Fitness Class -----", classes, "No upcoming fitness classes available.");
        return classes;
    }

    public void displayAvailableClasses(int userId) {
        String searchKeyword = "";
        while (true) {
            clearScreen();
            List<FitnessClass> fullList = getAvailableClasses(userId);
            if (fullList == null || fullList.isEmpty()) {
                printMemberTable("----- Browse Fitness Class -----", fullList, "No upcoming fitness classes available.");
                pressEnterToContinue();
                return;
            }
            boolean filtering = !searchKeyword.isEmpty();
            List<FitnessClass> displayed = filtering ? filterAvailableClasses(fullList, searchKeyword) : fullList;
            String header = filtering
                    ? "----- Search Browse Fitness Class (\"" + searchKeyword + "\") -----"
                    : "----- Browse Fitness Class -----";
            String emptyMsg = filtering ? "No matching fitness classes found." : "No upcoming fitness classes available.";
            printMemberTable(header, displayed, emptyMsg);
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

    private List<FitnessClass> filterAvailableClasses(List<FitnessClass> list, String keyword) {
        List<FitnessClass> matches = new ArrayList<>();
        if (list == null) {
            return matches;
        }
        String kw = keyword.toLowerCase();
        DateTimeFormatter dateFormatter = DateTimeFormatter.ofPattern("MM-dd-yyyy");
        for (FitnessClass fc : list) {
            String className = fc.getClassName() != null ? fc.getClassName().toLowerCase() : "";
            String category = fc.getCategory() != null ? fc.getCategory().toLowerCase() : "";
            String description = fc.getDescription() != null ? fc.getDescription().toLowerCase() : "";
            String instructor = fc.getInstructorName() != null ? fc.getInstructorName().toLowerCase() : "";
            String feeStr = fc.getClassFee() != null ? String.format("%.2f", fc.getClassFee()) : "0.00";
            String dateStr = fc.getScheduleDate() != null ? fc.getScheduleDate().toLocalDate().format(dateFormatter).toLowerCase() : "";
            String isoDate = fc.getScheduleDate() != null ? fc.getScheduleDate().toString().toLowerCase() : "";
            String startStr = fc.getStartTime() != null ? fc.getStartTime().toString().substring(0, 5) : "";
            String endStr = fc.getEndTime() != null ? fc.getEndTime().toString().substring(0, 5) : "";
            String durationStr = (fc.getDurationMinutes() + " mins").toLowerCase();
            String status = fc.getStatus() != null ? fc.getStatus().toLowerCase() : "";
            if (String.valueOf(fc.getId()).contains(kw)
                    || className.contains(kw)
                    || category.contains(kw)
                    || description.contains(kw)
                    || instructor.contains(kw)
                    || feeStr.contains(kw)
                    || dateStr.contains(kw)
                    || isoDate.contains(kw)
                    || startStr.contains(kw)
                    || endStr.contains(kw)
                    || durationStr.contains(kw)
                    || status.contains(kw)) {
                matches.add(fc);
            }
        }
        return matches;
    }

    private List<FitnessClass> getAvailableClasses(int userId) {
        Set<Integer> enrolledClassIds = new HashSet<>();
        List<ClassParticipant> enrollments = cpService.findByUserId(userId);
        if (enrollments != null) {
            for (ClassParticipant cp : enrollments) {
                if (!"CANCELLED".equalsIgnoreCase(cp.getStatus())) {
                    enrolledClassIds.add(cp.getFitnessClassId());
                }
            }
        }

        List<FitnessClass> all = classService.getAllActiveClasses();
        java.util.List<FitnessClass> available = new java.util.ArrayList<>();
        if (all != null) {
            for (FitnessClass fc : all) {
                if (("UPCOMING".equalsIgnoreCase(fc.getStatus()) || "RESCHED".equalsIgnoreCase(fc.getStatus()))
                        && !enrolledClassIds.contains(fc.getId())) {
                    available.add(fc);
                }
            }
        }
        return available;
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
            System.out.println("        FITNESS CLASS MANAGEMENT");
            System.out.println("========================================");
            System.out.println(isInstructor ? "1. Show My Fitness Classes" : "1. View All Active Fitness Classes");
            System.out.println("2. Create Fitness Classes");
            System.out.println("3. Update Fitness Classes");
            System.out.println("4. Search Fitness Classes");
            System.out.println("5. Archive Fitness Classes");
            System.out.println("6. Restore Fitness Classes");
            System.out.println("7. Delete Fitness Classes");
            System.out.println("0. Back");

            int choice = promptForInt("Enter your choice: ");
            switch (choice) {
                case 1 -> displayAllActive(scopedInstructorId);
                case 2 -> promptCreateClass(scopedInstructorId);
                case 3 -> promptUpdateClass(scopedInstructorId);
                case 4 -> promptSearch(scopedInstructorId);
                case 5 -> promptArchive(scopedInstructorId);
                case 6 -> promptRestore(scopedInstructorId);
                case 7 -> promptDelete(scopedInstructorId);
                case 0 -> { return; }
                default -> {
                    System.out.println("Invalid option. Please try again.");
                    pressEnterToContinue();
                }
            }
        }
    }

    public void displayAllActive() {
        displayAllActive(null);
    }

    private void displayAllActive(Integer scopedInstructorId) {
        showActiveTable(scopedInstructorId);
        pressEnterToContinue();
    }

    private List<FitnessClass> showActiveTable(Integer scopedInstructorId) {
        List<FitnessClass> classes = scopedInstructorId == null
                ? classService.getAllActiveClasses()
                : classService.getClassesByInstructorId(scopedInstructorId);
        String header = scopedInstructorId == null
                ? "----- Active Fitness Classes -----"
                : "----- My Fitness Classes -----";
        String emptyMsg = scopedInstructorId == null
                ? "No active fitness classes found."
                : "No fitness classes found.";
        printTable(header, classes, emptyMsg);
        return classes != null ? classes : List.of();
    }

    private FitnessClass findScopedClass(int id, Integer scopedInstructorId) {
        FitnessClass fc = classService.getClassById(id);
        if (fc == null || (scopedInstructorId != null && fc.getInstructorId() != scopedInstructorId)) {
            System.out.println("Class not found.");
            return null;
        }
        return fc;
    }

    private List<FitnessClass> filterByInstructor(List<FitnessClass> list, Integer scopedInstructorId) {
        if (list == null) {
            return List.of();
        }
        if (scopedInstructorId == null) {
            return list;
        }
        List<FitnessClass> filtered = new ArrayList<>();
        for (FitnessClass fc : list) {
            if (fc.getInstructorId() == scopedInstructorId) {
                filtered.add(fc);
            }
        }
        return filtered;
    }

    private void promptCreateClass(Integer scopedInstructorId) {
        int instructorId;
        if (scopedInstructorId == null) {
            List<User> instructors = showInstructorsTable();
            if (instructors.isEmpty()) {
                pressEnterToContinue();
                return;
            }
            System.out.println("\n----- Create Fitness Class -----");
            while (true) {
                instructorId = promptForInt("Enter Instructor ID: ");
                User instructor = userService.findById(instructorId);
                if (instructor != null && !instructor.isArchived() && "INSTRUCTOR".equalsIgnoreCase(instructor.getRole())) {
                    break;
                }
                System.out.println("Invalid Instructor ID. Please enter an ID from the instructors table.");
            }
        } else {
            instructorId = scopedInstructorId;
            System.out.println("\n----- Create Fitness Class -----");
        }
        System.out.print("Enter Class Name: ");
        String name = scanner.nextLine();
        System.out.print("Enter Category: ");
        String category = scanner.nextLine();
        System.out.print("Enter Description: ");
        String description = scanner.nextLine();
        BigDecimal fee = promptForDecimal("Enter Class Fee: ");
        int capacity = promptForInt("Enter Capacity: ");
        Date scheduleDate;
        DateTimeFormatter dateFormatter = DateTimeFormatter.ofPattern("MM-dd-yyyy");
        while (true) {
            System.out.print("Enter Schedule Date (MM-DD-YYYY): ");
            String dateStr = scanner.nextLine().trim();
            try {
                LocalDate parsedDate = LocalDate.parse(dateStr, dateFormatter);
                if (!parsedDate.isAfter(LocalDate.now())) {
                    System.out.println("Schedule date must be a future date (not today or in the past).");
                    continue;
                }
                scheduleDate = Date.valueOf(parsedDate);
                break;
            } catch (DateTimeParseException e) {
                System.out.println("Invalid date format. Use MM-DD-YYYY.");
            }
        }
        Time startTime;
        Time endTime;
        int duration;
        while (true) {
            while (true) {
                startTime = promptValidTime("Enter Start Time (HH:MM): ");
                if (classService.hasScheduleConflict(instructorId, scheduleDate, startTime, 1, -1)) {
                    System.out.println("Please enter a non-conflicting start time.");
                    continue;
                }
                break;
            }
            endTime = promptValidTime("Enter End Time (HH:MM): ");
            if (!endTime.after(startTime)) {
                System.out.println("Validation Error: End time must be after start time. Please try again.");
                continue;
            }
            duration = (int) Duration.between(startTime.toLocalTime(), endTime.toLocalTime()).toMinutes();
            if (duration <= 0) {
                System.out.println("Validation Error: Duration must be greater than 0. Please try again.");
                continue;
            }
            if (classService.hasScheduleConflict(instructorId, scheduleDate, startTime, duration, -1)) {
                System.out.println("Please enter a non-conflicting schedule time.");
                continue;
            }
            break;
        }

        if (classService.createClass(instructorId, name, category, description,
                duration, fee, capacity, scheduleDate, startTime, endTime)) {
            System.out.println("Fitness class created successfully (Duration: " + duration + " mins).");
        } else {
            System.out.println("Failed to create fitness class.");
        }
        pressEnterToContinue();
    }

    private Time promptValidTime(String prompt) {
        while (true) {
            System.out.print(prompt);
            String input = scanner.nextLine().trim();
            try {
                return Time.valueOf(input + ":00");
            } catch (IllegalArgumentException e) {
                System.out.println("Invalid time format. Use HH:MM (e.g. 08:00).");
            }
        }
    }

    private void promptUpdateClass(Integer scopedInstructorId) {
        if (showActiveTable(scopedInstructorId).isEmpty()) {
            pressEnterToContinue();
            return;
        }
        System.out.println("\n----- Update Fitness Class -----");
        int id = promptForInt("Enter Class ID to update: ");

        FitnessClass existing = findScopedClass(id, scopedInstructorId);
        if (existing == null) {
            pressEnterToContinue();
            return;
        }

        System.out.println("\nLeave blank to keep current value.");
        int instructorId;
        if (scopedInstructorId == null) {
            while (true) {
                instructorId = promptOptionalInt("Instructor ID [" + existing.getInstructorId() + "]: ", existing.getInstructorId());
                User instructor = userService.findById(instructorId);
                if (instructor != null && !instructor.isArchived() && "INSTRUCTOR".equalsIgnoreCase(instructor.getRole())) {
                    break;
                }
                System.out.println("Invalid Instructor ID. Please enter an active instructor ID.");
            }
        } else {
            instructorId = scopedInstructorId;
        }

        System.out.print("Class Name [" + existing.getClassName() + "]: ");
        String name = scanner.nextLine();
        if (name.trim().isEmpty()) name = existing.getClassName();

        System.out.print("Category [" + existing.getCategory() + "]: ");
        String category = scanner.nextLine();
        if (category.trim().isEmpty()) category = existing.getCategory();

        System.out.print("Description [" + existing.getDescription() + "]: ");
        String desc = scanner.nextLine();
        if (desc.trim().isEmpty()) desc = existing.getDescription();

        BigDecimal fee = promptOptionalDecimal("Class Fee [" + existing.getClassFee() + "]: ", existing.getClassFee());
        int capacity = promptOptionalInt("Capacity [" + existing.getCapacity() + "]: ", existing.getCapacity());
        if (capacity <= 0) capacity = existing.getCapacity();

        DateTimeFormatter dateFormatter = DateTimeFormatter.ofPattern("MM-dd-yyyy");
        String currentDateStr = existing.getScheduleDate() != null
                ? existing.getScheduleDate().toLocalDate().format(dateFormatter) : "";
        Date scheduleDate;
        while (true) {
            System.out.print("Schedule Date [" + currentDateStr + "] (MM-DD-YYYY): ");
            String dateStr = scanner.nextLine().trim();
            if (dateStr.isEmpty()) {
                scheduleDate = existing.getScheduleDate();
                break;
            }
            try {
                LocalDate parsedDate = LocalDate.parse(dateStr, dateFormatter);
                if (!parsedDate.isAfter(LocalDate.now())) {
                    System.out.println("Schedule date must be a future date (not today or in the past).");
                    continue;
                }
                scheduleDate = Date.valueOf(parsedDate);
                break;
            } catch (DateTimeParseException e) {
                System.out.println("Invalid date format. Use MM-DD-YYYY.");
            }
        }

        String currentStartStr = existing.getStartTime() != null ? existing.getStartTime().toString().substring(0, 5) : "";
        String currentEndStr = existing.getEndTime() != null ? existing.getEndTime().toString().substring(0, 5) : "";
        Time startTime;
        Time endTime;
        int duration;
        while (true) {
            while (true) {
                startTime = promptOptionalTime("Start Time [" + currentStartStr + "] (HH:MM): ", existing.getStartTime());
                if (classService.hasScheduleConflict(instructorId, scheduleDate, startTime, 1, id)) {
                    System.out.println("Please enter a non-conflicting start time.");
                    continue;
                }
                break;
            }
            endTime = promptOptionalTime("End Time [" + currentEndStr + "] (HH:MM): ", existing.getEndTime());
            if (!endTime.after(startTime)) {
                System.out.println("Validation Error: End time must be after start time. Please try again.");
                continue;
            }
            duration = (int) Duration.between(startTime.toLocalTime(), endTime.toLocalTime()).toMinutes();
            if (duration <= 0) {
                System.out.println("Validation Error: Duration must be greater than 0. Please try again.");
                continue;
            }
            if (classService.hasScheduleConflict(instructorId, scheduleDate, startTime, duration, id)) {
                System.out.println("Please enter a non-conflicting schedule time.");
                continue;
            }
            break;
        }

        String status = existing.getStatus();
        while (true) {
            System.out.println("\nStatus [" + existing.getStatus() + "]:");
            System.out.println("1. Cancel");
            System.out.println("2. Resched");
            System.out.print("Choose status (leave blank to keep current): ");
            String statusChoice = scanner.nextLine().trim();
            if (statusChoice.isEmpty()) {
                break;
            } else if ("1".equals(statusChoice)) {
                status = "CANCELLED";
                break;
            } else if ("2".equals(statusChoice)) {
                status = "RESCHED";
                break;
            } else {
                System.out.println("Invalid choice. Enter 1, 2, or press Enter to keep current status.");
            }
        }

        if (classService.updateClass(id, instructorId, name, category, desc,
                duration, fee, capacity, scheduleDate, startTime, endTime, status)) {
            System.out.println("Fitness class updated successfully (Duration: " + duration + " mins).");
        } else {
            System.out.println("Failed to update fitness class.");
        }
        pressEnterToContinue();
    }

    private void promptSearch(Integer scopedInstructorId) {
        System.out.print("\nEnter search keyword: ");
        String keyword = scanner.nextLine();
        List<FitnessClass> results = filterByInstructor(classService.searchClasses(keyword), scopedInstructorId);
        printTable("----- Search Results -----", results, "No matching classes found.");
        pressEnterToContinue();
    }

    private void promptArchive(Integer scopedInstructorId) {
        if (showActiveTable(scopedInstructorId).isEmpty()) {
            pressEnterToContinue();
            return;
        }
        int id = promptForInt("\nEnter Class ID to archive: ");
        if (findScopedClass(id, scopedInstructorId) == null) {
            pressEnterToContinue();
            return;
        }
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

    private void promptRestore(Integer scopedInstructorId) {
        List<FitnessClass> archived = filterByInstructor(classService.getAllArchivedClasses(), scopedInstructorId);
        printTable("----- Archived Fitness Classes -----", archived, "No archived classes found.");
        if (archived.isEmpty()) {
            pressEnterToContinue();
            return;
        }

        int id = promptForInt("Enter Class ID to restore: ");
        if (findScopedClass(id, scopedInstructorId) == null) {
            pressEnterToContinue();
            return;
        }
        if (classService.restoreClass(id)) {
            System.out.println("Class restored successfully.");
        } else {
            System.out.println("Failed to restore class.");
        }
        pressEnterToContinue();
    }

    private void promptDelete(Integer scopedInstructorId) {
        if (showActiveTable(scopedInstructorId).isEmpty()) {
            pressEnterToContinue();
            return;
        }
        int id = promptForInt("\nEnter Class ID to delete permanently: ");
        if (findScopedClass(id, scopedInstructorId) == null) {
            pressEnterToContinue();
            return;
        }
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
        String border = "+------+--------------------+--------------+------------------------+-----------------+-------------------+----------------+------------+------------+----------+-----------+------------+";

        System.out.println("\n" + header);
        System.out.println(border);
        System.out.printf("| %-4s | %-18s | %-12s | %-22s | %-15s | %-17s | %-14s | %-10s | %-10s | %-8s | %-9s | %-10s |%n",
                "ID", "Class Name", "Category", "Description", "Instructor", "Participation Fee", "Available Slot", "Date", "Start Time", "End Time", "Duration", "Status");
        System.out.println(border);

        if (classes == null || classes.isEmpty()) {
            System.out.printf("| %-182s |%n", truncate(emptyMsg, 182));
            System.out.println(border);
            return;
        }

        DateTimeFormatter dateFormatter = DateTimeFormatter.ofPattern("MM-dd-yyyy");
        for (FitnessClass fc : classes) {
            String dateStr = fc.getScheduleDate() != null ? fc.getScheduleDate().toLocalDate().format(dateFormatter) : "N/A";
            String startStr = fc.getStartTime() != null ? fc.getStartTime().toString().substring(0, 5) : "N/A";
            String endStr = fc.getEndTime() != null ? fc.getEndTime().toString().substring(0, 5) : "N/A";
            String durationStr = fc.getDurationMinutes() + " mins";
            String slotStr = classService.getAvailableSlots(fc.getId()) + "/" + fc.getCapacity();
            System.out.printf("| %-4d | %-18s | %-12s | %-22s | %-15s | %-17s | %-14s | %-10s | %-10s | %-8s | %-9s | %-10s |%n",
                    fc.getId(),
                    truncate(fc.getClassName(), 18),
                    truncate(fc.getCategory(), 12),
                    truncate(fc.getDescription(), 22),
                    truncate(fc.getInstructorName() != null ? fc.getInstructorName() : "N/A", 15),
                    fc.getClassFee() != null ? String.format("%.2f", fc.getClassFee()) : "0.00",
                    truncate(slotStr, 14),
                    dateStr,
                    startStr,
                    endStr,
                    truncate(durationStr, 9),
                    truncate(fc.getStatus(), 10));
        }

        System.out.println(border);
    }

    private void printMemberTable(String header, List<FitnessClass> classes, String emptyMsg) {
        String border = "+------+--------------------+--------------+------------------------+-----------------+-------------------+----------------+------------+------------+----------+-----------+";

        System.out.println("\n" + header);
        System.out.println(border);
        System.out.printf("| %-4s | %-18s | %-12s | %-22s | %-15s | %-17s | %-14s | %-10s | %-10s | %-8s | %-9s |%n",
                "ID", "Class Name", "Category", "Description", "Instructor", "Participation Fee", "Available Slot", "Date", "Start Time", "End Time", "Duration");
        System.out.println(border);

        if (classes == null || classes.isEmpty()) {
            System.out.printf("| %-169s |%n", truncate(emptyMsg, 169));
            System.out.println(border);
            return;
        }

        DateTimeFormatter dateFormatter = DateTimeFormatter.ofPattern("MM-dd-yyyy");
        for (FitnessClass fc : classes) {
            String dateStr = fc.getScheduleDate() != null ? fc.getScheduleDate().toLocalDate().format(dateFormatter) : "N/A";
            String startStr = fc.getStartTime() != null ? fc.getStartTime().toString().substring(0, 5) : "N/A";
            String endStr = fc.getEndTime() != null ? fc.getEndTime().toString().substring(0, 5) : "N/A";
            String durationStr = fc.getDurationMinutes() + " mins";
            String slotStr = classService.getAvailableSlots(fc.getId()) + "/" + fc.getCapacity();
            System.out.printf("| %-4d | %-18s | %-12s | %-22s | %-15s | %-17s | %-14s | %-10s | %-10s | %-8s | %-9s |%n",
                    fc.getId(),
                    truncate(fc.getClassName(), 18),
                    truncate(fc.getCategory(), 12),
                    truncate(fc.getDescription(), 22),
                    truncate(fc.getInstructorName() != null ? fc.getInstructorName() : "N/A", 15),
                    fc.getClassFee() != null ? String.format("%.2f", fc.getClassFee()) : "0.00",
                    truncate(slotStr, 14),
                    dateStr,
                    startStr,
                    endStr,
                    truncate(durationStr, 9));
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

    private Time promptOptionalTime(String prompt, Time defaultVal) {
        while (true) {
            System.out.print(prompt);
            String input = scanner.nextLine().trim();
            if (input.isEmpty()) {
                return defaultVal;
            }
            try {
                return Time.valueOf(input + ":00");
            } catch (IllegalArgumentException e) {
                System.out.println("Invalid time format. Use HH:MM (e.g. 08:00).");
            }
        }
    }

    private int promptOptionalInt(String prompt, int defaultVal) {
        while (true) {
            System.out.print(prompt);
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

    private BigDecimal promptOptionalDecimal(String prompt, BigDecimal defaultVal) {
        while (true) {
            System.out.print(prompt);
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
