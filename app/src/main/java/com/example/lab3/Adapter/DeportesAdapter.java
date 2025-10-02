package com.example.lab3.Adapter;

import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.lab3.Model.FulvoItem;
import com.example.lab3.R;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class DeportesAdapter extends RecyclerView.Adapter<DeportesAdapter.ViewHolder> {

    private final List<FulvoItem> data = new ArrayList<>();

    public void replaceAll(List<FulvoItem> newData) {
        data.clear();
        if (newData != null) data.addAll(newData);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_football, parent, false);
        return new ViewHolder(v);
    }

    @Override public void onBindViewHolder(@NonNull ViewHolder h, int position) {
        FulvoItem it = data.get(position);
        h.tvMatch.setText(it.getMatch());
        h.tvTournament.setText(it.getTournament());
        h.tvStadium.setText(it.getStadium());

        String place = it.getCountry();
        if (!TextUtils.isEmpty(it.getRegion())) place = place + " · " + it.getRegion();
        h.tvPlace.setText(place);

        h.tvStart.setText(it.getStart());

        StringBuilder sb = new StringBuilder();
        for (Map.Entry<String,String> e : it.getExtras().entrySet()) {
            sb.append(e.getKey()).append(": ").append(e.getValue()).append("   ");
        }
        h.tvExtras.setText(sb.toString().trim());
        h.tvExtras.setVisibility(sb.length() == 0 ? View.GONE : View.VISIBLE);
    }

    @Override public int getItemCount() { return data.size(); }

    static class ViewHolder extends RecyclerView.ViewHolder {
        final TextView tvMatch, tvTournament, tvStadium, tvPlace, tvStart, tvExtras;
        ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvMatch = itemView.findViewById(R.id.tvMatch);
            tvTournament = itemView.findViewById(R.id.tvTournament);
            tvStadium = itemView.findViewById(R.id.tvStadium);
            tvPlace = itemView.findViewById(R.id.tvPlace);
            tvStart = itemView.findViewById(R.id.tvStart);
            tvExtras = itemView.findViewById(R.id.tvExtras);
        }
    }
}
