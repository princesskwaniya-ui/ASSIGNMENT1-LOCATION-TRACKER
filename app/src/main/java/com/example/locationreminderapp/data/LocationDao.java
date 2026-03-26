package com.example.locationreminderapp.data;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;

import com.example.locationreminderapp.model.LocationEntity;

import java.util.List;

@Dao
public interface LocationDao {

    @Insert
    long insert(LocationEntity location);

    @Delete
    void delete(LocationEntity location);

    @Query("SELECT * FROM saved_locations ORDER BY name ASC")
    LiveData<List<LocationEntity>> getAllLocations();

    @Query("SELECT * FROM saved_locations")
    List<LocationEntity> getAllLocationsSync();

    @Query("DELETE FROM saved_locations")
    void deleteAll();
}
