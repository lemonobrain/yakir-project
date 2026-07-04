package com.loran.shiftcaremanager.model;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "shift_tasks")
public class ShiftTask {

    @PrimaryKey(autoGenerate = true)
    private int id;

    private int patientId;
    private String shiftType;
    private String title;
    private String description;
    private String priority;
    private boolean completed;

    public ShiftTask(int patientId, String shiftType, String title, String description, String priority, boolean completed) {
        this.patientId = patientId;
        this.shiftType = shiftType;
        this.title = title;
        this.description = description;
        this.priority = priority;
        this.completed = completed;
    }

    public int getId() {
        return id;
    }

    public int getPatientId() {
        return patientId;
    }

    public String getShiftType() {
        return shiftType;
    }

    public String getTitle() {
        return title;
    }

    public String getDescription() {
        return description;
    }

    public String getPriority() {
        return priority;
    }

    public boolean isCompleted() {
        return completed;
    }

    public void setId(int id) {
        this.id = id;
    }

    public void setPatientId(int patientId) {
        this.patientId = patientId;
    }

    public void setShiftType(String shiftType) {
        this.shiftType = shiftType;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public void setPriority(String priority) {
        this.priority = priority;
    }

    public void setCompleted(boolean completed) {
        this.completed = completed;
    }
}