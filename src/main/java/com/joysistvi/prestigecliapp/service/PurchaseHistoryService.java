package com.joysistvi.prestigecliapp.service;

import com.joysistvi.prestigecliapp.model.PurchaseHistory;

import java.util.List;

public interface PurchaseHistoryService {

    List<PurchaseHistory> findAll();
    PurchaseHistory findById(int id);
    List<PurchaseHistory> findByMembershipCardId(int membershipCardId);
    PurchaseHistory findByPurchaseReference(String purchaseReference);
    List<PurchaseHistory> findByPurchaseType(String purchaseType);
    List<PurchaseHistory> search(String keyword);
    boolean save(PurchaseHistory purchaseHistory);
    boolean updateStatus(int id, String status);
    boolean deleteById(int id);

}
