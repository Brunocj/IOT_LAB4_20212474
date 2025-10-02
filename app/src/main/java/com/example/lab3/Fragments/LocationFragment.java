package com.example.lab3.Fragments;

import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.navigation.NavOptions;
import androidx.navigation.fragment.NavHostFragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.lab3.Adapter.LocationAdapter;
import com.example.lab3.Model.LocationItem;
import com.example.lab3.R;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.URL;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

import javax.net.ssl.HttpsURLConnection;

public class LocationFragment extends Fragment {

    private static final String API_KEY = "30a2c3275bc3456ba38160745250305";
    private EditText etBuscar;
    private Button btnBuscar;
    private RecyclerView recycler;
    private LocationAdapter adapter;

    public LocationFragment() { super(R.layout.fragment_location); }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        etBuscar = view.findViewById(R.id.etBuscarLocation);
        btnBuscar = view.findViewById(R.id.btnBuscarLocation);
        recycler = view.findViewById(R.id.recyclerLocation);

        recycler.setLayoutManager(new LinearLayoutManager(getContext()));
        adapter = new LocationAdapter();
        recycler.setAdapter(adapter);

        adapter.setOnItemClickListener(item -> {
            Bundle b = new Bundle();
            b.putInt("idLocation", item.getId());
            b.putString("name", item.getName());

            NavOptions opts = new NavOptions.Builder()
                    .setLaunchSingleTop(true)
                    .setRestoreState(true)
                    .build();

            NavHostFragment.findNavController(LocationFragment.this)
                    .navigate(R.id.pronosticoFragment, b, opts);
        });

        btnBuscar.setOnClickListener(v -> {
            String q = etBuscar.getText().toString().trim();
            if (TextUtils.isEmpty(q)) {
                Toast.makeText(getContext(), "Ingresa una ciudad/distrito (ej: miraflores lima)", Toast.LENGTH_SHORT).show();
                return;
            }
            btnBuscar.setEnabled(false);
            buscarLocaciones(q);
        });
    }

    private void buscarLocaciones(String query) {
        new Thread(() -> {
            List<LocationItem> results = new ArrayList<>();
            String errorMsg = null;

            try {
                String q = URLEncoder.encode(query, StandardCharsets.UTF_8.name());
                String endpoint = "https://api.weatherapi.com/v1/search.json?key=" + API_KEY + "&q=" + q;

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

                    // Respuesta: JSONArray
                    JSONArray arr = new JSONArray(sb.toString());
                    for (int i = 0; i < arr.length(); i++) {
                        JSONObject o = arr.getJSONObject(i);
                        int id = o.optInt("id");
                        String name = o.optString("name", "");
                        String region = o.optString("region", "");
                        String country = o.optString("country", "");
                        double lat = o.optDouble("lat", 0.0);
                        double lon = o.optDouble("lon", 0.0);
                        String urlStr = o.optString("url", "");

                        if (id != 0) {
                            results.add(new LocationItem(id, name, region, country, lat, lon, urlStr));
                        }
                    }
                } else {
                    errorMsg = "Error HTTP: " + code;
                }
                conn.disconnect();
            } catch (Exception e) {
                errorMsg = e.getMessage();
            }

            String finalErrorMsg = errorMsg;
            requireActivity().runOnUiThread(() -> {
                if (!isAdded() || getView() == null) return;

                btnBuscar.setEnabled(true);

                if (finalErrorMsg != null) {
                    Toast.makeText(getContext(), "No se pudo obtener data: " + finalErrorMsg, Toast.LENGTH_LONG).show();
                    adapter.replaceAll(new ArrayList<>());
                    return;
                }

                adapter.replaceAll(results);
                if (results.isEmpty()) {
                    Toast.makeText(getContext(), "Sin resultados. Intenta ser más específico (ej: \"miraflores lima\").", Toast.LENGTH_SHORT).show();
                }
            });
        }).start();
    }
}