package com.example.lab3.Fragments;

import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.lab3.Adapter.DeportesAdapter;
import com.example.lab3.Model.FulvoItem;
import com.example.lab3.R;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.URL;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import javax.net.ssl.HttpsURLConnection;

public class DeportesFragment extends Fragment {

    private static final String API_KEY = "ec24b1c6dd8a4d528c1205500250305";

    private EditText etBuscar;
    private Button btnBuscar;
    private RecyclerView recycler;
    private TextView tvEmpty;
    private DeportesAdapter adapter;

    public DeportesFragment() {
        super(R.layout.fragment_deportes);
    }

    @Override
    public void onViewCreated(@NonNull View v, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(v, savedInstanceState);

        etBuscar = v.findViewById(R.id.etBuscarDeportes);
        btnBuscar = v.findViewById(R.id.btnBuscarDeportes);
        recycler = v.findViewById(R.id.recyclerDeportes);
        tvEmpty = v.findViewById(R.id.tvEmpty);

        recycler.setLayoutManager(new LinearLayoutManager(getContext()));
        adapter = new DeportesAdapter();
        recycler.setAdapter(adapter);

        btnBuscar.setOnClickListener(view -> {
            String q = etBuscar.getText().toString().trim();
            if (TextUtils.isEmpty(q)) {
                Toast.makeText(getContext(), "Ingresa una ciudad/país (ej: London, Peru, Lima)", Toast.LENGTH_SHORT).show();
                return;
            }
            btnBuscar.setEnabled(false);
            tvEmpty.setVisibility(View.GONE);
            buscarDeportes(q);
        });
    }

    private void buscarDeportes(String query) {
        new Thread(() -> {
            List<FulvoItem> results = new ArrayList<>();
            String error = null;

            try {
                String q = URLEncoder.encode(query, StandardCharsets.UTF_8.name());
                String endpoint = "https://api.weatherapi.com/v1/sports.json?key=" + API_KEY + "&q=" + q;

                URL url = new URL(endpoint);
                HttpsURLConnection conn = (HttpsURLConnection) url.openConnection();
                conn.setConnectTimeout(10000);
                conn.setReadTimeout(10000);
                conn.setRequestMethod("GET");

                int code = conn.getResponseCode();
                if (code == HttpsURLConnection.HTTP_OK) {
                    BufferedReader br = new BufferedReader(new InputStreamReader(conn.getInputStream(), StandardCharsets.UTF_8));
                    StringBuilder sb = new StringBuilder();
                    String line;
                    while ((line = br.readLine()) != null) sb.append(line);
                    br.close();

                    JSONObject root = new JSONObject(sb.toString());
                    JSONArray football = root.optJSONArray("football");
                    if (football != null) {
                        for (int i = 0; i < football.length(); i++) {
                            JSONObject obj = football.getJSONObject(i);

                            String match = obj.optString("match", "");
                            String tournament = obj.optString("tournament", "");
                            String stadium = obj.optString("stadium", "");
                            String country = obj.optString("country", "");
                            String region = obj.optString("region", "");
                            String start = obj.optString("start", "");

                            FulvoItem item = new FulvoItem(match, tournament, stadium, country, region, start);

                            Set<String> conocidos = new HashSet<>();
                            conocidos.add("match");
                            conocidos.add("tournament");
                            conocidos.add("stadium");
                            conocidos.add("country");
                            conocidos.add("region");
                            conocidos.add("start");

                            JSONArray keys = obj.names();
                            if (keys != null) {
                                for (int k = 0; k < keys.length(); k++) {
                                    String key = keys.getString(k);
                                    if (!conocidos.contains(key)) {
                                        String val = String.valueOf(obj.opt(key));
                                        item.putExtra(key, val);
                                    }
                                }
                            }

                            results.add(item);
                        }
                    }
                } else {
                    error = "HTTP " + code;
                }

                conn.disconnect();
            } catch (Exception e) {
                error = e.getMessage();
            }

            String finalError = error;
            requireActivity().runOnUiThread(() -> {
                if (!isAdded() || getView() == null) return;

                btnBuscar.setEnabled(true);

                if (finalError != null) {
                    Toast.makeText(getContext(), "Error: " + finalError, Toast.LENGTH_LONG).show();
                    adapter.replaceAll(new ArrayList<>());
                    tvEmpty.setVisibility(View.VISIBLE);
                    return;
                }

                adapter.replaceAll(results);
                tvEmpty.setVisibility(results.isEmpty() ? View.VISIBLE : View.GONE);

                if (results.isEmpty()) {
                    Toast.makeText(getContext(), "No se encontró información de football", Toast.LENGTH_SHORT).show();
                }
            });
        }).start();
    }
}
