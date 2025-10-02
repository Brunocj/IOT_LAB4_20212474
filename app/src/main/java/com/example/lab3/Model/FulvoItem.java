package com.example.lab3.Model;

import java.util.LinkedHashMap;
import java.util.Map;

public class FulvoItem {
    private final String match;
    private final String tournament;
    private final String stadium;
    private final String country;
    private final String region;
    private final String start;

    private final Map<String, String> extras = new LinkedHashMap<>();

    public FulvoItem(String match, String tournament, String stadium,
                     String country, String region, String start) {
        this.match = match;
        this.tournament = tournament;
        this.stadium = stadium;
        this.country = country;
        this.region = region;
        this.start = start;
    }

    public String getMatch() { return match; }
    public String getTournament() { return tournament; }
    public String getStadium() { return stadium; }
    public String getCountry() { return country; }
    public String getRegion() { return region; }
    public String getStart() { return start; }

    public Map<String, String> getExtras() { return extras; }
    public void putExtra(String key, String value) {
        if (key != null && value != null) extras.put(key, value);
    }
}
