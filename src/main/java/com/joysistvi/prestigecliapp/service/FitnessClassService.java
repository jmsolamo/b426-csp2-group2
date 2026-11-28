package com.joysistvi.prestigecliapp.service;

import com.joysistvi.prestigecliapp.model.FitnessClass;

import java.math.BigDecimal;
import java.sql.Date;
import java.sql.Time;
import java.util.List;

public interface FitnessClassService {

    List<FitnessClass> getAllActiveClasses();

    List<FitnessClass> getAllArchivedClasses();

    FitnessClass getClassById(int id);

    List<FitnessClass> getClassesByInstructorId(int instructorId);

    boolean createClass(int instructorId, String className, String category, String description,
                        int durationMinutes, BigDecimal classFee, int capacity,
                        Date scheduleDate, Time startTime, Time endTime);

    boolean updateClass(int id, int instructorId, String className, String category,
                        String description, int durationMinutes, BigDecimal classFee,
                        int capacity, Date scheduleDate, Time startTime, Time endTime, String status);

    boolean archiveClass(int id);

    boolean restoreClass(int id);

    boolean deleteClass(int id);

    List<FitnessClass> searchClasses(String keyword);
}
