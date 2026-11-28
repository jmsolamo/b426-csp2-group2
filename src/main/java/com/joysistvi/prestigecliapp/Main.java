package com.joysistvi.prestigecliapp;

import com.joysistvi.prestigecliapp.config.DbConnection;
import com.joysistvi.prestigecliapp.model.MembershipCard;
import com.joysistvi.prestigecliapp.model.User;
import com.joysistvi.prestigecliapp.repository.*;
import com.joysistvi.prestigecliapp.service.*;
import com.joysistvi.prestigecliapp.view.*;

import java.util.Scanner;

public class Main {

    private final Scanner scanner;
    private final UserView userView;
    private final MembershipPlanView membershipPlanView;
    private final MembershipCardView membershipCardView;
    private final SubscribedMemberView subscribedMemberView;
    private final FitnessClassView fitnessClassView;
    private final ClassParticipantView classParticipantView;
    private final PersonalTrainingView personalTrainingView;
    private final TrainingBookingView trainingBookingView;
    private final PurchaseHistoryView purchaseHistoryView;
    private final TopUpHistoryView topUpHistoryView;
    private final MembershipCardService membershipCardService;
    private final TransactionService transactionService;

    public Main(Scanner scanner,
                UserView userView,
                MembershipPlanView membershipPlanView,
                MembershipCardView membershipCardView,
                SubscribedMemberView subscribedMemberView,
                FitnessClassView fitnessClassView,
                ClassParticipantView classParticipantView,
                PersonalTrainingView personalTrainingView,
                TrainingBookingView trainingBookingView,
                PurchaseHistoryView purchaseHistoryView,
                TopUpHistoryView topUpHistoryView,
                MembershipCardService membershipCardService,
                TransactionService transactionService) {
        this.scanner = scanner;
        this.userView = userView;
        this.membershipPlanView = membershipPlanView;
        this.membershipCardView = membershipCardView;
        this.subscribedMemberView = subscribedMemberView;
        this.fitnessClassView = fitnessClassView;
        this.classParticipantView = classParticipantView;
        this.personalTrainingView = personalTrainingView;
        this.trainingBookingView = trainingBookingView;
        this.purchaseHistoryView = purchaseHistoryView;
        this.topUpHistoryView = topUpHistoryView;
        this.membershipCardService = membershipCardService;
        this.transactionService = transactionService;
    }

    public static void main(String[] args) {

        DbConnection dbConnection = new DbConnection();
        Scanner scanner = new Scanner(System.in);

        UserRepository userRepository = new UserRepositoryImpl(dbConnection);
        UserService userService = new UserServiceImpl(userRepository);
        UserView userView = new UserView(userService, scanner);

        MembershipPlanRepository membershipPlanRepository = new MembershipPlanRepositoryImpl(dbConnection);
        MembershipPlanService membershipPlanService = new MembershipPlanServiceImpl(membershipPlanRepository);
        MembershipPlanView membershipPlanView = new MembershipPlanView(membershipPlanService, scanner);

        MembershipCardRepository membershipCardRepository = new MembershipCardRepositoryImpl(dbConnection);
        MembershipCardService membershipCardService = new MembershipCardServiceImpl(membershipCardRepository);
        MembershipCardView membershipCardView = new MembershipCardView(membershipCardService, scanner);

        SubscribedMemberRepository subscribedMemberRepository = new SubscribedMemberRepositoryImpl(dbConnection);
        SubscribedMemberService subscribedMemberService = new SubscribedMemberServiceImpl(subscribedMemberRepository);
        SubscribedMemberView subscribedMemberView = new SubscribedMemberView(subscribedMemberService, scanner);

        FitnessClassRepository fitnessClassRepository = new FitnessClassRepositoryImpl(dbConnection);
        FitnessClassService fitnessClassService = new FitnessClassServiceImpl(fitnessClassRepository);
        FitnessClassView fitnessClassView = new FitnessClassView(fitnessClassService, scanner);

        ClassParticipantRepository classParticipantRepository = new ClassParticipantRepositoryImpl(dbConnection);
        ClassParticipantService classParticipantService = new ClassParticipantServiceImpl(classParticipantRepository);
        ClassParticipantView classParticipantView = new ClassParticipantView(classParticipantService, scanner);

        PersonalTrainingRepository personalTrainingRepository = new PersonalTrainingRepositoryImpl(dbConnection);
        PersonalTrainingService personalTrainingService = new PersonalTrainingServiceImpl(personalTrainingRepository);
        PersonalTrainingView personalTrainingView = new PersonalTrainingView(personalTrainingService, scanner);

        TransactionRepository transactionRepository = new TransactionRepositoryImpl(dbConnection);
        TransactionService transactionService = new TransactionServiceImpl(transactionRepository, fitnessClassRepository, classParticipantRepository, membershipPlanRepository, personalTrainingRepository, membershipCardRepository);

        TrainingBookingRepository trainingBookingRepository = new TrainingBookingRepositoryImpl(dbConnection);
        TrainingBookingService trainingBookingService = new TrainingBookingServiceImpl(trainingBookingRepository, personalTrainingRepository);
        TrainingBookingView trainingBookingView = new TrainingBookingView(trainingBookingService, personalTrainingView, transactionService, scanner);

        PurchaseHistoryRepository purchaseHistoryRepository = new PurchaseHistoryRepositoryImpl(dbConnection);
        PurchaseHistoryService purchaseHistoryService = new PurchaseHistoryServiceImpl(purchaseHistoryRepository);
        PurchaseHistoryView purchaseHistoryView = new PurchaseHistoryView(purchaseHistoryService, scanner);

        TopUpHistoryRepository topUpHistoryRepository = new TopUpHistoryRepositoryImpl(dbConnection);
        TopUpHistoryService topUpHistoryService = new TopUpHistoryServiceImpl(topUpHistoryRepository);
        TopUpHistoryView topUpHistoryView = new TopUpHistoryView(topUpHistoryService, scanner);

        Main app = new Main(scanner, userView, membershipPlanView, membershipCardView, subscribedMemberView,
                fitnessClassView, classParticipantView, personalTrainingView, trainingBookingView, purchaseHistoryView,
                topUpHistoryView, membershipCardService, transactionService);
        app.run();
    }

