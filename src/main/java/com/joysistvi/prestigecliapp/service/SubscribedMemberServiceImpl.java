package com.joysistvi.prestigecliapp.service;

import com.joysistvi.prestigecliapp.model.SubscribedMember;
import com.joysistvi.prestigecliapp.repository.SubscribedMemberRepository;

import java.sql.Date;
import java.util.ArrayList;
import java.util.List;

public class SubscribedMemberServiceImpl implements SubscribedMemberService {

    private final SubscribedMemberRepository subscribedMemberRepository;

    private static final List<String> VALID_STATUSES = List.of("PENDING", "ACTIVE", "EXPIRED", "CANCELLED");

    public SubscribedMemberServiceImpl(SubscribedMemberRepository subscribedMemberRepository) {
        this.subscribedMemberRepository = subscribedMemberRepository;
    }

    @Override
    public List<SubscribedMember> findAllActive() {
        return subscribedMemberRepository.findAllActive();
    }

    @Override
    public List<SubscribedMember> findAllArchived() {
        return subscribedMemberRepository.findAllArchived();
    }

    @Override
    public SubscribedMember findById(int id) {
        if (id <= 0) {
            System.out.println("Validation Error: Subscription ID must be positive.");
            return null;
        }
        return subscribedMemberRepository.findById(id);
    }

    @Override
    public List<SubscribedMember> findByUserId(int userId) {
        if (userId <= 0) {
            System.out.println("Validation Error: User ID must be positive.");
            return new ArrayList<>();
        }
        return subscribedMemberRepository.findByUserId(userId);
    }

    @Override
    public List<SubscribedMember> findByMembershipPlanId(int membershipPlanId) {
        if (membershipPlanId <= 0) {
            System.out.println("Validation Error: Membership Plan ID must be positive.");
            return new ArrayList<>();
        }
        return subscribedMemberRepository.findByMembershipPlanId(membershipPlanId);
    }

    @Override
    public List<SubscribedMember> search(String keyword) {
        if (keyword == null || keyword.trim().isEmpty()) {
            System.out.println("Validation Error: Search keyword cannot be blank.");
            return new ArrayList<>();
        }
        return subscribedMemberRepository.search(keyword.trim());
    }

    @Override
    public boolean save(SubscribedMember subscribedMember) {
        if (subscribedMember == null) {
            System.out.println("Validation Error: Subscribed member data is required.");
            return false;
        }
        if (subscribedMember.getUserId() <= 0) {
            System.out.println("Validation Error: User ID must be positive.");
            return false;
        }
        if (subscribedMember.getMembershipPlanId() <= 0) {
            System.out.println("Validation Error: Membership Plan ID must be positive.");
            return false;
        }
        if (subscribedMember.getStartDate() == null) {
            System.out.println("Validation Error: Start date is required.");
            return false;
        }
        if (subscribedMember.getExpirationDate() == null) {
            System.out.println("Validation Error: Expiration date is required.");
            return false;
        }
        if (subscribedMember.getExpirationDate().before(subscribedMember.getStartDate())) {
            System.out.println("Validation Error: Expiration date must be on or after start date.");
            return false;
        }
        if (!isValidStatus(subscribedMember.getStatus())) {
            return false;
        }

        return subscribedMemberRepository.save(subscribedMember);
    }

    @Override
    public boolean update(SubscribedMember subscribedMember) {
        if (subscribedMember == null || subscribedMember.getId() <= 0) {
            System.out.println("Validation Error: Invalid subscription data.");
            return false;
        }
        if (subscribedMember.getUserId() <= 0) {
            System.out.println("Validation Error: User ID must be positive.");
            return false;
        }
        if (subscribedMember.getMembershipPlanId() <= 0) {
            System.out.println("Validation Error: Membership Plan ID must be positive.");
            return false;
        }
        if (subscribedMember.getStartDate() == null) {
            System.out.println("Validation Error: Start date is required.");
            return false;
        }
        if (subscribedMember.getExpirationDate() == null) {
            System.out.println("Validation Error: Expiration date is required.");
            return false;
        }
        if (subscribedMember.getExpirationDate().before(subscribedMember.getStartDate())) {
            System.out.println("Validation Error: Expiration date must be on or after start date.");
            return false;
        }

        SubscribedMember existing = subscribedMemberRepository.findById(subscribedMember.getId());
        if (existing == null) {
            System.out.println("Error: Subscription not found.");
            return false;
        }

        return subscribedMemberRepository.update(subscribedMember);
    }

    @Override
    public boolean updateStatus(int id, String status) {
        if (id <= 0) {
            System.out.println("Validation Error: Subscription ID must be positive.");
            return false;
        }
        if (!isValidStatus(status)) {
            return false;
        }

        SubscribedMember existing = subscribedMemberRepository.findById(id);
        if (existing == null) {
            System.out.println("Error: Subscription not found.");
            return false;
        }

        return subscribedMemberRepository.updateStatus(id, status.trim().toUpperCase());
    }

    @Override
    public boolean archiveById(int id) {
        if (id <= 0) {
            System.out.println("Validation Error: Subscription ID must be positive.");
            return false;
        }
        return subscribedMemberRepository.archiveById(id);
    }

    @Override
    public boolean restoreById(int id) {
        if (id <= 0) {
            System.out.println("Validation Error: Subscription ID must be positive.");
            return false;
        }
        return subscribedMemberRepository.restoreById(id);
    }

    @Override
    public boolean deleteById(int id) {
        if (id <= 0) {
            System.out.println("Validation Error: Subscription ID must be positive.");
            return false;
        }
        return subscribedMemberRepository.deleteById(id);
    }

    private boolean isValidStatus(String status) {
        if (status == null || status.trim().isEmpty()) {
            System.out.println("Validation Error: Status cannot be blank.");
            return false;
        }
        if (!VALID_STATUSES.contains(status.trim().toUpperCase())) {
            System.out.println("Validation Error: Status must be PENDING, ACTIVE, EXPIRED, or CANCELLED.");
            return false;
        }
        return true;
    }
}
