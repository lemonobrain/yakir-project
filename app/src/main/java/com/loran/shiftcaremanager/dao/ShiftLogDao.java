package com.loran.shiftcaremanager.dao;

import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;

import com.loran.shiftcaremanager.model.ShiftLog;

import java.util.List;

@Dao
public interface ShiftLogDao {

    @Insert
    void insertShiftLog(ShiftLog shiftLog);

    @Update
    void updateShiftLog(ShiftLog shiftLog);

    @Delete
    void deleteShiftLog(ShiftLog shiftLog);

    @Query("SELECT * FROM shift_logs ORDER BY id DESC")
    List<ShiftLog> getAllShiftLogs();

    @Query("SELECT COUNT(*) FROM shift_logs")
    int countShiftLogs();
}