package com.loran.shiftcaremanager.dao;

import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;

import com.loran.shiftcaremanager.model.ShiftTask;

import java.util.List;

@Dao
public interface ShiftTaskDao {

    @Insert
    void insertTask(ShiftTask task);

    @Update
    void updateTask(ShiftTask task);

    @Delete
    void deleteTask(ShiftTask task);

    @Query("SELECT * FROM shift_tasks ORDER BY id DESC")
    List<ShiftTask> getAllTasks();

    @Query("SELECT * FROM shift_tasks WHERE shiftType = :shiftType ORDER BY id DESC")
    List<ShiftTask> getTasksByShift(String shiftType);

    @Query("SELECT * FROM shift_tasks WHERE completed = 0 ORDER BY id DESC")
    List<ShiftTask> getOpenTasks();

    @Query("SELECT * FROM shift_tasks WHERE completed = 1 ORDER BY id DESC")
    List<ShiftTask> getCompletedTasks();

    @Query("SELECT COUNT(*) FROM shift_tasks WHERE completed = 0")
    int countOpenTasks();

    @Query("SELECT COUNT(*) FROM shift_tasks WHERE completed = 1")
    int countCompletedTasks();

    @Query("DELETE FROM shift_tasks WHERE id = :taskId")
    void deleteTaskById(int taskId);

    @Query("SELECT * FROM shift_tasks WHERE patientId = :patientId ORDER BY id DESC")
    List<ShiftTask> getTasksByPatientId(int patientId);
}