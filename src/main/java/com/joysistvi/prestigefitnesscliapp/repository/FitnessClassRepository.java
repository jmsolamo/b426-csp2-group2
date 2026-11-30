package com.joysistvi.prestigefitnesscliapp.repository;

import com.joysistvi.prestigefitnesscliapp.model.FitnessClass;

import java.util.List;

public interface FitnessClassRepository {

    List<FitnessClass> findAllActive();

    List<FitnessClass> findAllArchived();

    FitnessClass findById(int id);

    List<FitnessClass> findByInstructorId(int instructorId);

    int countParticipants(int fitnessClassId);

    boolean save(FitnessClass fitnessClass);

    boolean update(FitnessClass fitnessClass);

    boolean archiveById(int id);

    boolean restoreById(int id);

    boolean deleteById(int id);

    List<FitnessClass> search(String keyword);
}