    public void run() {
        while (true) {
            clearScreen();
            System.out.println("\n========================================");
            System.out.println("  PRESTIGE FITNESS MANAGEMENT SYSTEM");
            System.out.println("========================================");
            System.out.println();
            System.out.println("  [1] Login");
            System.out.println("  [2] Register");
            System.out.println();
            System.out.println("  [0] Exit");
            System.out.println();
            System.out.println("----------------------------------------");

            int choice = promptForInt("Enter your choice: ");
            switch (choice) {
                case 1 -> {
                    User user = userView.showLoginPrompt();
                    if (user != null) {
                        routeToDashboard(user);
                    } else {
                        pressEnterToContinue();
                    }
                }
                case 2 -> {
                    userView.showRegisterPrompt();
                    pressEnterToContinue();
                }
                case 0 -> {
                    System.out.println("\nThank you for using Prestige Fitness. Goodbye!");
                    scanner.close();
                    return;
                }
                default -> {
                    System.out.println("Invalid option.");
                    pressEnterToContinue();
                }
            }
        }
    }

    private void routeToDashboard(User user) {
        switch (user.getRole().toUpperCase()) {
            case "ADMIN"      -> showAdminDashboard(user);
            case "INSTRUCTOR" -> showInstructorDashboard(user);
            case "MEMBER"     -> showMemberDashboard(user);
            default -> {
                System.out.println("Error: Unknown role '" + user.getRole() + "'. Contact admin.");
                pressEnterToContinue();
            }
        }
    }

    private void showAdminDashboard(User admin) {
        while (true) {
            clearScreen();
            System.out.println("\n========================================");
            System.out.println("           ADMIN DASHBOARD");
            System.out.println("========================================");
            System.out.println("  Welcome, " + admin.getFullName() + "!");
            System.out.println("========================================");
            System.out.println();
            System.out.println("  [1]  User Management");
            System.out.println("  [2]  Membership Plan Management");
            System.out.println("  [3]  Membership Card Management");
            System.out.println("  [4]  Subscribed Members Management");
            System.out.println("  [5]  Fitness Class Management");
            System.out.println("  [6]  Class Participants Management");
            System.out.println("  [7]  Personal Training Management");
            System.out.println("  [8]  Training Bookings Management");
            System.out.println("  [9]  Purchase History Management");
            System.out.println("  [10] Top-Up Management");
            System.out.println();
            System.out.println("  [0]  Logout");
            System.out.println();
            System.out.println("----------------------------------------");

            int choice = promptForInt("Enter your choice: ");
            switch (choice) {
                case 1  -> userView.handleAdminUserMenu();
                case 2  -> membershipPlanView.handleMenu();
                case 3  -> membershipCardView.handleMenu();
                case 4  -> subscribedMemberView.handleMenu();
                case 5  -> fitnessClassView.handleMenu();
                case 6  -> classParticipantView.handleMenu();
                case 7  -> personalTrainingView.handleMenu();
                case 8  -> trainingBookingView.handleMenu();
                case 9  -> purchaseHistoryView.handleMenu();
                case 10 -> topUpHistoryView.handleAdminMenu();
                case 0  -> {
                    System.out.println("\nLogged out successfully.");
                    pressEnterToContinue();
                    return;
                }
                default -> {
                    System.out.println("Invalid option.");
                    pressEnterToContinue();
                }
            }
        }
    }

