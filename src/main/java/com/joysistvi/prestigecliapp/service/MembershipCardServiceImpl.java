package com.joysistvi.prestigecliapp.service;

import com.joysistvi.prestigecliapp.model.MembershipCard;
import com.joysistvi.prestigecliapp.repository.MembershipCardRepository;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

public class MembershipCardServiceImpl implements MembershipCardService {

    private final MembershipCardRepository cardRepository;

    public MembershipCardServiceImpl(MembershipCardRepository cardRepository) {
        this.cardRepository = cardRepository;
    }

    @Override
    public List<MembershipCard> getAllActiveCards() {
        return cardRepository.findAllActive();
    }

    @Override
    public List<MembershipCard> getAllArchivedCards() {
        return cardRepository.findAllArchived();
    }

    @Override
    public MembershipCard getCardById(int id) {
        if (id <= 0) {
            System.out.println("Validation Error: Card ID must be positive.");
            return null;
        }
        return cardRepository.findById(id);
    }

    @Override
    public MembershipCard getActiveCardByUserId(int userId) {
        if (userId <= 0) {
            System.out.println("Validation Error: User ID must be positive.");
            return null;
        }
        return cardRepository.findActiveByUserId(userId);
    }

    @Override
    public List<MembershipCard> searchCards(String keyword) {
        if (keyword == null || keyword.trim().isEmpty()) {
            System.out.println("Validation Error: Search keyword cannot be blank.");
            return new ArrayList<>();
        }
        return cardRepository.search(keyword.trim());
    }

    @Override
    public boolean createCard(int userId, String cardNo) {
        if (userId <= 0) {
            System.out.println("Validation Error: User ID must be positive.");
            return false;
        }
        if (cardNo == null || cardNo.trim().isEmpty()) {
            System.out.println("Validation Error: Card number cannot be blank.");
            return false;
        }

        MembershipCard existing = cardRepository.findActiveByUserId(userId);
        if (existing != null) {
            System.out.println("Validation Error: User already has an active membership card.");
            return false;
        }

        MembershipCard card = new MembershipCard(userId, cardNo.trim(), BigDecimal.ZERO, "ACTIVE");
        return cardRepository.save(card);
    }

    @Override
    public boolean updateCardStatus(int id, String status) {
        if (id <= 0) {
            System.out.println("Validation Error: Card ID must be positive.");
            return false;
        }
        if (status == null || status.trim().isEmpty()) {
            System.out.println("Validation Error: Status cannot be blank.");
            return false;
        }
        String normalizedStatus = status.trim().toUpperCase();
        if (!normalizedStatus.equals("ACTIVE") && !normalizedStatus.equals("LOST")
                && !normalizedStatus.equals("BLOCKED") && !normalizedStatus.equals("REPLACED")) {
            System.out.println("Validation Error: Status must be ACTIVE, LOST, BLOCKED, or REPLACED.");
            return false;
        }

        MembershipCard card = cardRepository.findById(id);
        if (card == null) {
            System.out.println("Error: Membership card not found.");
            return false;
        }

        card.setStatus(normalizedStatus);
        return cardRepository.update(card);
    }

    @Override
    public boolean archiveCard(int id) {
        if (id <= 0) {
            System.out.println("Validation Error: Card ID must be positive.");
            return false;
        }
        return cardRepository.archiveById(id);
    }

    @Override
    public boolean restoreCard(int id) {
        if (id <= 0) {
            System.out.println("Validation Error: Card ID must be positive.");
            return false;
        }
        return cardRepository.restoreById(id);
    }

    @Override
    public boolean deleteCard(int id) {
        if (id <= 0) {
            System.out.println("Validation Error: Card ID must be positive.");
            return false;
        }
        return cardRepository.deleteById(id);
    }
}
