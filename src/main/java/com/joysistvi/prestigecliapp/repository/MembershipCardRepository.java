package com.joysistvi.prestigecliapp.repository;

import com.joysistvi.prestigecliapp.model.MembershipCard;

import java.math.BigDecimal;
import java.util.List;

public interface MembershipCardRepository {

    List<MembershipCard> findAllActive();

    List<MembershipCard> findAllArchived();

    MembershipCard findById(int id);

    MembershipCard findActiveByUserId(int userId);

    boolean save(MembershipCard card);

    boolean update(MembershipCard card);

    boolean updateBalance(int id, BigDecimal newBalance);

    boolean archiveById(int id);

    boolean restoreById(int id);

    boolean deleteById(int id);

    List<MembershipCard> search(String keyword);
}
