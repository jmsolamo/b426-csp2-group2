package com.joysistvi.prestigefitnesscliapp.service;

import com.joysistvi.prestigefitnesscliapp.model.*;
import com.joysistvi.prestigefitnesscliapp.repository.*;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.sql.Date;
import java.sql.Time;
import java.time.Duration;
import java.time.LocalDate;
import java.util.UUID;

public class TransactionServiceImpl implements TransactionService {

    private final TransactionRepository transactionRepository;
    private final FitnessClassRepository fitnessClassRepository;
    private final ClassParticipantRepository classParticipantRepository;
    private final MembershipPlanRepository membershipPlanRepository;
    private final PersonalTrainingRepository personalTrainingRepository;
    private final MembershipCardRepository membershipCardRepository;

    public TransactionServiceImpl(TransactionRepository transactionRepository,
                                  FitnessClassRepository fitnessClassRepository,
                                  ClassParticipantRepository classParticipantRepository,
                                  MembershipPlanRepository membershipPlanRepository,
                                  PersonalTrainingRepository personalTrainingRepository,
                                  MembershipCardRepository membershipCardRepository) {
        this.transactionRepository = transactionRepository;
        this.fitnessClassRepository = fitnessClassRepository;
        this.classParticipantRepository = classParticipantRepository;
        this.membershipPlanRepository = membershipPlanRepository;
        this.personalTrainingRepository = personalTrainingRepository;
        this.membershipCardRepository = membershipCardRepository;
    }

    @Override
    public boolean enrollInClass(int userId, int fitnessClassId) {
        if (userId <= 0) {
            System.out.println("Validation Error: User ID must be positive.");
            return false;
        }
        if (fitnessClassId <= 0) {
            System.out.println("Validation Error: Fitness Class ID must be positive.");
            return false;
        }

        FitnessClass fc = fitnessClassRepository.findById(fitnessClassId);
        if (fc == null) {
            System.out.println("Error: Fitness class not found.");
            return false;
        }
        if (fc.isArchived()) {
            System.out.println("Error: Fitness class is archived.");
            return false;
        }
        if ("CANCELLED".equalsIgnoreCase(fc.getStatus()) || "COMPLETED".equalsIgnoreCase(fc.getStatus())) {
            System.out.println("Error: Cannot enroll in a " + fc.getStatus().toLowerCase() + " class.");
            return false;
        }

        int currentParticipants = fitnessClassRepository.countParticipants(fitnessClassId);
        if (currentParticipants >= fc.getCapacity()) {
            System.out.println("Error: Class is full (" + currentParticipants + "/" + fc.getCapacity() + ").");
            return false;
        }

        ClassParticipant existing = classParticipantRepository.findByUserIdAndClassId(userId, fitnessClassId);
        if (existing != null) {
            System.out.println("Error: You are already enrolled in this class (status: " + existing.getStatus() + ").");
            return false;
        }

        MembershipCard card = membershipCardRepository.findActiveByUserId(userId);
        if (card == null) {
            System.out.println("Error: No active membership card found. Please ensure you have an active card.");
            return false;
        }

        BigDecimal classFee = fc.getClassFee() != null ? fc.getClassFee() : BigDecimal.ZERO;
        if (card.getBalance().compareTo(classFee) < 0) {
            System.out.println("Error: Insufficient balance. Required: PHP " + String.format("%.2f", classFee)
                    + ", Available: PHP " + String.format("%.2f", card.getBalance()));
            return false;
        }

        String purchaseRef = generatePurchaseRef("CLS");
        return transactionRepository.enrollInClassAtomically(
                userId, fitnessClassId, card.getId(), classFee, purchaseRef);
    }

