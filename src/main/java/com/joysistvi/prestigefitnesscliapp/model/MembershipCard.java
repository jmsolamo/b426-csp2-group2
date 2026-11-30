package com.joysistvi.prestigefitnesscliapp.model;

import java.math.BigDecimal;
import java.sql.Timestamp;

public class MembershipCard {

    private int id;
    private int userId;
    private String cardNo;
    private BigDecimal balance;
    private String status;
    private boolean archived;
    private Timestamp createdAt;

    private String ownerName;

    public MembershipCard() {}

    public MembershipCard(int userId, String cardNo, BigDecimal balance, String status) {
        this.userId = userId;
        this.cardNo = cardNo;
        this.balance = balance;
        this.status = status;
    }

    public MembershipCard(int id, int userId, String cardNo, BigDecimal balance,
                          String status, boolean archived, Timestamp createdAt) {
        this.id = id;
        this.userId = userId;
        this.cardNo = cardNo;
        this.balance = balance;
        this.status = status;
        this.archived = archived;
        this.createdAt = createdAt;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getUserId() { return userId; }
    public void setUserId(int userId) { this.userId = userId; }

    public String getCardNo() { return cardNo; }
    public void setCardNo(String cardNo) { this.cardNo = cardNo; }

    public BigDecimal getBalance() { return balance; }
    public void setBalance(BigDecimal balance) { this.balance = balance; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public boolean isArchived() { return archived; }
    public void setArchived(boolean archived) { this.archived = archived; }

    public Timestamp getCreatedAt() { return createdAt; }
    public void setCreatedAt(Timestamp createdAt) { this.createdAt = createdAt; }

    public String getOwnerName() { return ownerName; }
    public void setOwnerName(String ownerName) { this.ownerName = ownerName; }
}
