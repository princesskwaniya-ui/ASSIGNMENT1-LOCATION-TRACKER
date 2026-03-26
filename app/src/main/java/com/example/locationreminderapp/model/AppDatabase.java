package com.example.locationreminderapp.model;

import android.content.Context;

import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;

import com.example.locationreminderapp.data.LocationDao;

@Database(entities = {LocationEntity.class}, version = 2)
public abstract class AppDatabase extends RoomDatabase {
    public abstract LocationDao locationDao();

    private static AppDatabase instance;

    public static AppDatabase getInstance(Context context) {
        if (instance == null) {
            instance = Room.databaseBuilder(context.getApplicationContext(), AppDatabase.class, "location_db")
                    .fallbackToDestructiveMigration()
                    .build();
        }
        return instance;
    }
}
