package com.example.locationreminderapp.data;

import android.app.Application;
import android.os.AsyncTask;
import androidx.lifecycle.LiveData;
import com.example.locationreminderapp.model.LocationEntity;
import java.util.List;

public class LocationRepository {

    private LocationDao locationDao;
    private LiveData<List<LocationEntity>> allLocations;

    public interface InsertCallback {
        void onInsertFinished(LocationEntity location);
    }

    public LocationRepository(Application application) {
        LocationDatabase database = LocationDatabase.getInstance(application);
        locationDao = database.locationDao();
        allLocations = locationDao.getAllLocations();
    }

    public void insert(LocationEntity location, InsertCallback callback) {
        new InsertAsyncTask(locationDao, callback).execute(location);
    }

    public void delete(LocationEntity location) {
        new DeleteAsyncTask(locationDao).execute(location);
    }

    public LiveData<List<LocationEntity>> getAllLocations() {
        return allLocations;
    }

    private static class InsertAsyncTask extends AsyncTask<LocationEntity, Void, LocationEntity> {
        private LocationDao dao;
        private InsertCallback callback;

        InsertAsyncTask(LocationDao dao, InsertCallback callback) {
            this.dao = dao;
            this.callback = callback;
        }

        @Override
        protected LocationEntity doInBackground(LocationEntity... locations) {
            LocationEntity loc = locations[0];
            // Get the ID returned by the database and set it to the object
            long id = dao.insert(loc);
            loc.setId((int) id);
            return loc;
        }

        @Override
        protected void onPostExecute(LocationEntity location) {
            if (callback != null) {
                callback.onInsertFinished(location);
            }
        }
    }

    private static class DeleteAsyncTask extends AsyncTask<LocationEntity, Void, Void> {
        private LocationDao dao;
        DeleteAsyncTask(LocationDao dao) { this.dao = dao; }
        @Override
        protected Void doInBackground(LocationEntity... locations) {
            dao.delete(locations[0]);
            return null;
        }
    }
}
