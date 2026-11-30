package com.joysistvi.prestigefitnesscliapp.service;

import com.joysistvi.prestigefitnesscliapp.model.MembershipCard;
import com.joysistvi.prestigefitnesscliapp.repository.MembershipCardRepository;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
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
    public boolean createCard(int userId) {
        if (userId <= 0) {
            System.out.println("Validation Error: User ID must be positive.");
            return false;
        }

        MembershipCard existing = cardRepository.findActiveByUserId(userId);
        if (existing != null) {
            System.out.println("Validation Error: User already has an active membership card.");
            return false;
        }

        String cardNo = createWithGeneratedCardNo(userId, BigDecimal.ZERO);
        if (cardNo == null) {
            return false;
        }

        System.out.println("Generated Card No: " + cardNo);
        return true;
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

    @Override
    public boolean activateCardForMember(int userId, BigDecimal initialTopup) {
        if (userId <= 0) {
            System.out.println("Validation Error: User ID must be positive.");
            return false;
        }
        if (initialTopup == null || initialTopup.compareTo(new BigDecimal("250")) < 0) {
            System.out.println("Validation Error: Initial top-up must be at least PHP 250.00.");
            return false;
        }

        MembershipCard existing = cardRepository.findActiveByUserId(userId);
        if (existing != null) {
            System.out.println("Validation Error: You already have an active membership card.");
            return false;
        }

        String cardNo = createWithGeneratedCardNo(userId, initialTopup);
        if (cardNo == null) {
            return false;
        }

        System.out.println("Membership card activated! Card No: " + cardNo);
        System.out.printf("Initial Balance: PHP %.2f%n", initialTopup);
        return true;
    }

    private String createWithGeneratedCardNo(int userId, BigDecimal balance) {
        MembershipCard card = new MembershipCard(userId, "TEMP", balance, "ACTIVE");
        int generatedId = cardRepository.saveReturningId(card);
        if (generatedId <= 0) {
            System.out.println("Error: Failed to create membership card.");
            return null;
        }

        String dateStr = LocalDate.now().format(DateTimeFormatter.ofPattern("MMddyyyy"));
        String cardNo = "PRST" + dateStr + String.format("%02d", generatedId);

        if (!cardRepository.updateCardNo(generatedId, cardNo)) {
            System.out.println("Error: Card created but failed to set card number.");
            return null;
        }

        return cardNo;
    }

    @Override
    public boolean blockLostCard(int userId) {
        if (userId <= 0) {
            System.out.println("Validation Error: User ID must be positive.");
            return false;
        }
        MembershipCard card = cardRepository.findActiveByUserId(userId);
        if (card == null) {
            System.out.println("Error: No active membership card found.");
            return false;
        }
        card.setStatus("BLOCKED");
        return cardRepository.update(card);
    }

    @Override
    public boolean reportLostForReplacement(int userId) {
        if (userId <= 0) {
            System.out.println("Validation Error: User ID must be positive.");
            return false;
        }
        MembershipCard card = cardRepository.findActiveByUserId(userId);
        if (card == null) {
            System.out.println("Error: No active membership card found.");
            return false;
        }
        card.setStatus("LOST");
        return cardRepository.update(card);
    }

    @Override
    public MembershipCard getLostCardByUserId(int userId) {
        if (userId <= 0) {
            return null;
        }
        return cardRepository.findLostByUserId(userId);
    }

    @Override
    public List<MembershipCard> getLostCards() {
        return cardRepository.findByStatus("LOST");
    }

    @Override
    public String approveLostCardReplacement(int cardId) {
        if (cardId <= 0) {
            System.out.println("Validation Error: Card ID must be positive.");
            return null;
        }
        MembershipCard lostCard = cardRepository.findById(cardId);
        if (lostCard == null || !"LOST".equalsIgnoreCase(lostCard.getStatus())) {
            System.out.println("Validation Error: Card ID " + cardId + " is not pending lost replacement.");
            return null;
        }
        BigDecimal balanceToTransfer = lostCard.getBalance() != null ? lostCard.getBalance() : BigDecimal.ZERO;
        return cardRepository.replaceLostCardAtomically(lostCard.getId(), lostCard.getUserId(), balanceToTransfer);
    }
}
