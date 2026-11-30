package com.joysistvi.prestigefitnesscliapp.repository;

import java.math.BigDecimal;
import java.sql.Date;
import java.sql.Time;

public interface TransactionRepository {

    boolean enrollInClassAtomically(int userId, int fitnessClassId, int membershipCardId,
                                    BigDecimal classFee, String purchaseRef);

    boolean subscribeMemberAtomically(int userId, int membershipPlanId, int membershipCardId,
                                      BigDecimal planPrice, Date startDate, Date expirationDate,
                                      String purchaseRef);

    boolean bookTrainingAtomically(int userId, int personalTrainingId, int membershipCardId,
                                   BigDecimal totalAmount, Date bookingDate, Time startTime,
                                   Time endTime, BigDecimal totalHours, String purchaseRef);
}
