package com.joysistvi.prestigefitnesscliapp.view;

import com.joysistvi.prestigefitnesscliapp.model.User;
import com.joysistvi.prestigefitnesscliapp.service.UserService;

import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

public class UserView {

    private final UserService userService;
    private final Scanner scanner;

    public UserView(UserService userService, Scanner scanner) {
        this.userService = userService;
        this.scanner = scanner;
    }

    public User showLoginPrompt() {
        System.out.println("\n----- User Login -----");
        System.out.print("Enter Username: ");
        String username = scanner.nextLine();
        System.out.print("Enter Password: ");
        String password = scanner.nextLine();

        User user = userService.login(username, password);
        if (user != null) {
            System.out.println("\nLogin successful! Welcome, " + user.getFullName()
                    + " (" + user.getRole() + ")");
        }
        return user;
    }

    public boolean showRegisterPrompt() {
        System.out.println("\n----- Member Registration -----");
        System.out.print("Enter First Name: ");
        String firstName = scanner.nextLine();
        System.out.print("Enter Last Name: ");
        String lastName = scanner.nextLine();
        String username = promptUniqueUsername();
        String email = promptUniqueEmail();
        System.out.print("Enter Password (min 6 chars): ");
        String password = scanner.nextLine();

        boolean success = userService.registerMember(firstName, lastName, username, email, password);
        if (success) {
            System.out.println("Registration successful! You can now log in.");
        }
        return success;
    }

    public void handleAdminUserMenu() {
        while (true) {
            clearScreen();
            System.out.println("\n========================================");
            System.out.println("          MEMBERS MANAGEMENT");
            System.out.println("========================================");
            System.out.println();
            System.out.println("  [1] Member Management");
            System.out.println("  [2] Instructor Management");
            System.out.println();
            System.out.println("  [0] Back");
            System.out.println();
            System.out.println("----------------------------------------");

            int choice = promptForInt("Enter your choice: ");
            switch (choice) {
                case 1 -> handleRoleMenu("MEMBER", "Member");
                case 2 -> handleRoleMenu("INSTRUCTOR", "Instructor");
                case 0 -> { return; }
                default -> {
                    System.out.println("Invalid option.");
                    pressEnterToContinue();
                }
            }
        }
    }

    private void handleRoleMenu(String role, String label) {
        while (true) {
            clearScreen();
            System.out.println("\n========================================");
            System.out.println("       " + label.toUpperCase() + " MANAGEMENT");
            System.out.println("========================================");
            System.out.println();
            System.out.println("  [1] View All Active " + label + "s");
            System.out.println("  [2] Create " + label + " Account");
            System.out.println("  [3] Search " + label + "s");
            System.out.println("  [4] Archive " + label);
            System.out.println("  [5] Restore " + label);
            System.out.println("  [6] Delete " + label);
            System.out.println();
            System.out.println("  [0] Back");
            System.out.println();
            System.out.println("----------------------------------------");

            int choice = promptForInt("Enter your choice: ");
            switch (choice) {
                case 1 -> displayActiveByRole(role, label);
                case 2 -> promptCreateAccount(role, label);
                case 3 -> promptSearchByRole(role, label);
                case 4 -> promptArchiveByRole(role, label);
                case 5 -> promptRestoreByRole(role, label);
                case 6 -> promptDeleteByRole(role, label);
                case 0 -> { return; }
                default -> System.out.println("Invalid option.");
            }

            pressEnterToContinue();
        }
    }

    private void promptCreateAccount(String role, String label) {
        System.out.println("\n----- Create " + label + " Account -----");
        System.out.print("Enter First Name: ");
        String firstName = scanner.nextLine();
        System.out.print("Enter Last Name: ");
        String lastName = scanner.nextLine();
        String username = promptUniqueUsername();
        String email = promptUniqueEmail();
        System.out.print("Enter Password (min 6 chars): ");
        String password = scanner.nextLine();

        boolean success = "INSTRUCTOR".equalsIgnoreCase(role)
                ? userService.createInstructor(firstName, lastName, username, email, password)
                : userService.registerMember(firstName, lastName, username, email, password);

        if (success) {
            System.out.println(label + " account created successfully.");
        } else {
            System.out.println("Failed to create " + label.toLowerCase() + " account.");
        }
    }

    private String promptUniqueUsername() {
        while (true) {
            System.out.print("Enter Username: ");
            String username = scanner.nextLine().trim();
            if (username.isEmpty()) {
                System.out.println("Username cannot be blank.");
                continue;
            }
            if (userService.isUsernameTaken(username)) {
                System.out.println("Username '" + username + "' is already taken. Please try another.");
                continue;
            }
            return username;
        }
    }

    private String promptUniqueEmail() {
        while (true) {
            System.out.print("Enter Email: ");
            String email = scanner.nextLine().trim();
            if (email.isEmpty()) {
                System.out.println("Email cannot be blank.");
                continue;
            }
            if (!userService.isValidEmail(email)) {
                System.out.println("Invalid email format (e.g. user@example.com). Please try another.");
                continue;
            }
            if (userService.isEmailTaken(email)) {
                System.out.println("Email '" + email + "' is already registered. Please try another.");
                continue;
            }
            return email;
        }
    }

