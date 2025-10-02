package com.example.lab3.Fragments;

import android.content.Context;
import android.hardware.Sensor;
import android.hardware.SensorEvent;
import android.hardware.SensorEventListener;
import android.hardware.SensorManager;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.lab3.Adapter.PronosticoAdapter;
import com.example.lab3.Model.ForecastItem;
import com.example.lab3.R;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

import javax.net.ssl.HttpsURLConnection;

public class PronosticoFragment extends Fragment {

    // API KEY del enunciado para forecast.json
    private static final String API_KEY = "ec24b1c6dd8a4d528c1205500250305";

    // ---- Sensor (Acelerómetro) ----
    private SensorManager sensorManager;
    private Sensor accelerometer;
    private SensorEventListener sensorListener;

    // Umbral de agitación (en múltiplos de g)
    private static final float SHAKE_THRESHOLD_G = 1.7f;
    // Anti-rebote entre shakes (ms)
    private static final int SHAKE_DEBOUNCE_MS = 800;
    // Cuántos ítems quitar por shake
    private static final int ITEMS_TO_REMOVE = 1;
    private long lastShakeMs = 0L;
    private boolean dialogVisible = false;

    private EditText etIdLocation, etDays;
    private Button btnBuscar;
    private RecyclerView recycler;
    private PronosticoAdapter adapter;

    public PronosticoFragment() { super(R.layout.fragment_pronostico); }

