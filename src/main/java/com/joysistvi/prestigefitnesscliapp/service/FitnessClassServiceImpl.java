package com.joysistvi.prestigefitnesscliapp.service;

import com.joysistvi.prestigefitnesscliapp.model.FitnessClass;
import com.joysistvi.prestigefitnesscliapp.model.User;
import com.joysistvi.prestigefitnesscliapp.repository.ClassParticipantRepository;
import com.joysistvi.prestigefitnesscliapp.repository.FitnessClassRepository;
import com.joysistvi.prestigefitnesscliapp.repository.PurchaseHistoryRepository;
import com.joysistvi.prestigefitnesscliapp.repository.UserRepository;

import java.math.BigDecimal;
import java.sql.Date;
import java.sql.Time;
import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

public class FitnessClassServiceImpl implements FitnessClassService {

    private final FitnessClassRepository classRepository;
    private final UserRepository userRepository;
    private final ClassParticipantRepository classParticipantRepository;
    private final PurchaseHistoryRepository purchaseHistoryRepository;

    private static final List<String> VALID_STATUSES = List.of("UPCOMING", "ONGOING", "COMPLETED", "CANCELLED", "RESCHED");

    public FitnessClassServiceImpl(FitnessClassRepository classRepository, UserRepository userRepository,
                                   ClassParticipantRepository classParticipantRepository,
                                   PurchaseHistoryRepository purchaseHistoryRepository) {
        this.classRepository = classRepository;
        this.userRepository = userRepository;
        this.classParticipantRepository = classParticipantRepository;
        this.purchaseHistoryRepository = purchaseHistoryRepository;
    }

    @Override
    public List<FitnessClass> getAllActiveClasses() {
        return classRepository.findAllActive();
    }

    @Override
    public List<FitnessClass> getAllArchivedClasses() {
        return classRepository.findAllArchived();
    }

    @Override
    public FitnessClass getClassById(int id) {
        if (id <= 0) {
            System.out.println("Validation Error: Class ID must be positive.");
            return null;
        }
        return classRepository.findById(id);
    }

    @Override
    public List<FitnessClass> getClassesByInstructorId(int instructorId) {
        if (instructorId <= 0) {
            System.out.println("Validation Error: Instructor ID must be positive.");
            return new ArrayList<>();
        }
        return classRepository.findByInstructorId(instructorId);
    }

    @Override
    public List<FitnessClass> searchClasses(String keyword) {
        if (keyword == null || keyword.trim().isEmpty()) {
            System.out.println("Validation Error: Search keyword cannot be blank.");
            return new ArrayList<>();
        }
        return classRepository.search(keyword.trim());
    }