    public void showPersonalDetails(User currentUser) {
        User user = userService.findById(currentUser.getId());
        if (user == null) {
            System.out.println("Error: Could not load your details.");
            return;
        }

        System.out.println("\n----- Personal Details -----");
        System.out.println("Name         : " + user.getFullName());
        System.out.println("Username     : " + user.getUsername());
        System.out.println("Email        : " + user.getEmail());
        System.out.println("Role         : " + user.getRole());
        System.out.println("Member Since : " + user.getCreatedAt());

        System.out.println("\n1. Update Personal Info");
        System.out.println("2. Change Password");
        System.out.println("0. Back");
        int choice = promptForInt("Enter your choice: ");

        switch (choice) {
            case 1 -> promptUpdatePersonalInfo(user);
            case 2 -> promptChangePassword(user);
            case 0 -> { }
            default -> System.out.println("Invalid option.");
        }
    }

    public void promptChangePassword(User currentUser) {
        System.out.println("\n----- Change Password -----");
        System.out.print("Enter Current Password: ");
        String currentPassword = scanner.nextLine();
        System.out.print("Enter New Password (min 6 chars): ");
        String newPassword = scanner.nextLine();
        System.out.print("Confirm New Password: ");
        String confirmPassword = scanner.nextLine();

        if (!newPassword.equals(confirmPassword)) {
            System.out.println("Error: Passwords do not match.");
            return;
        }

        if (userService.changePassword(currentUser.getId(), currentPassword, newPassword)) {
            System.out.println("Password changed successfully.");
        } else {
            System.out.println("Failed to change password.");
        }
    }

    private void displayActiveByRole(String role, String label) {
        printTable("----- Active " + label + "s -----",
                userService.getUsersByRole(role),
                "No active " + label.toLowerCase() + "s found.");
    }

    private void promptSearchByRole(String role, String label) {
        System.out.print("\nEnter search keyword: ");
        String keyword = scanner.nextLine();
        List<User> filtered = filterByRole(userService.searchUsers(keyword), role);
        printTable("----- Search " + label + "s -----",
                filtered,
                "No matching " + label.toLowerCase() + "s found.");
    }

    private List<User> filterByRole(List<User> users, String role) {
        List<User> result = new ArrayList<>();
        if (users != null) {
            for (User u : users) {
                if (role.equalsIgnoreCase(u.getRole())) {
                    result.add(u);
                }
            }
        }
        return result;
    }

    private void promptUpdatePersonalInfo(User user) {
        System.out.println("\n----- Update Personal Info -----");
        System.out.print("First Name [" + user.getFirstName() + "]: ");
        String firstName = scanner.nextLine();
        System.out.print("Last Name [" + user.getLastName() + "]: ");
        String lastName = scanner.nextLine();
        System.out.print("Email [" + user.getEmail() + "]: ");
        String email = scanner.nextLine();

        if (!firstName.trim().isEmpty()) user.setFirstName(firstName.trim());
        if (!lastName.trim().isEmpty())  user.setLastName(lastName.trim());
        if (!email.trim().isEmpty())     user.setEmail(email.trim());

        if (userService.updateUser(user)) {
            System.out.println("Personal info updated successfully.");
        } else {
            System.out.println("Failed to update personal info.");
        }
    }

    private void promptArchiveByRole(String role, String label) {
        displayActiveByRole(role, label);

        int id = promptForInt("Enter " + label + " ID to archive: ");

        System.out.print("Confirm archive ID " + id + "? (Y/N): ");
        if (!"Y".equalsIgnoreCase(scanner.nextLine().trim())) {
            System.out.println("Archive cancelled.");
            return;
        }

        if (userService.archiveUser(id)) {
            System.out.println(label + " archived successfully.");
        } else {
            System.out.println("Failed to archive " + label.toLowerCase() + ".");
        }
    }

    private void promptRestoreByRole(String role, String label) {
        List<User> archived = filterByRole(userService.getAllArchivedUsers(), role);

        printTable("----- Archived " + label + "s -----",
                archived,
                "No archived " + label.toLowerCase() + "s found.");

        if (archived.isEmpty()) {
            return;
        }

        int id = promptForInt("Enter " + label + " ID to restore: ");

        if (userService.restoreUser(id)) {
            System.out.println(label + " restored successfully.");
        } else {
            System.out.println("Failed to restore " + label.toLowerCase() + ".");
        }
    }

    private void promptDeleteByRole(String role, String label) {
        displayActiveByRole(role, label);

        int id = promptForInt("Enter " + label + " ID to delete: ");

        System.out.print("Are you sure? This cannot be undone. (Y/N): ");
        if (!"Y".equalsIgnoreCase(scanner.nextLine().trim())) {
            System.out.println("Delete cancelled.");
            return;
        }

        if (userService.deleteUser(id)) {
            System.out.println(label + " deleted successfully.");
        } else {
            System.out.println("Failed to delete " + label.toLowerCase() + ".");
        }
    }

    private void printTable(String header, List<User> users, String emptyMsg) {
        String border = "+-------+---------------------------+-------------------+---------------------------+--------------+";

        System.out.println("\n" + header);
        System.out.println(border);
        System.out.printf("| %-5s | %-25s | %-17s | %-25s | %-12s |%n",
                "ID", "Full Name", "Username", "Email", "Role");
        System.out.println(border);

        if (users == null || users.isEmpty()) {
            System.out.printf("| %-93s |%n", truncate(emptyMsg, 93));
            System.out.println(border);
            return;
        }

        for (User u : users) {
            System.out.printf("| %-5d | %-25s | %-17s | %-25s | %-12s |%n",
                    u.getId(),
                    truncate(u.getFullName(), 25),
                    truncate(u.getUsername(), 17),
                    truncate(u.getEmail(), 25),
                    truncate(u.getRole(), 12));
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
