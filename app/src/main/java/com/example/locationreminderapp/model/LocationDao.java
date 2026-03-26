package com.example.locationreminderapp.model;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;

import java.util.List;

@Dao
public interface LocationDao {
    @Insert
    long insert(LocationEntity location);

    @Query("SELECT * FROM saved_locations")
    List<LocationEntity> getAll();

    @Query("DELETE FROM saved_locations WHERE id = :id")
    void deleteById(int id);
}
