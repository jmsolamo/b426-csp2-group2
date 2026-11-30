package com.joysistvi.prestigefitnesscliapp.model;

import java.sql.Timestamp;

public class PaymentMethod {
    private int id;
    private String methodName;
    private String methodType;
    private String accountNumber;
    private String accountName;
    private boolean isArchived;
    private Timestamp createdAt;

    public PaymentMethod() {
    }

    public PaymentMethod(String methodName, String methodType, String accountNumber, String accountName) {
        this.methodName = methodName;
        this.methodType = methodType;
        this.accountNumber = accountNumber;
        this.accountName = accountName;
        this.isArchived = false;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getMethodName() { return methodName; }
    public void setMethodName(String methodName) { this.methodName = methodName; }

    public String getMethodType() { return methodType; }
    public void setMethodType(String methodType) { this.methodType = methodType; }

    public String getAccountNumber() { return accountNumber; }
    public void setAccountNumber(String accountNumber) { this.accountNumber = accountNumber; }

    public String getAccountName() { return accountName; }
    public void setAccountName(String accountName) { this.accountName = accountName; }

    public boolean isArchived() { return isArchived; }
    public void setArchived(boolean archived) { isArchived = archived; }

    public Timestamp getCreatedAt() { return createdAt; }
    public void setCreatedAt(Timestamp createdAt) { this.createdAt = createdAt; }
}
