package com.joysistvi.prestigecliapp.repository;

import com.joysistvi.prestigecliapp.model.MembershipPlan;

import java.util.List;

public interface MembershipPlanRepository {

    List<MembershipPlan> findAllActive();

    List<MembershipPlan> findAllArchived();

    MembershipPlan findById(int id);

    boolean save(MembershipPlan plan);

    boolean update(MembershipPlan plan);

    boolean archiveById(int id);

    boolean restoreById(int id);

    boolean deleteById(int id);

    List<MembershipPlan> search(String keyword);
}
