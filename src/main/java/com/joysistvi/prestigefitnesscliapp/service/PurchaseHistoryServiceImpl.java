package com.joysistvi.prestigefitnesscliapp.service;

import com.joysistvi.prestigefitnesscliapp.model.*;
import com.joysistvi.prestigefitnesscliapp.repository.*;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.sql.Date;
import java.sql.Time;
import java.time.Duration;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class PurchaseHistoryServiceImpl implements PurchaseHistoryService {

    private final PurchaseHistoryRepository purchaseHistoryRepository;
    private final FitnessClassRepository fitnessClassRepository;
    private final ClassParticipantRepository classParticipantRepository;
    private final MembershipPlanRepository membershipPlanRepository;
    private final PersonalTrainingRepository personalTrainingRepository;
    private final MembershipCardRepository membershipCardRepository;
    private final SubscribedMemberRepository subscribedMemberRepository;
    private final TrainingBookingRepository trainingBookingRepository;

    private static final List<String> VALID_CATEGORIES = List.of("FITNESS CLASS", "MEMBERSHIP PLAN", "PERSONAL INSTRUCTOR");

    public PurchaseHistoryServiceImpl(PurchaseHistoryRepository purchaseHistoryRepository,
                                      FitnessClassRepository fitnessClassRepository,
                                      ClassParticipantRepository classParticipantRepository,
                                      MembershipPlanRepository membershipPlanRepository,
                                      PersonalTrainingRepository personalTrainingRepository,
                                      MembershipCardRepository membershipCardRepository,
                                      SubscribedMemberRepository subscribedMemberRepository,
                                      TrainingBookingRepository trainingBookingRepository) {
        this.purchaseHistoryRepository = purchaseHistoryRepository;
        this.fitnessClassRepository = fitnessClassRepository;
        this.classParticipantRepository = classParticipantRepository;
        this.membershipPlanRepository = membershipPlanRepository;
        this.personalTrainingRepository = personalTrainingRepository;
        this.membershipCardRepository = membershipCardRepository;
        this.subscribedMemberRepository = subscribedMemberRepository;
        this.trainingBookingRepository = trainingBookingRepository;
    }

    @Override
    public List<PurchaseHistory> findAll() {
        return purchaseHistoryRepository.findAll();
    }

    @Override
    public PurchaseHistory findById(int id) {
        if (id <= 0) {
            System.out.println("Validation Error: Purchase ID must be positive.");
            return null;
        }
        return purchaseHistoryRepository.findById(id);
    }

    @Override
    public List<PurchaseHistory> findByMembershipCardId(int membershipCardId) {
        if (membershipCardId <= 0) {
            System.out.println("Validation Error: Membership Card ID must be positive.");
            return new ArrayList<>();
        }
        return purchaseHistoryRepository.findByMembershipCardId(membershipCardId);
    }

    @Override
    public PurchaseHistory findByPurchaseReference(String purchaseReference) {
        if (purchaseReference == null || purchaseReference.trim().isEmpty()) {
            System.out.println("Validation Error: Purchase reference cannot be blank.");
            return null;
        }
        return purchaseHistoryRepository.findByPurchaseReference(purchaseReference.trim());
    }

    @Override
    public List<PurchaseHistory> findByCategory(String category) {
        if (category == null || category.trim().isEmpty()) {
            System.out.println("Validation Error: Category cannot be blank.");
            return new ArrayList<>();
        }
        String normalizedCategory = category.trim().toUpperCase();
        if (!VALID_CATEGORIES.contains(normalizedCategory)) {
            System.out.println("Validation Error: Category must be Fitness Class, Membership Plan, or Personal Instructor.");
            return new ArrayList<>();
        }
        return purchaseHistoryRepository.findByCategory(normalizedCategory);
    }

    @Override
    public List<PurchaseHistory> search(String keyword) {
        if (keyword == null || keyword.trim().isEmpty()) {
            System.out.println("Validation Error: Search keyword cannot be blank.");
            return new ArrayList<>();
        }
        return purchaseHistoryRepository.search(keyword.trim());
    }

    @Override
    public boolean save(PurchaseHistory purchaseHistory) {
        if (purchaseHistory == null) {
            System.out.println("Validation Error: Purchase data is required.");
            return false;
        }
        if (purchaseHistory.getMembershipCardId() <= 0) {
            System.out.println("Validation Error: Membership Card ID must be positive.");
            return false;
        }
        if (purchaseHistory.getPurchaseReference() == null || purchaseHistory.getPurchaseReference().trim().isEmpty()) {
            System.out.println("Validation Error: Purchase reference cannot be blank.");
            return false;
        }
        if (!isValidCategory(purchaseHistory.getCategory())) {
            return false;
        }
        if (purchaseHistory.getCategoryId() <= 0) {
            System.out.println("Validation Error: Category ID must be positive.");
            return false;
        }
        if (purchaseHistory.getAmount() <= 0) {
            System.out.println("Validation Error: Amount must be greater than 0.");
            return false;
        }
        String normalizedStatus = normalizePurchaseStatus(purchaseHistory.getStatus());
        if (normalizedStatus == null) {
            System.out.println("Validation Error: Status must be Success, Failed, or Refund.");
            return false;
        }
        purchaseHistory.setStatus(normalizedStatus);

        return purchaseHistoryRepository.save(purchaseHistory);
    }

    private String normalizePurchaseStatus(String status) {
        if (status == null || status.trim().isEmpty()) {
            return "Success";
        }
        return switch (status.trim().toUpperCase()) {
            case "SUCCESS" -> "Success";
            case "FAILED" -> "Failed";
            case "REFUND" -> "Refund";
            default -> null;
        };
    }

    @Override
    public boolean deleteById(int id) {
        if (id <= 0) {
            System.out.println("Validation Error: Purchase ID must be positive.");
            return false;
        }
        return purchaseHistoryRepository.deleteById(id);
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
        if (existing != null && !"CANCELLED".equalsIgnoreCase(existing.getStatus())) {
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
            if (classFee.compareTo(BigDecimal.ZERO) > 0) {
                purchaseHistoryRepository.recordFailedPurchase(card.getId(), "Fitness Class", fitnessClassId, classFee, "FC");
            }
            return false;
        }

        return purchaseHistoryRepository.enrollInClassAtomically(
                userId, fitnessClassId, card.getId(), classFee, "FC");
    }

    @Override
    public boolean hasActiveSubscription(int userId) {
        if (userId <= 0) {
            return false;
        }
        List<SubscribedMember> subscriptions = subscribedMemberRepository.findByUserId(userId);
        if (subscriptions == null) {
            return false;
        }
        LocalDate today = LocalDate.now();
        for (SubscribedMember sm : subscriptions) {
            if (!sm.isArchived() && "ACTIVE".equalsIgnoreCase(sm.getStatus())) {
                if (sm.getExpirationDate() == null || !sm.getExpirationDate().toLocalDate().isBefore(today)) {
                    return true;
                }
            }
        }
        return false;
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
        if (hasActiveSubscription(userId)) {
            System.out.println("Error: You already have an active membership plan. Please wait until it expires before purchasing a new one.");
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
            if (planPrice.compareTo(BigDecimal.ZERO) > 0) {
                purchaseHistoryRepository.recordFailedPurchase(card.getId(), "Membership Plan", membershipPlanId, planPrice, "MP");
            }
            return false;
        }

        LocalDate startDate = LocalDate.now();
        LocalDate expirationDate = startDate.plusDays(plan.getDuration());

        return purchaseHistoryRepository.subscribeMemberAtomically(
                userId, membershipPlanId, card.getId(), planPrice,
                Date.valueOf(startDate), Date.valueOf(expirationDate), "MP");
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
        if (!bookingDate.toLocalDate().isAfter(LocalDate.now())) {
            System.out.println("Validation Error: Booking date must be a future date (not today or in the past).");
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

        int totalMinutes = (int) Duration.between(startTime.toLocalTime(), endTime.toLocalTime()).toMinutes();
        if (totalMinutes < 60) {
            System.out.println("Validation Error: Minimum booking duration is 60 minutes.");
            return false;
        }

        TrainingBooking conflict = trainingBookingRepository.findScheduleConflict(
                pt.getInstructorId(), bookingDate, startTime, endTime);
        if (conflict != null) {
            TrainingBookingServiceImpl.printConflictError(conflict);
            return false;
        }
        BigDecimal totalAmount = BigDecimal.valueOf(totalMinutes)
                .multiply(pt.getHourlyRate())
                .divide(BigDecimal.valueOf(60), 2, RoundingMode.HALF_UP);

        MembershipCard card = membershipCardRepository.findActiveByUserId(userId);
        if (card == null) {
            System.out.println("Error: No active membership card found. Please ensure you have an active card.");
            return false;
        }

        if (card.getBalance().compareTo(totalAmount) < 0) {
            System.out.println("Error: Insufficient balance. Required: PHP " + String.format("%.2f", totalAmount)
                    + ", Available: PHP " + String.format("%.2f", card.getBalance()));
            if (totalAmount.compareTo(BigDecimal.ZERO) > 0) {
                purchaseHistoryRepository.recordFailedPurchase(card.getId(), "Personal Instructor", personalTrainingId, totalAmount, "PT");
            }
            return false;
        }

        System.out.println("Booking Summary: " + totalMinutes + " mins (PHP "
                + String.format("%.2f", pt.getHourlyRate()) + "/hr) = PHP "
                + String.format("%.2f", totalAmount));

        return purchaseHistoryRepository.bookTrainingAtomically(
                userId, personalTrainingId, card.getId(), totalAmount,
                bookingDate, startTime, endTime, totalMinutes, "PT");
    }

    @Override
    public boolean refundRescheduledClass(int userId, int fitnessClassId) {
        if (userId <= 0 || fitnessClassId <= 0) {
            System.out.println("Validation Error: User ID and Fitness Class ID must be positive.");
            return false;
        }
        FitnessClass fc = fitnessClassRepository.findById(fitnessClassId);
        if (fc == null) {
            System.out.println("Error: Fitness class not found.");
            return false;
        }
        if (!"RESCHED".equalsIgnoreCase(fc.getStatus())) {
            System.out.println("Error: Refund for rescheduled schedule is only available when class status is RESCHED.");
            return false;
        }
        BigDecimal fee = fc.getClassFee() != null ? fc.getClassFee() : BigDecimal.ZERO;
        return purchaseHistoryRepository.refundRescheduledParticipantAtomically(userId, fitnessClassId, fee, "RF");
    }

    @Override
    public boolean cancelInstructorTrainingSchedule(int instructorId, int bookingId) {
        if (instructorId <= 0 || bookingId <= 0) {
            System.out.println("Validation Error: Instructor ID and Booking ID must be positive.");
            return false;
        }
        return purchaseHistoryRepository.cancelTrainingBookingAndRefundAtomically(bookingId, instructorId, "PT");
    }

    private boolean isValidCategory(String category) {
        if (category == null || category.trim().isEmpty()) {
            System.out.println("Validation Error: Category cannot be blank.");
            return false;
        }
        if (!VALID_CATEGORIES.contains(category.trim().toUpperCase())) {
            System.out.println("Validation Error: Category must be Fitness Class, Membership Plan, or Personal Instructor.");
            return false;
        }
        return true;
    }

}
