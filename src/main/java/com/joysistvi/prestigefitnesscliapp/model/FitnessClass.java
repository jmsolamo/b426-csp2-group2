package com.joysistvi.prestigefitnesscliapp.model;

import java.math.BigDecimal;
import java.sql.Date;
import java.sql.Time;
import java.sql.Timestamp;

public class FitnessClass {

    private int id;
    private int instructorId;
    private String className;
    private String category;
    private String description;
    private int durationMinutes;
    private BigDecimal classFee;
    private int capacity;
    private Date scheduleDate;
    private Time startTime;
    private Time endTime;
    private String status;
    private boolean archived;
    private Timestamp createdAt;

    private String instructorName;

    public FitnessClass() {
    }

    public FitnessClass(int instructorId, String className, String category, String description,
            int durationMinutes, BigDecimal classFee, int capacity,
            Date scheduleDate, Time startTime, Time endTime, String status) {
        this.instructorId = instructorId;
        this.className = className;
        this.category = category;
        this.description = description;
        this.durationMinutes = durationMinutes;
        this.classFee = classFee;
        this.capacity = capacity;
        this.scheduleDate = scheduleDate;
        this.startTime = startTime;
        this.endTime = endTime;
        this.status = status;
    }

    public FitnessClass(int id, int instructorId, String className, String category, String description,
            int durationMinutes, BigDecimal classFee, int capacity,
            Date scheduleDate, Time startTime, Time endTime, String status,
            boolean archived, Timestamp createdAt) {
        this.id = id;
        this.instructorId = instructorId;
        this.className = className;
        this.category = category;
        this.description = description;
        this.durationMinutes = durationMinutes;
        this.classFee = classFee;
        this.capacity = capacity;
        this.scheduleDate = scheduleDate;
        this.startTime = startTime;
        this.endTime = endTime;
        this.status = status;
        this.archived = archived;
        this.createdAt = createdAt;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getInstructorId() {
        return instructorId;
    }

    public void setInstructorId(int instructorId) {
        this.instructorId = instructorId;
    }

    public String getClassName() {
        return className;
    }

    public void setClassName(String className) {
        this.className = className;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public int getDurationMinutes() {
        return durationMinutes;
    }

    public void setDurationMinutes(int durationMinutes) {
        this.durationMinutes = durationMinutes;
    }

    public BigDecimal getClassFee() {
        return classFee;
    }

    public void setClassFee(BigDecimal classFee) {
        this.classFee = classFee;
    }

    public int getCapacity() {
        return capacity;
    }

    public void setCapacity(int capacity) {
        this.capacity = capacity;
    }

    public Date getScheduleDate() {
        return scheduleDate;
    }

    public void setScheduleDate(Date scheduleDate) {
        this.scheduleDate = scheduleDate;
    }

    public Time getStartTime() {
        return startTime;
    }

    public void setStartTime(Time startTime) {
        this.startTime = startTime;
    }

    public Time getEndTime() {
        return endTime;
    }

    public void setEndTime(Time endTime) {
        this.endTime = endTime;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public boolean isArchived() {
        return archived;
    }

    public void setArchived(boolean archived) {
        this.archived = archived;
    }

    public Timestamp getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Timestamp createdAt) {
        this.createdAt = createdAt;
    }

    public String getInstructorName() {
        return instructorName;
    }

    public void setInstructorName(String instructorName) {
        this.instructorName = instructorName;
    }
}
