package com.joysistvi.prestigefitnesscliapp.service;

import com.joysistvi.prestigefitnesscliapp.model.PersonalTraining;
import com.joysistvi.prestigefitnesscliapp.model.User;
import com.joysistvi.prestigefitnesscliapp.repository.PersonalTrainingRepository;
import com.joysistvi.prestigefitnesscliapp.repository.UserRepository;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

public class PersonalTrainingServiceImpl implements PersonalTrainingService {
    private final PersonalTrainingRepository ptRepository;
    private final UserRepository userRepository;

    public PersonalTrainingServiceImpl(PersonalTrainingRepository ptRepository, UserRepository userRepository) {
        this.ptRepository = ptRepository;
        this.userRepository = userRepository;
    }

    @Override
    public List<PersonalTraining> getAllActive() {
        return ptRepository.findAllActive();
    }

    @Override
    public List<PersonalTraining> getAllArchived() {
        return ptRepository.findAllArchived();
    }

    @Override
    public List<PersonalTraining> getByInstructorId(int instructorId) {
        if (instructorId <= 0) {
            System.out.println("Validation Error: Instructor ID must be positive.");
            return new ArrayList<>();
        }
        return ptRepository.findByInstructorId(instructorId);
    }

    @Override
    public PersonalTraining getById(int id) {
        if (id <= 0) {
            System.out.println("Validation Error: Personal Training ID must be positive.");
            return null;
        }
        return ptRepository.findById(id);
    }

    @Override
    public List<PersonalTraining> search(String keyword) {
        if (keyword == null || keyword.trim().isEmpty()) {
            System.out.println("Validation Error: Search keyword cannot be blank.");
            return new ArrayList<>();
        }
        return ptRepository.searchByKeyword(keyword.trim());
    }

    @Override
    public boolean create(int instructorId, String category, String description, BigDecimal hourlyRate) {
        if (instructorId <= 0) {
            System.out.println("Validation Error: Instructor ID must be positive.");
            return false;
        }
        User instructor = userRepository.findById(instructorId);
        if (instructor == null || instructor.isArchived() || !"INSTRUCTOR".equalsIgnoreCase(instructor.getRole())) {
            System.out.println("Validation Error: User ID " + instructorId + " is not a valid active instructor.");
            return false;
        }
        if (category == null || category.trim().isEmpty()) {
            System.out.println("Validation Error: Category cannot be blank.");
            return false;
        }
        if (hourlyRate == null || hourlyRate.compareTo(BigDecimal.ZERO) <= 0) {
            System.out.println("Validation Error: Hourly rate must be greater than 0.");
            return false;
        }

        PersonalTraining pt = new PersonalTraining(
                instructorId,
                category.trim(),
                description != null ? description.trim() : null,
                hourlyRate
        );
        return ptRepository.save(pt);
    }

    @Override
    public boolean update(int id, int instructorId, String category, String description, BigDecimal hourlyRate) {
        if (id <= 0) {
            System.out.println("Validation Error: Personal Training ID must be positive.");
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
        if (category == null || category.trim().isEmpty()) {
            System.out.println("Validation Error: Category cannot be blank.");
            return false;
        }
        if (hourlyRate == null || hourlyRate.compareTo(BigDecimal.ZERO) <= 0) {
            System.out.println("Validation Error: Hourly rate must be greater than 0.");
            return false;
        }

        PersonalTraining existing = ptRepository.findById(id);
        if (existing == null) {
            System.out.println("Error: Personal training record not found.");
            return false;
        }

        PersonalTraining pt = new PersonalTraining(
                instructorId,
                category.trim(),
                description != null ? description.trim() : null,
                hourlyRate
        );
        pt.setId(id);
        return ptRepository.update(pt);
    }

    @Override
    public boolean archive(int id) {
        if (id <= 0) {
            System.out.println("Validation Error: Personal Training ID must be positive.");
            return false;
        }
        return ptRepository.archiveById(id);
    }

    @Override
    public boolean restore(int id) {
        if (id <= 0) {
            System.out.println("Validation Error: Personal Training ID must be positive.");
            return false;
        }
        return ptRepository.restoreById(id);
    }

    @Override
    public boolean delete(int id) {
        if (id <= 0) {
            System.out.println("Validation Error: Personal Training ID must be positive.");
            return false;
        }
        return ptRepository.deleteById(id);
    }
}
