package com.joysistvi.prestigefitnesscliapp.repository;

import com.joysistvi.prestigefitnesscliapp.model.PurchaseHistory;

import java.math.BigDecimal;
import java.sql.Date;
import java.sql.Time;
import java.util.List;

public interface PurchaseHistoryRepository {

    List<PurchaseHistory> findAll();

    PurchaseHistory findById(int id);

    List<PurchaseHistory> findByMembershipCardId(int membershipCardId);

    PurchaseHistory findByPurchaseReference(String purchaseReference);

    List<PurchaseHistory> findByCategory(String category);

    List<PurchaseHistory> search(String keyword);

    boolean save(PurchaseHistory purchaseHistory);

    boolean deleteById(int id);

    boolean enrollInClassAtomically(int userId, int fitnessClassId, int membershipCardId,
            BigDecimal classFee, String purchaseRef);

    boolean subscribeMemberAtomically(int userId, int membershipPlanId, int membershipCardId,
            BigDecimal planPrice, Date startDate, Date expirationDate,
            String purchaseRef);

    boolean bookTrainingAtomically(int userId, int personalTrainingId, int membershipCardId,
            BigDecimal totalAmount, Date bookingDate, Time startTime,
            Time endTime, int totalMinutes, String purchaseRef);

    boolean recordFailedPurchase(int membershipCardId, String category, int categoryId,
            BigDecimal amount, String purchaseRef);

    boolean cancelFitnessClassAndRefundAllAtomically(int fitnessClassId, BigDecimal fallbackFee,
            String refundPrefix);

    boolean refundRescheduledParticipantAtomically(int userId, int fitnessClassId,
            BigDecimal fallbackFee, String refundPrefix);

    boolean cancelTrainingBookingAndRefundAtomically(int bookingId, Integer scopedInstructorId,
            String fallbackPrefix);

}
