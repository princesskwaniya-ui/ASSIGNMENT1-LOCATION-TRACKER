package com.example.locationreminderapp.viewmodel;

import android.app.Application;
import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import com.example.locationreminderapp.data.LocationRepository;
import com.example.locationreminderapp.model.LocationEntity;
import java.util.List;

public class LocationViewModel extends AndroidViewModel {

    private LocationRepository repository;
    private LiveData<List<LocationEntity>> allLocations;

    public LocationViewModel(@NonNull Application application) {
        super(application);
        repository = new LocationRepository(application);
        allLocations = repository.getAllLocations();
    }

    public void insert(LocationEntity location, LocationRepository.InsertCallback callback) {
        repository.insert(location, callback);
    }

    public void delete(LocationEntity location) { repository.delete(location); }
    public LiveData<List<LocationEntity>> getAllLocations() { return allLocations; }
}
