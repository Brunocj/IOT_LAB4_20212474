package com.example.lab3.Adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.lab3.Model.LocationItem;
import com.example.lab3.R;

import java.util.ArrayList;
import java.util.List;

public class LocationAdapter extends RecyclerView.Adapter<LocationAdapter.ViewHolder> {

    public interface OnItemClickListener {
        void onItemClick(LocationItem item);
    }

    private final List<LocationItem> data = new ArrayList<>();
    private OnItemClickListener listener;

    public void setOnItemClickListener(OnItemClickListener l) { this.listener = l; }

    public void replaceAll(List<LocationItem> newData) {
        data.clear();
        if (newData != null) data.addAll(newData);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public LocationAdapter.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_location, parent, false);
        return new ViewHolder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull LocationAdapter.ViewHolder h, int position) {
        LocationItem it = data.get(position);
        h.bind(it, listener);
    }

    @Override
    public int getItemCount() { return data.size(); }

    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvTitle;
        TextView tvRegionCountry;
        TextView tvId;
        TextView tvLatLon;

        ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvTitle = itemView.findViewById(R.id.tvTitle);
            tvRegionCountry = itemView.findViewById(R.id.tvRegionCountry);
            tvId = itemView.findViewById(R.id.tvId);
            tvLatLon = itemView.findViewById(R.id.tvLatLon);
        }

        void bind(LocationItem it, OnItemClickListener listener) {
            // Línea 1: Nombre (grande) + País
            tvTitle.setText(it.getName() + " · " + it.getCountry());

            // Línea 2: Región/Departamento
            String region = (it.getRegion() == null || it.getRegion().trim().isEmpty())
                    ? "-" : it.getRegion();
            tvRegionCountry.setText("Región: " + region);

            // Línea 3: idLocation (obligatorio)
            tvId.setText("idLocation: " + it.getId());

            // Línea 4: Lat/Lon
            tvLatLon.setText(String.format("Lat: %.4f  |  Lon: %.4f", it.getLat(), it.getLon()));

            itemView.setOnClickListener(v -> {
                if (listener != null) listener.onItemClick(it);
            });
        }
    }
}
