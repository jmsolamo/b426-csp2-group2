package com.joysistvi.prestigefitnesscliapp.service;

import com.joysistvi.prestigefitnesscliapp.model.SubscribedMember;

import java.util.List;

public interface SubscribedMemberService {

    List<SubscribedMember> findAllActive();
    List<SubscribedMember> findAllArchived();
    SubscribedMember findById(int id);
    List<SubscribedMember> findByUserId(int userId);
    List<SubscribedMember> findByMembershipPlanId(int membershipPlanId);
    List<SubscribedMember> search(String keyword);
    boolean save(SubscribedMember subscribedMember);
    boolean update(SubscribedMember subscribedMember);
    boolean updateStatus(int id, String status);
    boolean archiveById(int id);
    boolean restoreById(int id);
    boolean deleteById(int id);

}
