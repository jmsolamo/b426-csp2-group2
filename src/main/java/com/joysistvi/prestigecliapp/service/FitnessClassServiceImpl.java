package com.joysistvi.prestigecliapp.service;

import com.joysistvi.prestigecliapp.model.FitnessClass;
import com.joysistvi.prestigecliapp.repository.FitnessClassRepository;

import java.math.BigDecimal;
import java.sql.Date;
import java.sql.Time;
import java.util.ArrayList;
import java.util.List;

public class FitnessClassServiceImpl implements FitnessClassService {

    private final FitnessClassRepository classRepository;

    public FitnessClassServiceImpl(FitnessClassRepository classRepository) {
        this.classRepository = classRepository;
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
        if (startTime == null || endTime == null) {
            System.out.println("Validation Error: Start time and end time are required.");
            return false;
        }
        if (!endTime.after(startTime)) {
            System.out.println("Validation Error: End time must be after start time.");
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

        FitnessClass fc = classRepository.findById(id);
        if (fc == null) {
            System.out.println("Error: Fitness class not found.");
            return false;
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
        if (status != null && !status.trim().isEmpty()) fc.setStatus(status.trim().toUpperCase());

        return classRepository.update(fc);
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
}
