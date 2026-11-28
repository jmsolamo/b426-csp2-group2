package com.joysistvi.prestigecliapp.service;

import com.joysistvi.prestigecliapp.model.MembershipCard;

import java.math.BigDecimal;
import java.util.List;

public interface MembershipCardService {

    List<MembershipCard> getAllActiveCards();

    List<MembershipCard> getAllArchivedCards();

    MembershipCard getCardById(int id);

    MembershipCard getActiveCardByUserId(int userId);

    boolean createCard(int userId, String cardNo);

    boolean updateCardStatus(int id, String status);

    boolean archiveCard(int id);

    boolean restoreCard(int id);

    boolean deleteCard(int id);

    List<MembershipCard> searchCards(String keyword);
}