    @Override
    public void onViewCreated(@NonNull View v, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(v, savedInstanceState);

        etIdLocation = v.findViewById(R.id.etIdLocation);
        etDays = v.findViewById(R.id.etDays);
        btnBuscar = v.findViewById(R.id.btnBuscarPronostico);
        recycler = v.findViewById(R.id.recyclerPronostico);

        recycler.setLayoutManager(new LinearLayoutManager(getContext()));
        adapter = new PronosticoAdapter();
        recycler.setAdapter(adapter);

        // Prefill desde argumentos (si navegaste desde LocationFragment)
        Bundle args = getArguments();
        if (args != null && args.containsKey("idLocation")) {
            int idLocation = args.getInt("idLocation", 0);
            if (idLocation > 0) {
                etIdLocation.setText(String.valueOf(idLocation));
                // Si deseas, bloquea edición:
                // etIdLocation.setEnabled(false);
            }
        }
        if (TextUtils.isEmpty(etDays.getText())) {
            etDays.setText("7"); // default
        }

        btnBuscar.setOnClickListener(view -> {
            String idStr = etIdLocation.getText().toString().trim();
            String daysStr = etDays.getText().toString().trim();

            if (TextUtils.isEmpty(idStr)) {
                Toast.makeText(getContext(), "Ingresa un idLocation válido", Toast.LENGTH_SHORT).show();
                return;
            }
            int id;
            try {
                id = Integer.parseInt(idStr);
                if (id <= 0) throw new NumberFormatException();
            } catch (NumberFormatException e) {
                Toast.makeText(getContext(), "idLocation debe ser numérico y > 0", Toast.LENGTH_SHORT).show();
                return;
            }

            int days;
            try {
                days = Integer.parseInt(daysStr);
            } catch (NumberFormatException e) {
                days = 7;
            }
            if (days < 1) days = 1;
            if (days > 14) days = 14;
            etDays.setText(String.valueOf(days));

            btnBuscar.setEnabled(false);
            fetchForecast(id, days);
        });

        // ---- Configurar acelerómetro ----
        sensorManager = (SensorManager) requireContext().getSystemService(Context.SENSOR_SERVICE);
        accelerometer = sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER);
        sensorListener = new SensorEventListener() {
            @Override
            public void onSensorChanged(SensorEvent event) {
                float ax = event.values[0];
                float ay = event.values[1];
                float az = event.values[2];

                // Convertimos a múltiplos de g
                float gX = ax / SensorManager.GRAVITY_EARTH;
                float gY = ay / SensorManager.GRAVITY_EARTH;
                float gZ = az / SensorManager.GRAVITY_EARTH;

                // Magnitud
                double gForce = Math.sqrt(gX * gX + gY * gY + gZ * gZ);

                long now = System.currentTimeMillis();
                if (gForce > SHAKE_THRESHOLD_G
                        && (now - lastShakeMs) > SHAKE_DEBOUNCE_MS
                        && adapter.getDataCount() > 0
                        && !dialogVisible) {

                    lastShakeMs = now;
                    dialogVisible = true;

                    if (!isAdded() || getView() == null) { dialogVisible = false; return; }

                    new AlertDialog.Builder(requireContext())
                            .setTitle("Eliminar pronóstico")
                            .setMessage("Se detectó una agitación. ¿Deseas eliminar el/los último(s) "
                                    + ITEMS_TO_REMOVE + " pronóstico(s)?")
                            .setPositiveButton("Eliminar", (d, which) -> {
                                int before = adapter.getDataCount();
                                adapter.removeLast(ITEMS_TO_REMOVE);
                                int removed = Math.min(ITEMS_TO_REMOVE, before);
                                Toast.makeText(requireContext(),
                                        removed > 0 ? "Eliminado(s) " + removed + " pronóstico(s)" : "No hay elementos para eliminar",
                                        Toast.LENGTH_SHORT).show();
                                dialogVisible = false;
                            })
                            .setNegativeButton("Cancelar", (d, w) -> dialogVisible = false)
                            .setOnDismissListener(dialog -> dialogVisible = false)
                            .show();
                }
            }

            @Override
            public void onAccuracyChanged(Sensor sensor, int accuracy) { /* no-op */ }
        };
    }

    @Override
    public void onResume() {
        super.onResume();
        // Registrar sensor al volver visible
        if (accelerometer != null && sensorManager != null) {
            sensorManager.registerListener(sensorListener, accelerometer, SensorManager.SENSOR_DELAY_UI);
        }
    }

    @Override
    public void onPause() {
        super.onPause();
        // Desregistrar sensor para ahorrar batería y evitar eventos en background
        if (sensorManager != null) {
            sensorManager.unregisterListener(sensorListener);
        }
    }

    private void fetchForecast(int idLocation, int days) {
        new Thread(() -> {
            List<ForecastItem> out = new ArrayList<>();
            String error = null;

            try {
                String endpoint = "https://api.weatherapi.com/v1/forecast.json"
                        + "?key=" + API_KEY
                        + "&q=id:" + idLocation
                        + "&days=" + days;

                URL url = new URL(endpoint);
                HttpsURLConnection c = (HttpsURLConnection) url.openConnection();
                c.setConnectTimeout(10000);
                c.setReadTimeout(10000);
                c.setRequestMethod("GET");

                int code = c.getResponseCode();
                if (code == HttpsURLConnection.HTTP_OK) {
                    BufferedReader br = new BufferedReader(
                            new InputStreamReader(c.getInputStream(), StandardCharsets.UTF_8)
                    );
                    StringBuilder sb = new StringBuilder();
                    String line;
                    while ((line = br.readLine()) != null) sb.append(line);
                    br.close();

                    JSONObject root = new JSONObject(sb.toString());

                    // Datos de Location
                    JSONObject loc = root.getJSONObject("location");
                    String name = loc.optString("name", "");
                    String region = loc.optString("region", "");
                    String country = loc.optString("country", "");

                    // forecast -> forecastday[]
                    JSONArray arr = root.getJSONObject("forecast").getJSONArray("forecastday");
                    for (int i = 0; i < arr.length(); i++) {
                        JSONObject f = arr.getJSONObject(i);
                        String date = f.optString("date", "");

                        JSONObject day = f.getJSONObject("day");
                        double maxC = day.optDouble("maxtemp_c", 0);
                        double minC = day.optDouble("mintemp_c", 0);
                        String cond = day.getJSONObject("condition").optString("text", "");
                        String icon = day.getJSONObject("condition").optString("icon", "");

                        double maxWind = day.optDouble("maxwind_kph", 0);
                        int chance = day.optInt("daily_chance_of_rain", -1);
                        int hum = day.optInt("avghumidity", -1);

                        JSONObject astro = f.optJSONObject("astro");
                        String sunrise = astro != null ? astro.optString("sunrise", "") : "";
                        String sunset = astro != null ? astro.optString("sunset", "") : "";

                        out.add(new ForecastItem(
                                idLocation, name, region, country,
                                date, maxC, minC, cond,
                                icon, maxWind, chance, hum, sunrise, sunset
                        ));
                    }
                } else {
                    error = "HTTP " + code;
                }
                c.disconnect();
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
                    return;
                }

                adapter.replaceAll(out);
                if (out.isEmpty()) {
                    Toast.makeText(getContext(), "Sin resultados para ese id/días", Toast.LENGTH_SHORT).show();
                }
            });
        }).start();
    }
}