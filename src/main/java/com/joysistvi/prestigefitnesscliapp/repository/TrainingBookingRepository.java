package com.joysistvi.prestigefitnesscliapp.repository;

import com.joysistvi.prestigefitnesscliapp.model.TrainingBooking;
import java.sql.Date;
import java.sql.Time;
import java.util.List;

public interface TrainingBookingRepository {
    List<TrainingBooking> findAllActive();
    List<TrainingBooking> findAllArchived();
    List<TrainingBooking> findByUserId(int userId);
    List<TrainingBooking> findByInstructorId(int instructorId);
    TrainingBooking findScheduleConflict(int instructorId, Date bookingDate, Time startTime, Time endTime);
    TrainingBooking findById(int id);
    boolean save(TrainingBooking booking);
    int saveAndReturnId(TrainingBooking booking);
    boolean updateStatus(int id, String status);
    boolean archiveById(int id);
    boolean restoreById(int id);
    boolean deleteById(int id);
}