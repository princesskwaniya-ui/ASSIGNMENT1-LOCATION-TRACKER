package com.example.locationreminderapp.ui;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.locationreminderapp.R;
import com.example.locationreminderapp.viewmodel.LocationViewModel;
import com.google.android.material.floatingactionbutton.ExtendedFloatingActionButton;

public class SavedLocationsFragment extends Fragment {

    private LocationAdapter adapter;
    private LocationViewModel viewModel;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_saved_locations, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        viewModel = new ViewModelProvider(this).get(LocationViewModel.class);

        RecyclerView recyclerView = view.findViewById(R.id.recycler_view_locations);
        recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
        
        adapter = new LocationAdapter(
            location -> {
                // Delete using ViewModel
                viewModel.delete(location);
            },
            location -> {
                // Open Navigation
                String uri = "google.navigation:q=" + location.getLatitude() + "," + location.getLongitude() + "&mode=d";
                Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(uri));
                intent.setPackage("com.google.android.apps.maps");
                startActivity(intent);
            }
        );
        recyclerView.setAdapter(adapter);

        // Observe list – auto updates when you add/delete
        viewModel.getAllLocations().observe(getViewLifecycleOwner(), locations -> {
            adapter.setLocations(locations);
        });

        ExtendedFloatingActionButton fab = view.findViewById(R.id.fab_add_fast);
        fab.setOnClickListener(v -> {
            getParentFragmentManager().beginTransaction()
                    .replace(R.id.fragment_container, new AddLocationFragment())
                    .addToBackStack(null)
                    .commit();
        });
    }
}
