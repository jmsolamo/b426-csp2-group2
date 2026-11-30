package com.joysistvi.prestigefitnesscliapp.service;

import com.joysistvi.prestigefitnesscliapp.model.PurchaseHistory;

import java.sql.Date;
import java.sql.Time;
import java.util.List;

public interface PurchaseHistoryService {

    List<PurchaseHistory> findAll();
    PurchaseHistory findById(int id);
    List<PurchaseHistory> findByMembershipCardId(int membershipCardId);
    PurchaseHistory findByPurchaseReference(String purchaseReference);
    List<PurchaseHistory> findByCategory(String category);
    List<PurchaseHistory> search(String keyword);
    boolean save(PurchaseHistory purchaseHistory);
    boolean deleteById(int id);

    boolean enrollInClass(int userId, int fitnessClassId);
    boolean hasActiveSubscription(int userId);
    boolean subscribeToPlan(int userId, int membershipPlanId);
    boolean bookTraining(int userId, int personalTrainingId, Date bookingDate, Time startTime, Time endTime);
    boolean refundRescheduledClass(int userId, int fitnessClassId);
    boolean cancelInstructorTrainingSchedule(int instructorId, int bookingId);

}
