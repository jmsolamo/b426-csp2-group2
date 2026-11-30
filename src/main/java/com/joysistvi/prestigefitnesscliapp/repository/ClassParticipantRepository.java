package com.joysistvi.prestigefitnesscliapp.repository;

import com.joysistvi.prestigefitnesscliapp.model.ClassParticipant;

import java.util.List;

public interface ClassParticipantRepository {

    List<ClassParticipant> findAllActive();
    List<ClassParticipant> findAllArchived();
    ClassParticipant findById(int id);
    List<ClassParticipant> findByUserId(int userId);
    List<ClassParticipant> findByFitnessClassId(int fitnessClassId);
    List<ClassParticipant> search(String keyword);
    ClassParticipant findByUserIdAndClassId(int userId, int fitnessClassId);
    boolean save(ClassParticipant classParticipant);
    boolean update(ClassParticipant classParticipant);
    boolean updateStatus(int id, String status);
    boolean markConfirmedPendingByClassId(int fitnessClassId);
    boolean archiveById(int id);
    boolean restoreById(int id);
    boolean deleteById(int id);

}
