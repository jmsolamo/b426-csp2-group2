package com.joysistvi.prestigefitnesscliapp.model;

import java.sql.Timestamp;

public class PurchaseHistory {
    private int id;
    private int membershipCardId;
    private String purchaseReference;
    private String category;
    private int categoryId;
    private double amount;
    private String status;
    private Timestamp purchaseDate;

    private String cardNo;
    private String memberName;


    public PurchaseHistory(int membershipCardId, String purchaseReference, String category, int categoryId, double amount,
                           Timestamp purchaseDate) {
        this(membershipCardId, purchaseReference, category, categoryId, amount, "Success", purchaseDate);
    }

    public PurchaseHistory(int membershipCardId, String purchaseReference, String category, int categoryId, double amount,
                           String status, Timestamp purchaseDate) {
        this.membershipCardId = membershipCardId;
        this.purchaseReference = purchaseReference;
        this.category = category;
        this.categoryId = categoryId;
        this.amount = amount;
        this.status = status;
        this.purchaseDate = purchaseDate;
    }

    public PurchaseHistory(int id, int membershipCardId, String purchaseReference, String category, int categoryId, double amount,
                           Timestamp purchaseDate) {
        this(id, membershipCardId, purchaseReference, category, categoryId, amount, "Success", purchaseDate);
    }

    public PurchaseHistory(int id, int membershipCardId, String purchaseReference, String category, int categoryId, double amount,
                           String status, Timestamp purchaseDate) {
        this.id = id;
        this.membershipCardId = membershipCardId;
        this.purchaseReference = purchaseReference;
        this.category = category;
        this.categoryId = categoryId;
        this.amount = amount;
        this.status = status;
        this.purchaseDate = purchaseDate;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getMembershipCardId() {
        return membershipCardId;
    }

    public void setMembershipCardId(int membershipCardId) {
        this.membershipCardId = membershipCardId;
    }

    public String getPurchaseReference() {
        return purchaseReference;
    }

    public void setPurchaseReference(String purchaseReference) {
        this.purchaseReference = purchaseReference;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public int getCategoryId() {
        return categoryId;
    }

    public void setCategoryId(int categoryId) {
        this.categoryId = categoryId;
    }

    public double getAmount() {
        return amount;
    }

    public void setAmount(double amount) {
        this.amount = amount;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public Timestamp getPurchaseDate() {
        return purchaseDate;
    }

    public void setPurchaseDate(Timestamp purchaseDate) {
        this.purchaseDate = purchaseDate;
    }

    public String getCardNo() {
        return cardNo;
    }

    public void setCardNo(String cardNo) {
        this.cardNo = cardNo;
    }

    public String getMemberName() {
        return memberName;
    }

    public void setMemberName(String memberName) {
        this.memberName = memberName;
    }
}
