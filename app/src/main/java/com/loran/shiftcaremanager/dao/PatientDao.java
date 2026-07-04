package com.loran.shiftcaremanager.dao;

import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;

import com.loran.shiftcaremanager.model.Patient;

import java.util.List;

@Dao
public interface PatientDao {

    @Query("SELECT * FROM patients WHERE id = :patientId LIMIT 1")
    Patient getPatientById(int patientId);

    @Query("SELECT COUNT(*) FROM patients")
    int countPatients();

    @Insert
    void insertPatient(Patient patient);

    @Update
    void updatePatient(Patient patient);

    @Delete
    void deletePatient(Patient patient);

    @Query("SELECT * FROM patients ORDER BY fullName ASC")
    List<Patient> getAllPatients();

    @Query("SELECT * FROM patients WHERE fullName LIKE '%' || :searchText || '%' ORDER BY fullName ASC")
    List<Patient> searchPatients(String searchText);

    @Query("DELETE FROM patients WHERE id = :patientId")
    void deletePatientById(int patientId);
}