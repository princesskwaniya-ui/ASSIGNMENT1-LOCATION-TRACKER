package com.example.locationreminderapp.ui;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.locationreminderapp.R;
import com.example.locationreminderapp.model.LocationEntity;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class LocationAdapter extends RecyclerView.Adapter<LocationAdapter.LocationViewHolder> {

    private List<LocationEntity> locations = new ArrayList<>();
    private final OnDeleteClickListener deleteClickListener;
    private final OnItemClickListener itemClickListener;

    public interface OnDeleteClickListener {
        void onDeleteClick(LocationEntity location);
    }

    public interface OnItemClickListener {
        void onItemClick(LocationEntity location);
    }

    public LocationAdapter(OnDeleteClickListener deleteClickListener, OnItemClickListener itemClickListener) {
        this.deleteClickListener = deleteClickListener;
        this.itemClickListener = itemClickListener;
    }

    public void setLocations(List<LocationEntity> locations) {
        this.locations = locations;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public LocationViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_location, parent, false);
        return new LocationViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull LocationViewHolder holder, int position) {
        LocationEntity location = locations.get(position);
        holder.nameTextView.setText(location.getName());
        holder.coordsTextView.setText(String.format(Locale.getDefault(), "Lat: %.4f, Lng: %.4f", location.getLatitude(), location.getLongitude()));
        
        holder.deleteButton.setOnClickListener(v -> deleteClickListener.onDeleteClick(location));
        holder.itemView.setOnClickListener(v -> itemClickListener.onItemClick(location));
    }

    @Override
    public int getItemCount() {
        return locations.size();
    }

    static class LocationViewHolder extends RecyclerView.ViewHolder {
        TextView nameTextView, coordsTextView;
        ImageButton deleteButton;

        public LocationViewHolder(@NonNull View itemView) {
            super(itemView);
            nameTextView = itemView.findViewById(R.id.text_view_name);
            coordsTextView = itemView.findViewById(R.id.text_view_coords);
            deleteButton = itemView.findViewById(R.id.button_delete);
        }
    }
}
