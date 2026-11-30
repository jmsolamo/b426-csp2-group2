package com.joysistvi.prestigefitnesscliapp.service;

import com.joysistvi.prestigefitnesscliapp.model.ClassParticipant;
import com.joysistvi.prestigefitnesscliapp.repository.ClassParticipantRepository;

import java.util.ArrayList;
import java.util.List;

public class ClassParticipantServiceImpl implements ClassParticipantService {

    private final ClassParticipantRepository classParticipantRepository;

    private static final List<String> VALID_STATUSES = List.of("PENDING", "CONFIRMED", "CANCELLED");

    public ClassParticipantServiceImpl(ClassParticipantRepository classParticipantRepository) {
        this.classParticipantRepository = classParticipantRepository;
    }

    @Override
    public List<ClassParticipant> findAllActive() {
        return classParticipantRepository.findAllActive();
    }

    @Override
    public List<ClassParticipant> findAllArchived() {
        return classParticipantRepository.findAllArchived();
    }

    @Override
    public ClassParticipant findById(int id) {
        if (id <= 0) {
            System.out.println("Validation Error: Participant ID must be positive.");
            return null;
        }
        return classParticipantRepository.findById(id);
    }

    @Override
    public List<ClassParticipant> findByUserId(int userId) {
        if (userId <= 0) {
            System.out.println("Validation Error: User ID must be positive.");
            return new ArrayList<>();
        }
        return classParticipantRepository.findByUserId(userId);
    }

    @Override
    public List<ClassParticipant> findByFitnessClassId(int fitnessClassId) {
        if (fitnessClassId <= 0) {
            System.out.println("Validation Error: Fitness Class ID must be positive.");
            return new ArrayList<>();
        }
        return classParticipantRepository.findByFitnessClassId(fitnessClassId);
    }

    @Override
    public ClassParticipant findByUserIdAndClassId(int userId, int fitnessClassId) {
        if (userId <= 0 || fitnessClassId <= 0) {
            return null;
        }
        return classParticipantRepository.findByUserIdAndClassId(userId, fitnessClassId);
    }

    @Override
    public List<ClassParticipant> search(String keyword) {
        if (keyword == null || keyword.trim().isEmpty()) {
            System.out.println("Validation Error: Search keyword cannot be blank.");
            return new ArrayList<>();
        }
        return classParticipantRepository.search(keyword.trim());
    }

    @Override
    public boolean save(ClassParticipant classParticipant) {
        if (classParticipant == null) {
            System.out.println("Validation Error: Participant data is required.");
            return false;
        }
        if (classParticipant.getUserId() <= 0) {
            System.out.println("Validation Error: User ID must be positive.");
            return false;
        }
        if (classParticipant.getFitnessClassId() <= 0) {
            System.out.println("Validation Error: Fitness Class ID must be positive.");
            return false;
        }
        if (!isValidStatus(classParticipant.getStatus())) {
            return false;
        }

        return classParticipantRepository.save(classParticipant);
    }

    @Override
    public boolean update(ClassParticipant classParticipant) {
        if (classParticipant == null || classParticipant.getId() <= 0) {
            System.out.println("Validation Error: Invalid participant data.");
            return false;
        }
        if (classParticipant.getUserId() <= 0) {
            System.out.println("Validation Error: User ID must be positive.");
            return false;
        }
        if (classParticipant.getFitnessClassId() <= 0) {
            System.out.println("Validation Error: Fitness Class ID must be positive.");
            return false;
        }

        ClassParticipant existing = classParticipantRepository.findById(classParticipant.getId());
        if (existing == null) {
            System.out.println("Error: Participant record not found.");
            return false;
        }

        return classParticipantRepository.update(classParticipant);
    }

    @Override
    public boolean updateStatus(int id, String status) {
        if (id <= 0) {
            System.out.println("Validation Error: Participant ID must be positive.");
            return false;
        }
        if (!isValidStatus(status)) {
            return false;
        }

        ClassParticipant existing = classParticipantRepository.findById(id);
        if (existing == null) {
            System.out.println("Error: Participant record not found.");
            return false;
        }

        return classParticipantRepository.updateStatus(id, status.trim().toUpperCase());
    }

    @Override
    public boolean archiveById(int id) {
        if (id <= 0) {
            System.out.println("Validation Error: Participant ID must be positive.");
            return false;
        }
        return classParticipantRepository.archiveById(id);
    }

    @Override
    public boolean restoreById(int id) {
        if (id <= 0) {
            System.out.println("Validation Error: Participant ID must be positive.");
            return false;
        }
        return classParticipantRepository.restoreById(id);
    }

    @Override
    public boolean deleteById(int id) {
        if (id <= 0) {
            System.out.println("Validation Error: Participant ID must be positive.");
            return false;
        }
        return classParticipantRepository.deleteById(id);
    }

    private boolean isValidStatus(String status) {
        if (status == null || status.trim().isEmpty()) {
            System.out.println("Validation Error: Status cannot be blank.");
            return false;
        }
        if (!VALID_STATUSES.contains(status.trim().toUpperCase())) {
            System.out.println("Validation Error: Status must be PENDING, CONFIRMED, or CANCELLED.");
            return false;
        }
        return true;
    }
}
