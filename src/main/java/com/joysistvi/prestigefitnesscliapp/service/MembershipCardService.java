package com.joysistvi.prestigefitnesscliapp.service;

import com.joysistvi.prestigefitnesscliapp.model.MembershipCard;

import java.util.List;

public interface MembershipCardService {

    List<MembershipCard> getAllActiveCards();

    List<MembershipCard> getAllArchivedCards();

    MembershipCard getCardById(int id);

    MembershipCard getActiveCardByUserId(int userId);

    boolean createCard(int userId);

    boolean updateCardStatus(int id, String status);

    boolean archiveCard(int id);

    boolean restoreCard(int id);

    boolean deleteCard(int id);

    List<MembershipCard> searchCards(String keyword);

    boolean activateCardForMember(int userId, java.math.BigDecimal initialTopup);

    boolean blockLostCard(int userId);

    boolean reportLostForReplacement(int userId);

    MembershipCard getLostCardByUserId(int userId);

    List<MembershipCard> getLostCards();

    String approveLostCardReplacement(int cardId);
}
