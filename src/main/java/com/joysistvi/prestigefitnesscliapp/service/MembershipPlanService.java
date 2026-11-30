package com.joysistvi.prestigefitnesscliapp.service;

import com.joysistvi.prestigefitnesscliapp.model.MembershipPlan;

import java.math.BigDecimal;
import java.util.List;

public interface MembershipPlanService {

    List<MembershipPlan> getAllActivePlans();

    List<MembershipPlan> getAllArchivedPlans();

    MembershipPlan getPlanById(int id);

    boolean createPlan(String planName, String description, int duration, BigDecimal price);

    boolean updatePlan(int id, String planName, String description, int duration, BigDecimal price);

    boolean archivePlan(int id);

    boolean restorePlan(int id);

    boolean deletePlan(int id);

    List<MembershipPlan> searchPlans(String keyword);
}
