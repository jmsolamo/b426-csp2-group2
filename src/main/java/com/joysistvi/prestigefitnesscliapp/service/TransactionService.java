package com.joysistvi.prestigefitnesscliapp.service;

import java.sql.Date;
import java.sql.Time;

public interface TransactionService {

    boolean enrollInClass(int userId, int fitnessClassId);

    boolean subscribeToPlan(int userId, int membershipPlanId);

    boolean bookTraining(int userId, int personalTrainingId,
                         Date bookingDate, Time startTime, Time endTime);
}
