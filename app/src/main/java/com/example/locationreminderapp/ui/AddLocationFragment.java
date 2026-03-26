package com.example.locationreminderapp.ui;

import android.Manifest;
import android.content.pm.PackageManager;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.app.ActivityCompat;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;

import com.example.locationreminderapp.GeofenceHelper;
import com.example.locationreminderapp.R;
import com.example.locationreminderapp.model.LocationEntity;
import com.example.locationreminderapp.viewmodel.LocationViewModel;
import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationServices;
import com.google.android.material.textfield.TextInputEditText;

public class AddLocationFragment extends Fragment {

    private TextInputEditText nameEditText, latEditText, lngEditText;
    private Button saveButton, currentLocButton;
    private LocationViewModel viewModel;
    private FusedLocationProviderClient fusedClient;
    private GeofenceHelper geofenceHelper;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_add_location, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        
        viewModel = new ViewModelProvider(this).get(LocationViewModel.class);
        fusedClient = LocationServices.getFusedLocationProviderClient(requireActivity());
        geofenceHelper = new GeofenceHelper(requireContext());

        nameEditText = view.findViewById(R.id.edit_text_name);
        latEditText = view.findViewById(R.id.edit_text_latitude);
        lngEditText = view.findViewById(R.id.edit_text_longitude);
        saveButton = view.findViewById(R.id.button_save);
        currentLocButton = view.findViewById(R.id.button_current_location);

        saveButton.setOnClickListener(v -> saveLocation());
        currentLocButton.setOnClickListener(v -> getCurrentLocation());
    }

    private void getCurrentLocation() {
        if (ActivityCompat.checkSelfPermission(requireContext(), Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            Toast.makeText(getContext(), "Permission denied", Toast.LENGTH_SHORT).show();
            return;
        }

        fusedClient.getLastLocation().addOnSuccessListener(location -> {
            if (location != null) {
                latEditText.setText(String.valueOf(location.getLatitude()));
                lngEditText.setText(String.valueOf(location.getLongitude()));
            } else {
                Toast.makeText(getContext(), "Could not get current location", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void saveLocation() {
        String name = nameEditText.getText().toString();
        String latStr = latEditText.getText().toString();
        String lngStr = lngEditText.getText().toString();

        if (name.isEmpty() || latStr.isEmpty() || lngStr.isEmpty()) {
            Toast.makeText(getContext(), "Please fill all fields", Toast.LENGTH_SHORT).show();
            return;
        }

        try {
            double latitude = Double.parseDouble(latStr);
            double longitude = Double.parseDouble(lngStr);

            LocationEntity location = new LocationEntity(name, latitude, longitude);

            // Use the updated insert with callback to ensure the ID is ready before geofencing
            viewModel.insert(location, savedLocation -> {
                geofenceHelper.addGeofence(savedLocation);
                Toast.makeText(getContext(), "Location Saved & Geofence Added", Toast.LENGTH_SHORT).show();
                clearFields();
            });

        } catch (NumberFormatException e) {
            Toast.makeText(getContext(), "Invalid coordinates", Toast.LENGTH_SHORT).show();
        }
    }

    private void clearFields() {
        nameEditText.setText("");
        latEditText.setText("");
        lngEditText.setText("");
    }
}
