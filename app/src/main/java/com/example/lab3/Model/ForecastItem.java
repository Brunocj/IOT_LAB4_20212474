package com.example.lab3.Model;

public class ForecastItem {
    private final int idLocation;
    private final String locationName;
    private final String region;
    private final String country;
    private final String date;
    private final double maxTempC;
    private final double minTempC;
    private final String condition;
    private final String iconUrl;

    // Extras opcionales
    private final double maxWindKph;
    private final int chanceOfRain;
    private final int avgHumidity;
    private final String sunrise;
    private final String sunset;

    public ForecastItem(int idLocation, String locationName, String region, String country,
                        String date, double maxTempC, double minTempC, String condition,
                        String iconUrl, double maxWindKph, int chanceOfRain, int avgHumidity,
                        String sunrise, String sunset) {
        this.idLocation = idLocation;
        this.locationName = locationName;
        this.region = region;
        this.country = country;
        this.date = date;
        this.maxTempC = maxTempC;
        this.minTempC = minTempC;
        this.condition = condition;
        this.iconUrl = iconUrl;
        this.maxWindKph = maxWindKph;
        this.chanceOfRain = chanceOfRain;
        this.avgHumidity = avgHumidity;
        this.sunrise = sunrise;
        this.sunset = sunset;
    }

    public int getIdLocation() { return idLocation; }
    public String getLocationName() { return locationName; }
    public String getRegion() { return region; }
    public String getCountry() { return country; }
    public String getDate() { return date; }
    public double getMaxTempC() { return maxTempC; }
    public double getMinTempC() { return minTempC; }
    public String getCondition() { return condition; }
    public String getIconUrl() { return iconUrl; }
    public double getMaxWindKph() { return maxWindKph; }
    public int getChanceOfRain() { return chanceOfRain; }
    public int getAvgHumidity() { return avgHumidity; }
    public String getSunrise() { return sunrise; }
    public String getSunset() { return sunset; }
}