    @Override
    public boolean subscribeToPlan(int userId, int membershipPlanId) {
        if (userId <= 0) {
            System.out.println("Validation Error: User ID must be positive.");
            return false;
        }
        if (membershipPlanId <= 0) {
            System.out.println("Validation Error: Membership Plan ID must be positive.");
            return false;
        }

        MembershipPlan plan = membershipPlanRepository.findById(membershipPlanId);
        if (plan == null) {
            System.out.println("Error: Membership plan not found.");
            return false;
        }
        if (plan.isArchived()) {
            System.out.println("Error: Membership plan is archived.");
            return false;
        }

        MembershipCard card = membershipCardRepository.findActiveByUserId(userId);
        if (card == null) {
            System.out.println("Error: No active membership card found. Please ensure you have an active card.");
            return false;
        }

        BigDecimal planPrice = plan.getPrice() != null ? plan.getPrice() : BigDecimal.ZERO;
        if (card.getBalance().compareTo(planPrice) < 0) {
            System.out.println("Error: Insufficient balance. Required: PHP " + String.format("%.2f", planPrice)
                    + ", Available: PHP " + String.format("%.2f", card.getBalance()));
            return false;
        }

        LocalDate startDate = LocalDate.now();
        LocalDate expirationDate = startDate.plusDays(plan.getDuration());

        String purchaseRef = generatePurchaseRef("MEM");
        return transactionRepository.subscribeMemberAtomically(
                userId, membershipPlanId, card.getId(), planPrice,
                Date.valueOf(startDate), Date.valueOf(expirationDate), purchaseRef);
    }

    @Override
    public boolean bookTraining(int userId, int personalTrainingId,
                                Date bookingDate, Time startTime, Time endTime) {
        if (userId <= 0) {
            System.out.println("Validation Error: User ID must be positive.");
            return false;
        }
        if (personalTrainingId <= 0) {
            System.out.println("Validation Error: Personal Training ID must be positive.");
            return false;
        }
        if (bookingDate == null) {
            System.out.println("Validation Error: Booking date is required.");
            return false;
        }
        if (startTime == null || endTime == null) {
            System.out.println("Validation Error: Start time and end time are required.");
            return false;
        }
        if (!endTime.after(startTime)) {
            System.out.println("Validation Error: End time must be after start time.");
            return false;
        }

        PersonalTraining pt = personalTrainingRepository.findById(personalTrainingId);
        if (pt == null) {
            System.out.println("Error: Personal training program not found.");
            return false;
        }
        if (pt.isArchived()) {
            System.out.println("Error: Personal training program is archived.");
            return false;
        }
        if (pt.getHourlyRate() == null || pt.getHourlyRate().compareTo(BigDecimal.ZERO) <= 0) {
            System.out.println("Error: Personal training has an invalid hourly rate.");
            return false;
        }

        long minutes = Duration.between(startTime.toLocalTime(), endTime.toLocalTime()).toMinutes();
        BigDecimal totalHours = BigDecimal.valueOf(minutes)
                .divide(BigDecimal.valueOf(60), 2, RoundingMode.HALF_UP);
        BigDecimal totalAmount = totalHours.multiply(pt.getHourlyRate())
                .setScale(2, RoundingMode.HALF_UP);

        MembershipCard card = membershipCardRepository.findActiveByUserId(userId);
        if (card == null) {
            System.out.println("Error: No active membership card found. Please ensure you have an active card.");
            return false;
        }

        if (card.getBalance().compareTo(totalAmount) < 0) {
            System.out.println("Error: Insufficient balance. Required: PHP " + String.format("%.2f", totalAmount)
                    + ", Available: PHP " + String.format("%.2f", card.getBalance()));
            return false;
        }

        System.out.println("Booking Summary: " + totalHours + " hrs × PHP "
                + String.format("%.2f", pt.getHourlyRate()) + " = PHP "
                + String.format("%.2f", totalAmount));

        String purchaseRef = generatePurchaseRef("PTR");
        return transactionRepository.bookTrainingAtomically(
                userId, personalTrainingId, card.getId(), totalAmount,
                bookingDate, startTime, endTime, totalHours, purchaseRef);
    }

    private String generatePurchaseRef(String prefix) {
        return prefix + "-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
    }
}
