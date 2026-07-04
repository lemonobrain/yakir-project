package com.loran.shiftcaremanager.model;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "shift_logs")
public class ShiftLog {

    @PrimaryKey(autoGenerate = true)
    private int id;

    private String staffUid;
    private String staffEmail;
    private String shiftDate;
    private String startTime;
    private String endTime;
    private String notes;

    public ShiftLog(String staffUid, String staffEmail, String shiftDate, String startTime, String endTime, String notes) {
        this.staffUid = staffUid;
        this.staffEmail = staffEmail;
        this.shiftDate = shiftDate;
        this.startTime = startTime;
        this.endTime = endTime;
        this.notes = notes;
    }

    public int getId() {
        return id;
    }

    public String getStaffUid() {
        return staffUid;
    }

    public String getStaffEmail() {
        return staffEmail;
    }

    public String getShiftDate() {
        return shiftDate;
    }

    public String getStartTime() {
        return startTime;
    }

    public String getEndTime() {
        return endTime;
    }

    public String getNotes() {
        return notes;
    }

    public void setId(int id) {
        this.id = id;
    }

    public void setStaffUid(String staffUid) {
        this.staffUid = staffUid;
    }

    public void setStaffEmail(String staffEmail) {
        this.staffEmail = staffEmail;
    }

    public void setShiftDate(String shiftDate) {
        this.shiftDate = shiftDate;
    }

    public void setStartTime(String startTime) {
        this.startTime = startTime;
    }

    public void setEndTime(String endTime) {
        this.endTime = endTime;
    }

    public void setNotes(String notes) {
        this.notes = notes;
    }
}