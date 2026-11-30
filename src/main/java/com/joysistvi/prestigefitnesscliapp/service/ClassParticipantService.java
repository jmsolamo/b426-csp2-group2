package com.joysistvi.prestigefitnesscliapp.service;

import com.joysistvi.prestigefitnesscliapp.model.ClassParticipant;

import java.util.List;

public interface ClassParticipantService {

    List<ClassParticipant> findAllActive();
    List<ClassParticipant> findAllArchived();
    ClassParticipant findById(int id);
    List<ClassParticipant> findByUserId(int userId);
    List<ClassParticipant> findByFitnessClassId(int fitnessClassId);
    ClassParticipant findByUserIdAndClassId(int userId, int fitnessClassId);
    List<ClassParticipant> search(String keyword);
    boolean save(ClassParticipant classParticipant);
    boolean update(ClassParticipant classParticipant);
    boolean updateStatus(int id, String status);
    boolean archiveById(int id);
    boolean restoreById(int id);
    boolean deleteById(int id);

}