    @Override
    public boolean createClass(int instructorId, String className, String category, String description,
                               int durationMinutes, BigDecimal classFee, int capacity,
                               Date scheduleDate, Time startTime, Time endTime) {
        if (instructorId <= 0) {
            System.out.println("Validation Error: Instructor ID must be positive.");
            return false;
        }
        User instructor = userRepository.findById(instructorId);
        if (instructor == null || instructor.isArchived() || !"INSTRUCTOR".equalsIgnoreCase(instructor.getRole())) {
            System.out.println("Validation Error: User ID " + instructorId + " is not a valid active instructor.");
            return false;
        }
        if (className == null || className.trim().isEmpty()) {
            System.out.println("Validation Error: Class name cannot be blank.");
            return false;
        }
        if (category == null || category.trim().isEmpty()) {
            System.out.println("Validation Error: Category cannot be blank.");
            return false;
        }
        if (durationMinutes <= 0) {
            System.out.println("Validation Error: Duration must be greater than 0.");
            return false;
        }
        if (classFee == null || classFee.compareTo(BigDecimal.ZERO) < 0) {
            System.out.println("Validation Error: Class fee cannot be negative.");
            return false;
        }
        if (capacity <= 0) {
            System.out.println("Validation Error: Capacity must be greater than 0.");
            return false;
        }
        if (scheduleDate == null) {
            System.out.println("Validation Error: Schedule date is required.");
            return false;
        }
        if (!scheduleDate.toLocalDate().isAfter(LocalDate.now())) {
            System.out.println("Validation Error: Schedule date must be a future date (not today or in the past).");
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
        long expectedMinutes = Duration.between(startTime.toLocalTime(), endTime.toLocalTime()).toMinutes();
        if (durationMinutes != expectedMinutes) {
            System.out.println("Validation Error: Duration must match the difference between start time and end time (" + expectedMinutes + " mins).");
            return false;
        }
        if (hasScheduleConflict(instructorId, scheduleDate, startTime, durationMinutes, -1)) {
            return false;
        }

        FitnessClass fc = new FitnessClass(instructorId, className.trim(), category.trim(),
                description != null ? description.trim() : "", durationMinutes, classFee,
                capacity, scheduleDate, startTime, endTime, "UPCOMING");
        return classRepository.save(fc);
    }

    @Override
    public boolean updateClass(int id, int instructorId, String className, String category,
                               String description, int durationMinutes, BigDecimal classFee,
                               int capacity, Date scheduleDate, Time startTime, Time endTime,
                               String status) {
        if (id <= 0) {
            System.out.println("Validation Error: Class ID must be positive.");
            return false;
        }
        if (instructorId <= 0) {
            System.out.println("Validation Error: Instructor ID must be positive.");
            return false;
        }
        User instructor = userRepository.findById(instructorId);
        if (instructor == null || instructor.isArchived() || !"INSTRUCTOR".equalsIgnoreCase(instructor.getRole())) {
            System.out.println("Validation Error: User ID " + instructorId + " is not a valid active instructor.");
            return false;
        }
        if (className == null || className.trim().isEmpty()) {
            System.out.println("Validation Error: Class name cannot be blank.");
            return false;
        }
        if (category == null || category.trim().isEmpty()) {
            System.out.println("Validation Error: Category cannot be blank.");
            return false;
        }
        if (durationMinutes <= 0) {
            System.out.println("Validation Error: Duration must be greater than 0.");
            return false;
        }
        if (classFee == null || classFee.compareTo(BigDecimal.ZERO) < 0) {
            System.out.println("Validation Error: Class fee cannot be negative.");
            return false;
        }
        if (capacity <= 0) {
            System.out.println("Validation Error: Capacity must be greater than 0.");
            return false;
        }

        String normalizedStatus = null;
        if (status != null && !status.trim().isEmpty()) {
            normalizedStatus = status.trim().toUpperCase();
            if (!VALID_STATUSES.contains(normalizedStatus)) {
                System.out.println("Validation Error: Status must be UPCOMING, ONGOING, COMPLETED, CANCELLED, or RESCHED.");
                return false;
            }
        }

        FitnessClass fc = classRepository.findById(id);
        if (fc == null) {
            System.out.println("Error: Fitness class not found.");
            return false;
        }

        String oldStatus = fc.getStatus();
        Date targetDate = scheduleDate != null ? scheduleDate : fc.getScheduleDate();
        Time targetStart = startTime != null ? startTime : fc.getStartTime();
        Time targetEnd = endTime != null ? endTime : fc.getEndTime();
        String targetStatus = normalizedStatus != null ? normalizedStatus : oldStatus;
        boolean scheduleChanged = (scheduleDate != null && (fc.getScheduleDate() == null
                || !scheduleDate.toLocalDate().equals(fc.getScheduleDate().toLocalDate())))
                || (startTime != null && (fc.getStartTime() == null
                || !startTime.toLocalTime().equals(fc.getStartTime().toLocalTime())))
                || (endTime != null && (fc.getEndTime() == null
                || !endTime.toLocalTime().equals(fc.getEndTime().toLocalTime())));

        if (targetDate != null && targetStart != null) {
            if (targetEnd != null && !targetEnd.after(targetStart)) {
                System.out.println("Validation Error: End time must be after start time.");
                return false;
            }
            if (!"CANCELLED".equalsIgnoreCase(targetStatus)
                    && hasScheduleConflict(instructorId, targetDate, targetStart, durationMinutes, id)) {
                return false;
            }
        }

        fc.setInstructorId(instructorId);
        fc.setClassName(className.trim());
        fc.setCategory(category.trim());
        fc.setDescription(description != null ? description.trim() : "");
        fc.setDurationMinutes(durationMinutes);
        fc.setClassFee(classFee);
        fc.setCapacity(capacity);
        if (scheduleDate != null) fc.setScheduleDate(scheduleDate);
        if (startTime != null) fc.setStartTime(startTime);
        if (endTime != null) fc.setEndTime(endTime);

        if ("CANCELLED".equalsIgnoreCase(targetStatus)) {
            if (!"CANCELLED".equalsIgnoreCase(oldStatus)) {
                fc.setStatus(oldStatus);
                if (!classRepository.update(fc)) {
                    return false;
                }
                return purchaseHistoryRepository.cancelFitnessClassAndRefundAllAtomically(
                        id, classFee, "RF");
            }
            fc.setStatus("CANCELLED");
            return classRepository.update(fc);
        }

        if (normalizedStatus != null) fc.setStatus(normalizedStatus);
        if (!classRepository.update(fc)) {
            return false;
        }
        if ("RESCHED".equalsIgnoreCase(targetStatus)
                && (!"RESCHED".equalsIgnoreCase(oldStatus) || scheduleChanged)) {
            classParticipantRepository.markConfirmedPendingByClassId(id);
        }
        return true;
    }

    @Override
    public boolean cancelClass(int id) {
        if (id <= 0) {
            System.out.println("Validation Error: Class ID must be positive.");
            return false;
        }
        FitnessClass fc = classRepository.findById(id);
        if (fc == null) {
            System.out.println("Error: Fitness class not found.");
            return false;
        }
        if ("CANCELLED".equalsIgnoreCase(fc.getStatus())) {
            System.out.println("Validation Error: Fitness class is already cancelled.");
            return false;
        }
        BigDecimal fallbackFee = fc.getClassFee() != null ? fc.getClassFee() : BigDecimal.ZERO;
        return purchaseHistoryRepository.cancelFitnessClassAndRefundAllAtomically(id, fallbackFee, "RF");
    }

    @Override
    public boolean archiveClass(int id) {
        if (id <= 0) {
            System.out.println("Validation Error: Class ID must be positive.");
            return false;
        }
        return classRepository.archiveById(id);
    }

    @Override
    public boolean restoreClass(int id) {
        if (id <= 0) {
            System.out.println("Validation Error: Class ID must be positive.");
            return false;
        }
        return classRepository.restoreById(id);
    }

    @Override
    public boolean deleteClass(int id) {
        if (id <= 0) {
            System.out.println("Validation Error: Class ID must be positive.");
            return false;
        }
        return classRepository.deleteById(id);
    }

    @Override
    public int getAvailableSlots(int fitnessClassId) {
        if (fitnessClassId <= 0) {
            return 0;
        }
        FitnessClass fc = classRepository.findById(fitnessClassId);
        if (fc == null) {
            return 0;
        }
        int enrolled = classRepository.countParticipants(fitnessClassId);
        return Math.max(0, fc.getCapacity() - enrolled);
    }

    @Override
    public boolean hasScheduleConflict(int instructorId, Date scheduleDate, Time startTime,
                                       int durationMinutes, int excludeClassId) {
        LocalDate targetDate = scheduleDate.toLocalDate();
        LocalTime newStart = startTime.toLocalTime();
        LocalTime newEnd = newStart.plusMinutes(durationMinutes);

        List<FitnessClass> instructorClasses = classRepository.findByInstructorId(instructorId);
        for (FitnessClass existing : instructorClasses) {
            if (excludeClassId > 0 && existing.getId() == excludeClassId) {
                continue;
            }
            if ("CANCELLED".equalsIgnoreCase(existing.getStatus())) {
                continue;
            }
            if (existing.getScheduleDate() == null || !existing.getScheduleDate().toLocalDate().equals(targetDate)) {
                continue;
            }
            if (existing.getStartTime() == null) {
                continue;
            }

            LocalTime existStart = existing.getStartTime().toLocalTime();
            LocalTime existEnd = existing.getDurationMinutes() > 0
                    ? existStart.plusMinutes(existing.getDurationMinutes())
                    : (existing.getEndTime() != null ? existing.getEndTime().toLocalTime() : existStart);

            if (newStart.isBefore(existEnd) && existStart.isBefore(newEnd)) {
                System.out.println("Validation Error: Schedule conflict! Instructor already has '"
                        + existing.getClassName() + "' on " + targetDate
                        + " from " + existStart + " to " + existEnd + ".");
                return true;
            }
        }
        return false;
    }
}
