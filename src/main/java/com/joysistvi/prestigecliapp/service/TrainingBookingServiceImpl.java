package com.joysistvi.prestigecliapp.service;

import com.joysistvi.prestigecliapp.model.PersonalTraining;
import com.joysistvi.prestigecliapp.model.TrainingBooking;
import com.joysistvi.prestigecliapp.repository.PersonalTrainingRepository;
import com.joysistvi.prestigecliapp.repository.TrainingBookingRepository;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.sql.Date;
import java.sql.Time;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;

public class TrainingBookingServiceImpl implements TrainingBookingService {

    private final TrainingBookingRepository bookingRepository;
    private final PersonalTrainingRepository ptRepository;

    private static final List<String> VALID_STATUSES = List.of("PENDING", "CONFIRMED", "CANCELLED", "COMPLETED");

    public TrainingBookingServiceImpl(TrainingBookingRepository bookingRepository,
                                      PersonalTrainingRepository ptRepository) {
        this.bookingRepository = bookingRepository;
        this.ptRepository = ptRepository;
    }

    @Override
    public List<TrainingBooking> getAllActive() {
        return bookingRepository.findAllActive();
    }

    @Override
    public List<TrainingBooking> getAllArchived() {
        return bookingRepository.findAllArchived();
    }

    @Override
    public List<TrainingBooking> getByUserId(int userId) {
        if (userId <= 0) {
            System.out.println("Validation Error: User ID must be positive.");
            return new ArrayList<>();
        }
        return bookingRepository.findByUserId(userId);
    }

    @Override
    public List<TrainingBooking> getByInstructorId(int instructorId) {
        if (instructorId <= 0) {
            System.out.println("Validation Error: Instructor ID must be positive.");
            return new ArrayList<>();
        }
        return bookingRepository.findByInstructorId(instructorId);
    }

    @Override
    public TrainingBooking getById(int id) {
        if (id <= 0) {
            System.out.println("Validation Error: Booking ID must be positive.");
            return null;
        }
        return bookingRepository.findById(id);
    }

    @Override
    public boolean bookSession(int userId, int personalTrainingId, Date bookingDate, Time startTime, Time endTime) {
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

        PersonalTraining pt = ptRepository.findById(personalTrainingId);
        if (pt == null) {
            System.out.println("Error: Personal training record not found.");
            return false;
        }
        if (pt.getHourlyRate() == null || pt.getHourlyRate().compareTo(BigDecimal.ZERO) <= 0) {
            System.out.println("Error: Personal training has an invalid hourly rate.");
            return false;
        }

        long minutes = Duration.between(startTime.toLocalTime(), endTime.toLocalTime()).toMinutes();
        BigDecimal totalHours = BigDecimal.valueOf(minutes)
                .divide(BigDecimal.valueOf(60), 2, RoundingMode.HALF_UP);
        BigDecimal totalAmount = totalHours.multiply(pt.getHourlyRate()).setScale(2, RoundingMode.HALF_UP);

        TrainingBooking booking = new TrainingBooking(
                userId,
                personalTrainingId,
                bookingDate,
                startTime,
                endTime,
                totalHours,
                totalAmount,
                "CONFIRMED"
        );
        return bookingRepository.save(booking);
    }

    @Override
    public boolean updateStatus(int id, String status) {
        if (id <= 0) {
            System.out.println("Validation Error: Booking ID must be positive.");
            return false;
        }
        if (status == null || status.trim().isEmpty()) {
            System.out.println("Validation Error: Status cannot be blank.");
            return false;
        }
        String normalizedStatus = status.trim().toUpperCase();
        if (!VALID_STATUSES.contains(normalizedStatus)) {
            System.out.println("Validation Error: Status must be PENDING, CONFIRMED, CANCELLED, or COMPLETED.");
            return false;
        }

        TrainingBooking existing = bookingRepository.findById(id);
        if (existing == null) {
            System.out.println("Error: Booking not found.");
            return false;
        }

        return bookingRepository.updateStatus(id, normalizedStatus);
    }

    @Override
    public boolean cancelBooking(int id) {
        if (id <= 0) {
            System.out.println("Validation Error: Booking ID must be positive.");
            return false;
        }

        TrainingBooking tb = bookingRepository.findById(id);
        if (tb == null) {
            System.out.println("Error: Booking not found.");
            return false;
        }
        if ("CANCELLED".equalsIgnoreCase(tb.getStatus())) {
            System.out.println("Error: Booking is already cancelled.");
            return false;
        }
        if ("COMPLETED".equalsIgnoreCase(tb.getStatus())) {
            System.out.println("Error: Cannot cancel a completed booking.");
            return false;
        }

        return bookingRepository.updateStatus(id, "CANCELLED");
    }

    @Override
    public boolean archive(int id) {
        if (id <= 0) {
            System.out.println("Validation Error: Booking ID must be positive.");
            return false;
        }
        return bookingRepository.archiveById(id);
    }

    @Override
    public boolean restore(int id) {
        if (id <= 0) {
            System.out.println("Validation Error: Booking ID must be positive.");
            return false;
        }
        return bookingRepository.restoreById(id);
    }

    @Override
    public boolean delete(int id) {
        if (id <= 0) {
            System.out.println("Validation Error: Booking ID must be positive.");
            return false;
        }
        return bookingRepository.deleteById(id);
    }
}
