package com.loran.shiftcaremanager.database;

import android.content.Context;

import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;
import androidx.room.migration.Migration;
import androidx.sqlite.db.SupportSQLiteDatabase;

import com.loran.shiftcaremanager.dao.PatientDao;
import com.loran.shiftcaremanager.dao.ShiftLogDao;
import com.loran.shiftcaremanager.dao.ShiftTaskDao;
import com.loran.shiftcaremanager.model.Patient;
import com.loran.shiftcaremanager.model.ShiftLog;
import com.loran.shiftcaremanager.model.ShiftTask;

@Database(entities = {Patient.class, ShiftTask.class, ShiftLog.class}, version = 3, exportSchema = false)
public abstract class AppDatabase extends RoomDatabase {

    private static AppDatabase instance;

    public abstract PatientDao patientDao();

    public abstract ShiftTaskDao shiftTaskDao();

    public abstract ShiftLogDao shiftLogDao();

    static final Migration MIGRATION_2_3 = new Migration(2, 3) {
        @Override
        public void migrate(SupportSQLiteDatabase database) {
            database.execSQL(
                    "CREATE TABLE IF NOT EXISTS shift_logs (" +
                            "id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, " +
                            "staffUid TEXT, " +
                            "staffEmail TEXT, " +
                            "shiftDate TEXT, " +
                            "startTime TEXT, " +
                            "endTime TEXT, " +
                            "notes TEXT)"
            );
        }
    };

    public static synchronized AppDatabase getInstance(Context context) {
        if (instance == null) {
            instance = Room.databaseBuilder(
                            context.getApplicationContext(),
                            AppDatabase.class,
                            "shiftcare_database"
                    )
                    .addMigrations(MIGRATION_2_3)
                    .fallbackToDestructiveMigration()
                    .build();
        }

        return instance;
    }
}