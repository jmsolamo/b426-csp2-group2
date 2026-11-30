package com.joysistvi.prestigefitnesscliapp.repository;

import com.joysistvi.prestigefitnesscliapp.model.MembershipCard;

import java.math.BigDecimal;
import java.util.List;

public interface MembershipCardRepository {

    List<MembershipCard> findAllActive();

    List<MembershipCard> findAllArchived();

    MembershipCard findById(int id);

    MembershipCard findActiveByUserId(int userId);

    MembershipCard findLostByUserId(int userId);

    List<MembershipCard> findByStatus(String status);

    boolean save(MembershipCard card);

    boolean update(MembershipCard card);

    boolean updateBalance(int id, BigDecimal newBalance);

    boolean archiveById(int id);

    boolean restoreById(int id);

    boolean deleteById(int id);

    List<MembershipCard> search(String keyword);

    int saveReturningId(MembershipCard card);

    boolean updateCardNo(int id, String cardNo);

    String replaceLostCardAtomically(int lostCardId, int userId, BigDecimal balanceToTransfer);
}
