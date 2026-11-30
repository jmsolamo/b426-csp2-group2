package com.joysistvi.prestigefitnesscliapp;

import com.joysistvi.prestigefitnesscliapp.config.DbConnection;
import com.joysistvi.prestigefitnesscliapp.model.*;
import com.joysistvi.prestigefitnesscliapp.repository.*;
import com.joysistvi.prestigefitnesscliapp.service.*;
import com.joysistvi.prestigefitnesscliapp.view.*;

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
    private final PaymentMethodView paymentMethodView;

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
            PaymentMethodView paymentMethodView) {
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
        this.paymentMethodView = paymentMethodView;
    }

    public static void main(String[] args) {

        DbConnection dbConnection = new DbConnection();
        Scanner scanner = new Scanner(System.in);

        UserRepository userRepository = new UserRepositoryImpl(dbConnection);
        UserService userService = new UserServiceImpl(userRepository);
        UserView userView = new UserView(userService, scanner);

        SubscribedMemberRepository subscribedMemberRepository = new SubscribedMemberRepositoryImpl(dbConnection);
        ClassParticipantRepository classParticipantRepository = new ClassParticipantRepositoryImpl(dbConnection);
        PersonalTrainingRepository personalTrainingRepository = new PersonalTrainingRepositoryImpl(dbConnection);
        PaymentMethodRepository paymentMethodRepository = new PaymentMethodRepositoryImpl(dbConnection);
        TopUpHistoryRepository topUpHistoryRepository = new TopUpHistoryRepositoryImpl(dbConnection);
        MembershipCardRepository membershipCardRepository = new MembershipCardRepositoryImpl(dbConnection);
        TrainingBookingRepository trainingBookingRepository = new TrainingBookingRepositoryImpl(dbConnection);
        MembershipPlanRepository membershipPlanRepository = new MembershipPlanRepositoryImpl(dbConnection);
        FitnessClassRepository fitnessClassRepository = new FitnessClassRepositoryImpl(dbConnection);
        PurchaseHistoryRepository purchaseHistoryRepository = new PurchaseHistoryRepositoryImpl(dbConnection);

        SubscribedMemberService subscribedMemberService = new SubscribedMemberServiceImpl(subscribedMemberRepository);
        ClassParticipantService classParticipantService = new ClassParticipantServiceImpl(classParticipantRepository);
        PersonalTrainingService personalTrainingService = new PersonalTrainingServiceImpl(personalTrainingRepository, userRepository);
        PaymentMethodService paymentMethodService = new PaymentMethodServiceImpl(paymentMethodRepository);
        TopUpHistoryService topUpHistoryService = new TopUpHistoryServiceImpl(topUpHistoryRepository);
        MembershipCardService membershipCardService = new MembershipCardServiceImpl(membershipCardRepository);
        TrainingBookingService trainingBookingService = new TrainingBookingServiceImpl(trainingBookingRepository, personalTrainingRepository);
        MembershipPlanService membershipPlanService = new MembershipPlanServiceImpl(membershipPlanRepository);
        FitnessClassService fitnessClassService = new FitnessClassServiceImpl(fitnessClassRepository, userRepository, classParticipantRepository, purchaseHistoryRepository);
        PurchaseHistoryService purchaseHistoryService = new PurchaseHistoryServiceImpl(purchaseHistoryRepository, fitnessClassRepository, classParticipantRepository, membershipPlanRepository, personalTrainingRepository, membershipCardRepository, subscribedMemberRepository, trainingBookingRepository);

        SubscribedMemberView subscribedMemberView = new SubscribedMemberView(subscribedMemberService, scanner);
        ClassParticipantView classParticipantView = new ClassParticipantView(classParticipantService, fitnessClassService, purchaseHistoryService, scanner);
        PersonalTrainingView personalTrainingView = new PersonalTrainingView(personalTrainingService, userService, trainingBookingService, purchaseHistoryService, scanner);
        PaymentMethodView paymentMethodView = new PaymentMethodView(paymentMethodService, scanner);
        TopUpHistoryView topUpHistoryView = new TopUpHistoryView(topUpHistoryService, paymentMethodService, scanner);
        MembershipCardView membershipCardView = new MembershipCardView(membershipCardService, topUpHistoryView, userService, scanner);
        TrainingBookingView trainingBookingView = new TrainingBookingView(trainingBookingService, personalTrainingView, purchaseHistoryService, scanner);
        MembershipPlanView membershipPlanView = new MembershipPlanView(membershipPlanService, purchaseHistoryService, membershipCardService, scanner);
        FitnessClassView fitnessClassView = new FitnessClassView(fitnessClassService, classParticipantService, userService, purchaseHistoryService, membershipCardService, scanner);
        PurchaseHistoryView purchaseHistoryView = new PurchaseHistoryView(purchaseHistoryService, membershipCardService, scanner);

        Main app = new Main(scanner, userView, membershipPlanView, membershipCardView, subscribedMemberView,
                fitnessClassView, classParticipantView, personalTrainingView, trainingBookingView, purchaseHistoryView,
                topUpHistoryView, paymentMethodView);
        app.run();
    }

    public void run() {
        while (true) {
            clearScreen();
            System.out.println("\n========================================");
            System.out.println("        PRESTIGE FITNESS APP");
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
            case "ADMIN" -> showAdminDashboard(user);
            case "INSTRUCTOR" -> showInstructorDashboard(user);
            case "MEMBER" -> showMemberDashboard(user);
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
            System.out.println();
            System.out.println("  [1] Members Management");
            System.out.println("  [2] Products & Services Management");
            System.out.println("  [3] Membership Cards Management");
            System.out.println("  [4] Payments & Transactions Management");
            System.out.println();
            System.out.println("  [0] Logout");
            System.out.println();
            System.out.println("----------------------------------------");

            int choice = promptForInt("Enter your choice: ");
            switch (choice) {
                case 1 -> userView.handleAdminUserMenu();
                case 2 -> membershipPlanView.handleProductsAndServicesMenu(fitnessClassView, personalTrainingView);
                case 3 -> membershipCardView.handleMenu();
                case 4 -> purchaseHistoryView.handlePaymentsAndTransactionsMenu(topUpHistoryView, paymentMethodView);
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

    private void showInstructorDashboard(User instructor) {
        while (true) {
            clearScreen();
            System.out.println("\n========================================");
            System.out.println("        INSTRUCTOR DASHBOARD");
            System.out.println("========================================");
            System.out.println("  Welcome, " + instructor.getFullName() + "!");
            System.out.println();
            System.out.println("  [1] Fitness Class Management");
            System.out.println("  [2] Personal Trainee Management");
            System.out.println("  [3] My Profile");
            System.out.println();
            System.out.println("  [0] Logout");
            System.out.println();
            System.out.println("----------------------------------------");

            int choice = promptForInt("Enter your choice: ");
            switch (choice) {
                case 1 -> fitnessClassView.handleInstructorMenu(instructor);
                case 2 -> personalTrainingView.handleInstructorMenu(instructor);
                case 3 -> {
                    userView.showPersonalDetails(instructor);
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
            System.out.println();
            System.out.println("  [1]  Fitness Class");
            System.out.println("  [2]  Personal Trainer");
            System.out.println("  [3]  Membership Plan");
            System.out.println("  [4]  Membership Card");
            System.out.println("  [5]  Transaction History");
            System.out.println("  [6]  My Profile");
            System.out.println();
            System.out.println("  [0]  Logout");
            System.out.println();
            System.out.println("----------------------------------------");

            int choice = promptForInt("Enter your choice: ");
            switch (choice) {
                case 1 -> fitnessClassView.handleMemberMenu(member, classParticipantView);
                case 2 -> trainingBookingView.handleMemberMenu(member.getId());
                case 3 -> membershipPlanView.handleMemberMenu(member, subscribedMemberView);
                case 4 -> {
                    membershipCardView.displayMyCard(member.getId());
                    pressEnterToContinue();
                }
                case 5 -> purchaseHistoryView.handleMemberTransactionHistoryMenu(member.getId(), topUpHistoryView);
                case 6 -> {
                    userView.showPersonalDetails(member);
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
