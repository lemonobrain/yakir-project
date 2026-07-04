package com.loran.shiftcaremanager.model;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "patients")
public class Patient {

    @PrimaryKey(autoGenerate = true)
    private int id;

    private String fullName;
    private String roomNumber;
    private int age;
    private String riskLevel;
    private String notes;

    public Patient(String fullName, String roomNumber, int age, String riskLevel, String notes) {
        this.fullName = fullName;
        this.roomNumber = roomNumber;
        this.age = age;
        this.riskLevel = riskLevel;
        this.notes = notes;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }


    public String getFullName() {
        return fullName;
    }

    public String getRoomNumber() {
        return roomNumber;
    }

    public int getAge() {
        return age;
    }

    public String getRiskLevel() {
        return riskLevel;
    }

    public String getNotes() {
        return notes;
    }


    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    public void setRoomNumber(String roomNumber) {
        this.roomNumber = roomNumber;
    }

    public void setAge(int age) {
        this.age = age;
    }

    public void setRiskLevel(String riskLevel) {
        this.riskLevel = riskLevel;
    }

    public void setNotes(String notes) {
        this.notes = notes;
    }
}