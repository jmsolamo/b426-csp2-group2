package com.joysistvi.prestigefitnesscliapp.model;

import java.math.BigDecimal;
import java.sql.Timestamp;

public class MembershipPlan {

    private int id;
    private String planName;
    private String description;
    private int duration;
    private BigDecimal price;
    private boolean archived;
    private Timestamp createdAt;

    public MembershipPlan() {}

    public MembershipPlan(String planName, String description, int duration, BigDecimal price) {
        this.planName = planName;
        this.description = description;
        this.duration = duration;
        this.price = price;
    }

    public MembershipPlan(int id, String planName, String description, int duration,
                          BigDecimal price, boolean archived, Timestamp createdAt) {
        this.id = id;
        this.planName = planName;
        this.description = description;
        this.duration = duration;
        this.price = price;
        this.archived = archived;
        this.createdAt = createdAt;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getPlanName() { return planName; }
    public void setPlanName(String planName) { this.planName = planName; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public int getDuration() { return duration; }
    public void setDuration(int duration) { this.duration = duration; }

    public BigDecimal getPrice() { return price; }
    public void setPrice(BigDecimal price) { this.price = price; }

    public boolean isArchived() { return archived; }
    public void setArchived(boolean archived) { this.archived = archived; }

    public Timestamp getCreatedAt() { return createdAt; }
    public void setCreatedAt(Timestamp createdAt) { this.createdAt = createdAt; }
}