    private void showInstructorDashboard(User instructor) {
        while (true) {
            clearScreen();
            System.out.println("\n========================================");
            System.out.println("        INSTRUCTOR DASHBOARD");
            System.out.println("========================================");
            System.out.println("  Welcome, " + instructor.getFullName() + "!");
            System.out.println("========================================");
            System.out.println();
            System.out.println("  [1] My Fitness Classes");
            System.out.println("  [2] My Personal Training Programs");
            System.out.println("  [3] My Training Bookings");
            System.out.println("  [4] My Profile");
            System.out.println("  [5] Change Password");
            System.out.println();
            System.out.println("  [0] Logout");
            System.out.println();
            System.out.println("----------------------------------------");

            int choice = promptForInt("Enter your choice: ");
            switch (choice) {
                case 1 -> fitnessClassView.handleMenu();
                case 2 -> personalTrainingView.handleMenu();
                case 3 -> trainingBookingView.handleMenu();
                case 4 -> {
                    userView.showPersonalDetails(instructor);
                    pressEnterToContinue();
                }
                case 5 -> {
                    userView.promptChangePassword(instructor);
                    pressEnterToContinue();
                }
                case 0 -> {
                    System.out.println("\nLogged out successfully.");
                    pressEnterToContinue();
                    return;
                }
                default -> {
                    System.out.println("Invalid option.");
                    pressEnterToContinue();
                }
            }
        }
    }

    private void showMemberDashboard(User member) {
        while (true) {
            clearScreen();
            System.out.println("\n========================================");
            System.out.println("          MEMBER DASHBOARD");
            System.out.println("========================================");
            System.out.println("  Welcome, " + member.getFullName() + "!");
            System.out.println("========================================");
            System.out.println();
            System.out.println("  [1]  My Profile");
            System.out.println("  [2]  My Membership Card");
            System.out.println("  [3]  Browse Fitness Classes");
            System.out.println("  [4]  Enroll in Fitness Class");
            System.out.println("  [5]  Subscribe to Membership Plan");
            System.out.println("  [6]  Personal Training Sessions");
            System.out.println("  [7]  Top-Up Wallet");
            System.out.println("  [8]  My Top-Up History");
            System.out.println("  [9]  My Purchase History");
            System.out.println("  [10] Change Password");
            System.out.println();
            System.out.println("  [0]  Logout");
            System.out.println();
            System.out.println("----------------------------------------");

            int choice = promptForInt("Enter your choice: ");
            switch (choice) {
                case 1 -> {
                    userView.showPersonalDetails(member);
                    pressEnterToContinue();
                }
                case 2 -> {
                    membershipCardView.displayMyCard(member.getId());
                    pressEnterToContinue();
                }
                case 3 -> fitnessClassView.displayAllActive();
                case 4 -> {
                    fitnessClassView.showActiveClasses();
                    int classId = promptForInt("\nEnter Fitness Class ID to enroll (0 to cancel): ");
                    if (classId > 0) {
                        if (transactionService.enrollInClass(member.getId(), classId)) {
                            System.out.println("Successfully enrolled and payment deducted!");
                        }
                    } else {
                        System.out.println("Enrollment cancelled.");
                    }
                    pressEnterToContinue();
                }
                case 5 -> {
                    membershipPlanView.showActivePlans();
                    int planId = promptForInt("\nEnter Membership Plan ID to subscribe (0 to cancel): ");
                    if (planId > 0) {
                        if (transactionService.subscribeToPlan(member.getId(), planId)) {
                            System.out.println("Successfully subscribed and payment deducted!");
                        }
                    } else {
                        System.out.println("Subscription cancelled.");
                    }
                    pressEnterToContinue();
                }
                case 6 -> trainingBookingView.handleMemberMenu(member.getId());
                case 7 -> {
                    topUpHistoryView.promptSubmitTopup(member.getId());
                    pressEnterToContinue();
                }
                case 8 -> {
                    topUpHistoryView.displayUserTopups(member.getId());
                    pressEnterToContinue();
                }
                case 9 -> {
                    MembershipCard card = membershipCardService.getActiveCardByUserId(member.getId());
                    if (card != null) {
                        purchaseHistoryView.displayByCardId(card.getId());
                    } else {
                        System.out.println("\nYou do not have an active membership card.");
                    }
                    pressEnterToContinue();
                }
                case 10 -> {
                    userView.promptChangePassword(member);
                    pressEnterToContinue();
                }
                case 0 -> {
                    System.out.println("\nLogged out successfully.");
                    pressEnterToContinue();
                    return;
                }
                default -> {
                    System.out.println("Invalid option.");
                    pressEnterToContinue();
                }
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
