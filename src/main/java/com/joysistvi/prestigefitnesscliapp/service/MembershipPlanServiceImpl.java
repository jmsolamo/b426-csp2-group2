package com.joysistvi.prestigefitnesscliapp.service;

import com.joysistvi.prestigefitnesscliapp.model.MembershipPlan;
import com.joysistvi.prestigefitnesscliapp.repository.MembershipPlanRepository;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

public class MembershipPlanServiceImpl implements MembershipPlanService {

    private final MembershipPlanRepository planRepository;

    public MembershipPlanServiceImpl(MembershipPlanRepository planRepository) {
        this.planRepository = planRepository;
    }

    @Override
    public List<MembershipPlan> getAllActivePlans() {
        return planRepository.findAllActive();
    }

    @Override
    public List<MembershipPlan> getAllArchivedPlans() {
        return planRepository.findAllArchived();
    }

    @Override
    public MembershipPlan getPlanById(int id) {
        if (id <= 0) {
            System.out.println("Validation Error: Plan ID must be positive.");
            return null;
        }
        return planRepository.findById(id);
    }

    @Override
    public List<MembershipPlan> searchPlans(String keyword) {
        if (keyword == null || keyword.trim().isEmpty()) {
            System.out.println("Validation Error: Search keyword cannot be blank.");
            return new ArrayList<>();
        }
        return planRepository.search(keyword.trim());
    }

    @Override
    public boolean createPlan(String planName, String description, int duration, BigDecimal price) {
        if (planName == null || planName.trim().isEmpty()) {
            System.out.println("Validation Error: Plan name cannot be blank.");
            return false;
        }
        if (duration <= 0) {
            System.out.println("Validation Error: Duration must be greater than 0.");
            return false;
        }
        if (price == null || price.compareTo(BigDecimal.ZERO) <= 0) {
            System.out.println("Validation Error: Price must be greater than 0.");
            return false;
        }

        MembershipPlan plan = new MembershipPlan(planName.trim(),
                description != null ? description.trim() : "", duration, price);
        return planRepository.save(plan);
    }

    @Override
    public boolean updatePlan(int id, String planName, String description, int duration, BigDecimal price) {
        if (id <= 0) {
            System.out.println("Validation Error: Plan ID must be positive.");
            return false;
        }
        if (planName == null || planName.trim().isEmpty()) {
            System.out.println("Validation Error: Plan name cannot be blank.");
            return false;
        }
        if (duration <= 0) {
            System.out.println("Validation Error: Duration must be greater than 0.");
            return false;
        }
        if (price == null || price.compareTo(BigDecimal.ZERO) <= 0) {
            System.out.println("Validation Error: Price must be greater than 0.");
            return false;
        }

        MembershipPlan plan = planRepository.findById(id);
        if (plan == null) {
            System.out.println("Error: Membership plan not found.");
            return false;
        }

        plan.setPlanName(planName.trim());
        plan.setDescription(description != null ? description.trim() : "");
        plan.setDuration(duration);
        plan.setPrice(price);
        return planRepository.update(plan);
    }

    @Override
    public boolean archivePlan(int id) {
        if (id <= 0) {
            System.out.println("Validation Error: Plan ID must be positive.");
            return false;
        }
        return planRepository.archiveById(id);
    }

    @Override
    public boolean restorePlan(int id) {
        if (id <= 0) {
            System.out.println("Validation Error: Plan ID must be positive.");
            return false;
        }
        return planRepository.restoreById(id);
    }

    @Override
    public boolean deletePlan(int id) {
        if (id <= 0) {
            System.out.println("Validation Error: Plan ID must be positive.");
            return false;
        }
        return planRepository.deleteById(id);
    }
}
