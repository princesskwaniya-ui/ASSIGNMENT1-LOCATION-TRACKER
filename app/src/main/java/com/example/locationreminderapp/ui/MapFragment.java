package com.example.locationreminderapp.ui;

import android.Manifest;
import android.content.pm.PackageManager;
import android.os.Bundle;
import android.os.Looper;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.FrameLayout;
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
import com.google.android.gms.location.LocationCallback;
import com.google.android.gms.location.LocationRequest;
import com.google.android.gms.location.LocationResult;
import com.google.android.gms.location.LocationServices;
import com.google.android.gms.location.Priority;
import com.google.android.gms.maps.CameraUpdateFactory;
import com.google.android.gms.maps.GoogleMap;
import com.google.android.gms.maps.SupportMapFragment;
import com.google.android.gms.maps.UiSettings;
import com.google.android.gms.maps.model.LatLng;
import com.google.android.gms.maps.model.MapStyleOptions;
import com.google.android.gms.maps.model.MarkerOptions;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

public class MapFragment extends Fragment {

    private FusedLocationProviderClient fusedClient;
    private GoogleMap googleMap;
    private LocationViewModel viewModel;
    private GeofenceHelper geofenceHelper;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_map, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        
        viewModel = new ViewModelProvider(this).get(LocationViewModel.class);
        fusedClient = LocationServices.getFusedLocationProviderClient(requireActivity());
        geofenceHelper = new GeofenceHelper(requireContext());
        
        SupportMapFragment mapFragment = (SupportMapFragment) getChildFragmentManager().findFragmentById(R.id.map);
        if (mapFragment != null) {
            mapFragment.getMapAsync(map -> {
                this.googleMap = map;
                // Apply a dark style to the map if possible
                try {
                    boolean success = googleMap.setMapStyle(
                            MapStyleOptions.loadRawResourceStyle(requireContext(), R.raw.map_style_dark));
                } catch (Exception e) {
                    // Resource might not exist, skip
                }
                
                googleMap.moveCamera(CameraUpdateFactory.newLatLngZoom(new LatLng(0, 0), 1f));
                setupMap();
                startLocationUpdates();
                displaySavedLocations();
            });
        }
    }

    private void setupMap() {
        if (googleMap == null) return;
        
        UiSettings uiSettings = googleMap.getUiSettings();
        uiSettings.setZoomControlsEnabled(false); // Clean UI
        
        if (ActivityCompat.checkSelfPermission(requireContext(), Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED) {
            googleMap.setMyLocationEnabled(true);
            uiSettings.setMyLocationButtonEnabled(true);

            googleMap.setOnMyLocationButtonClickListener(() -> {
                zoomToCurrentLocation();
                return false;
            });
        }

        googleMap.setOnMapLongClickListener(this::showSaveLocationDialog);
    }

    private void showSaveLocationDialog(LatLng latLng) {
        TextInputLayout textInputLayout = new TextInputLayout(requireContext(), null, com.google.android.material.R.style.Widget_Material3_TextInputLayout_OutlinedBox);
        textInputLayout.setHint("Intercept Codename");
        textInputLayout.setBoxCornerRadiusRadiusBottomEnd(16);
        textInputLayout.setBoxCornerRadiusRadiusBottomStart(16);
        textInputLayout.setBoxCornerRadiusRadiusTopEnd(16);
        textInputLayout.setBoxCornerRadiusRadiusTopStart(16);
        
        TextInputEditText input = new TextInputEditText(textInputLayout.getContext());
        textInputLayout.addView(input);

        FrameLayout container = new FrameLayout(requireContext());
        FrameLayout.LayoutParams params = new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        params.leftMargin = 48;
        params.rightMargin = 48;
        params.topMargin = 24;
        container.addView(textInputLayout, params);

        new MaterialAlertDialogBuilder(requireContext())
                .setTitle("Establish New Perimeter")
                .setMessage("Define the coordinates for this sentinel zone.")
                .setView(container)
                .setPositiveButton("Activate", (dialog, which) -> {
                    String name = input.getText().toString();
                    if (!name.isEmpty()) {
                        saveLocation(name, latLng);
                    } else {
                        Toast.makeText(getContext(), "Codename required", Toast.LENGTH_SHORT).show();
                    }
                })
                .setNegativeButton("Abort", (dialog, which) -> dialog.cancel())
                .show();
    }

    private void saveLocation(String name, LatLng latLng) {
        LocationEntity location = new LocationEntity(name, latLng.latitude, latLng.longitude);
        viewModel.insert(location, savedLocation -> {
            geofenceHelper.addGeofence(savedLocation);
            Toast.makeText(getContext(), "Sentinel Active: " + savedLocation.getName(), Toast.LENGTH_SHORT).show();
        });
    }

    private void zoomToCurrentLocation() {
        if (ActivityCompat.checkSelfPermission(requireContext(), Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            return;
        }
        fusedClient.getLastLocation().addOnSuccessListener(location -> {
            if (location != null) {
                LatLng current = new LatLng(location.getLatitude(), location.getLongitude());
                googleMap.animateCamera(CameraUpdateFactory.newLatLngZoom(current, 15f));
            }
        });
    }

    private void displaySavedLocations() {
        viewModel.getAllLocations().observe(getViewLifecycleOwner(), locations -> {
            if (googleMap != null) {
                googleMap.clear();
                for (LocationEntity loc : locations) {
                    googleMap.addMarker(new MarkerOptions()
                        .position(new LatLng(loc.getLatitude(), loc.getLongitude()))
                        .title(loc.getName()));
                }
            }
        });
    }

    private void startLocationUpdates() {
        if (ActivityCompat.checkSelfPermission(requireContext(), Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            return;
        }

        LocationRequest locationRequest = new LocationRequest.Builder(Priority.PRIORITY_HIGH_ACCURACY, 5000)
                .build();

        fusedClient.requestLocationUpdates(locationRequest, new LocationCallback() {
            @Override
            public void onLocationResult(@NonNull LocationResult result) {
            }
        }, Looper.getMainLooper());
    }
}
