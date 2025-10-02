package com.example.lab3.Adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.lab3.Model.ForecastItem;
import com.example.lab3.R;

import java.util.ArrayList;
import java.util.List;

public class PronosticoAdapter extends RecyclerView.Adapter<PronosticoAdapter.ViewHolder> {

    private final List<ForecastItem> data = new ArrayList<>();

    public void replaceAll(List<ForecastItem> newData) {
        data.clear();
        if (newData != null) data.addAll(newData);
        notifyDataSetChanged();
    }

    public int getDataCount() {
        return data.size();
    }

    public void removeLast(int n) {
        if (n <= 0 || data.isEmpty()) return;
        int size = data.size();
        int from = Math.max(0, size - n);
        int count = size - from;

        for (int i = 0; i < count; i++) {
            data.remove(data.size() - 1);
        }
        notifyItemRangeRemoved(from, count);
    }

    @NonNull
    @Override
    public PronosticoAdapter.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_forecast, parent, false);
        return new ViewHolder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull PronosticoAdapter.ViewHolder h, int position) {
        ForecastItem it = data.get(position);
        h.tvDate.setText(it.getDate());
        h.tvMaxMin.setText(String.format("Máx: %.1f°C  |  Mín: %.1f°C", it.getMaxTempC(), it.getMinTempC()));
        h.tvCondition.setText(it.getCondition());
        h.tvLocation.setText(it.getLocationName() + " · " + it.getRegion() + " · " + it.getCountry());
        h.tvIdLocation.setText("ID Location: " + it.getIdLocation());

        StringBuilder extras = new StringBuilder();
        if (it.getChanceOfRain() >= 0) extras.append("Lluvia: ").append(it.getChanceOfRain()).append("%   ");
        if (it.getMaxWindKph() > 0) extras.append("Viento máx: ").append(String.format("%.1f", it.getMaxWindKph())).append(" kph   ");
        if (it.getAvgHumidity() > 0) extras.append("Humedad: ").append(it.getAvgHumidity()).append("%   ");
        if (it.getSunrise() != null && !it.getSunrise().isEmpty()) extras.append("Amanecer: ").append(it.getSunrise()).append("   ");
        if (it.getSunset() != null && !it.getSunset().isEmpty()) extras.append("Atardecer: ").append(it.getSunset());
        h.tvExtras.setText(extras.toString().trim());
        h.tvExtras.setVisibility(extras.length() == 0 ? View.GONE : View.VISIBLE);
    }

    @Override
    public int getItemCount() { return data.size(); }

    static class ViewHolder extends RecyclerView.ViewHolder {
        final TextView tvDate, tvMaxMin, tvCondition, tvLocation, tvIdLocation, tvExtras;

        ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvDate = itemView.findViewById(R.id.tvDate);
            tvMaxMin = itemView.findViewById(R.id.tvMaxMin);
            tvCondition = itemView.findViewById(R.id.tvCondition);
            tvLocation = itemView.findViewById(R.id.tvLocation);
            tvIdLocation = itemView.findViewById(R.id.tvIdLocation);
            tvExtras = itemView.findViewById(R.id.tvExtras);
        }
    }
}
