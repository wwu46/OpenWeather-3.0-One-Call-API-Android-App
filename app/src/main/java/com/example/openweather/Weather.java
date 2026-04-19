package com.example.openweather;

class Weather {

    private final String date;
    private final String temp;
    private final String feelsLike;
    private final String description;
    private final String wind_speed;
    private final String wind_deg;
    private final String wind_gust;
    private final String humidity;
    private final String uvi;
    private final String visibility;
    private final String morningTemp;
    private final String dayTemp;
    private final String eveningTemp;
    private final String nightTemp;
    private final String sunrise;
    private final String sunset;
    private final int icon;
    private final HourlyWeather[] dailyList;
    private final String[] dailyDate;
    private final String[] dailyTemp;
    private final String[] dailyDesc;
    private final String[] dailyPrec;
    private final String[] dailyUVI;
    private final String[] dailyIcon;
    private final String[] dailyMorn;
    private final String[] dailyDay;
    private final String[] dailyEve;
    private final String[] dailyNight;

    Weather(String date, String temp, String feelsLike, String description,
            String wind_speed, String wind_deg, String wind_gust, String humidity, String uvi,
            String visibility, String morningTemp, String dayTemp, String eveningTemp,
            String nightTemp, HourlyWeather[] dailyList, String sunrise, String sunset, int icon,
            String[] dailyDate, String[] dailyTemp, String[] dailyDesc, String[] dailyPrec, String[] dailyUVI,
            String[] dailyIcon, String[] dailyMorn, String[] dailyDay, String[] dailyEve, String[] dailyNight) {
        this.date = date;
        this.temp = temp;
        this.feelsLike = feelsLike;
        this.description = description;
        this.wind_speed = wind_speed;
        this.wind_deg = wind_deg;
        this.wind_gust = wind_gust;
        this.humidity = humidity;
        this.uvi = uvi;
        this.visibility = visibility;
        this.morningTemp = morningTemp;
        this.dayTemp = dayTemp;
        this.eveningTemp = eveningTemp;
        this.nightTemp = nightTemp;
        this.dailyList = dailyList;
        this.sunrise = sunrise;
        this.sunset = sunset;
        this.icon = icon;
        this.dailyDate = dailyDate;
        this.dailyTemp = dailyTemp;
        this.dailyDesc = dailyDesc;
        this.dailyPrec = dailyPrec;
        this.dailyUVI = dailyUVI;
        this.dailyIcon = dailyIcon;
        this.dailyMorn = dailyMorn;
        this.dailyDay = dailyDay;
        this.dailyEve = dailyEve;
        this.dailyNight = dailyNight;
    }

    String getDescription() {
        return description;
    }

    String getTemp() {
        return temp;
    }

    String getHumidity() {
        return humidity;
    }

    String getWindSpeed() {
        return wind_speed;
    }

    String getWindDeg() {
        return wind_deg;
    }

    String getWindGust() {
        return wind_gust;
    }

    String getDate() {
        return date;
    }

    String getFeelsLike() {
        return feelsLike;
    }

    String getUvi() {
        return uvi;
    }

    String getVisibility() {
        return visibility;
    }

    String getMorningTemp() {
        return morningTemp;
    }

    String getDayTemp() {
        return dayTemp;
    }

    String getEveningTemp() {
        return eveningTemp;
    }

    String getNightTemp() {
        return nightTemp;
    }

    String getSunrise() {
        return sunrise;
    }

    String getSunset() {
        return sunset;
    }

    HourlyWeather[] getDailyList() {
        return dailyList;
    }

    public int getIcon() {
        return icon;
    }

    public String getWind_speed() {
        return wind_speed;
    }

    public String getWind_deg() {
        return wind_deg;
    }

    public String getWind_gust() {
        return wind_gust;
    }

    public String[] getDailyDate() {
        return dailyDate;
    }

    public String[] getDailyTemp() {
        return dailyTemp;
    }

    public String[] getDailyDesc() {
        return dailyDesc;
    }

    public String[] getDailyPrec() {
        return dailyPrec;
    }

    public String[] getDailyUVI() {
        return dailyUVI;
    }

    public String[] getDailyIcon() {
        return dailyIcon;
    }

    public String[] getDailyMorn() {
        return dailyMorn;
    }

    public String[] getDailyDay() {
        return dailyDay;
    }

    public String[] getDailyEve() {
        return dailyEve;
    }

    public String[] getDailyNight() {
        return dailyNight;
    }
}
