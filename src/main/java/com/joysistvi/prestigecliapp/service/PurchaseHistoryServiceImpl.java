package com.joysistvi.prestigecliapp.service;

import com.joysistvi.prestigecliapp.model.PurchaseHistory;
import com.joysistvi.prestigecliapp.repository.PurchaseHistoryRepository;

import java.util.ArrayList;
import java.util.List;

public class PurchaseHistoryServiceImpl implements PurchaseHistoryService {

    private final PurchaseHistoryRepository purchaseHistoryRepository;

    private static final List<String> VALID_TYPES = List.of("CLASS", "PERSONAL_TRAINING", "MEMBERSHIP");
    private static final List<String> VALID_STATUSES = List.of("PENDING", "COMPLETED", "FAILED", "CANCELLED", "REFUNDED");

    public PurchaseHistoryServiceImpl(PurchaseHistoryRepository purchaseHistoryRepository) {
        this.purchaseHistoryRepository = purchaseHistoryRepository;
    }

    @Override
    public List<PurchaseHistory> findAll() {
        return purchaseHistoryRepository.findAll();
    }

    @Override
    public PurchaseHistory findById(int id) {
        if (id <= 0) {
            System.out.println("Validation Error: Purchase ID must be positive.");
            return null;
        }
        return purchaseHistoryRepository.findById(id);
    }

    @Override
    public List<PurchaseHistory> findByMembershipCardId(int membershipCardId) {
        if (membershipCardId <= 0) {
            System.out.println("Validation Error: Membership Card ID must be positive.");
            return new ArrayList<>();
        }
        return purchaseHistoryRepository.findByMembershipCardId(membershipCardId);
    }

    @Override
    public PurchaseHistory findByPurchaseReference(String purchaseReference) {
        if (purchaseReference == null || purchaseReference.trim().isEmpty()) {
            System.out.println("Validation Error: Purchase reference cannot be blank.");
            return null;
        }
        return purchaseHistoryRepository.findByPurchaseReference(purchaseReference.trim());
    }

    @Override
    public List<PurchaseHistory> findByPurchaseType(String purchaseType) {
        if (purchaseType == null || purchaseType.trim().isEmpty()) {
            System.out.println("Validation Error: Purchase type cannot be blank.");
            return new ArrayList<>();
        }
        String normalizedType = purchaseType.trim().toUpperCase();
        if (!VALID_TYPES.contains(normalizedType)) {
            System.out.println("Validation Error: Purchase type must be CLASS, PERSONAL_TRAINING, or MEMBERSHIP.");
            return new ArrayList<>();
        }
        return purchaseHistoryRepository.findByPurchaseType(normalizedType);
    }

    @Override
    public List<PurchaseHistory> search(String keyword) {
        if (keyword == null || keyword.trim().isEmpty()) {
            System.out.println("Validation Error: Search keyword cannot be blank.");
            return new ArrayList<>();
        }
        return purchaseHistoryRepository.search(keyword.trim());
    }

    @Override
    public boolean save(PurchaseHistory purchaseHistory) {
        if (purchaseHistory == null) {
            System.out.println("Validation Error: Purchase data is required.");
            return false;
        }
        if (purchaseHistory.getMembershipCardId() <= 0) {
            System.out.println("Validation Error: Membership Card ID must be positive.");
            return false;
        }
        if (purchaseHistory.getPurchaseReference() == null || purchaseHistory.getPurchaseReference().trim().isEmpty()) {
            System.out.println("Validation Error: Purchase reference cannot be blank.");
            return false;
        }
        if (!isValidPurchaseType(purchaseHistory.getPurchaseType())) {
            return false;
        }
        if (purchaseHistory.getItemId() <= 0) {
            System.out.println("Validation Error: Item ID must be positive.");
            return false;
        }
        if (purchaseHistory.getAmount() <= 0) {
            System.out.println("Validation Error: Amount must be greater than 0.");
            return false;
        }
        if (!isValidStatus(purchaseHistory.getStatus())) {
            return false;
        }

        return purchaseHistoryRepository.save(purchaseHistory);
    }

    @Override
    public boolean updateStatus(int id, String status) {
        if (id <= 0) {
            System.out.println("Validation Error: Purchase ID must be positive.");
            return false;
        }
        if (!isValidStatus(status)) {
            return false;
        }

        PurchaseHistory existing = purchaseHistoryRepository.findById(id);
        if (existing == null) {
            System.out.println("Error: Purchase record not found.");
            return false;
        }

        return purchaseHistoryRepository.updateStatus(id, status.trim().toUpperCase());
    }

    @Override
    public boolean deleteById(int id) {
        if (id <= 0) {
            System.out.println("Validation Error: Purchase ID must be positive.");
            return false;
        }
        return purchaseHistoryRepository.deleteById(id);
    }

    private boolean isValidPurchaseType(String purchaseType) {
        if (purchaseType == null || purchaseType.trim().isEmpty()) {
            System.out.println("Validation Error: Purchase type cannot be blank.");
            return false;
        }
        if (!VALID_TYPES.contains(purchaseType.trim().toUpperCase())) {
            System.out.println("Validation Error: Purchase type must be CLASS, PERSONAL_TRAINING, or MEMBERSHIP.");
            return false;
        }
        return true;
    }

    private boolean isValidStatus(String status) {
        if (status == null || status.trim().isEmpty()) {
            System.out.println("Validation Error: Status cannot be blank.");
            return false;
        }
        if (!VALID_STATUSES.contains(status.trim().toUpperCase())) {
            System.out.println("Validation Error: Status must be PENDING, COMPLETED, FAILED, CANCELLED, or REFUNDED.");
            return false;
        }
        return true;
    }
}
