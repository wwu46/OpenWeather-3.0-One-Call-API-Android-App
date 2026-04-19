package com.example.openweather;

public class HourlyWeather {

    private final String day;
    private final String time;
    private final int icon;
    private final String temperature;
    private final String description;
    private final Long dt;

    HourlyWeather(String day, String time, int icon, String temperature, String description, Long dt) {
        this.day = day;
        this.time = time;
        this.icon = icon;
        this.temperature = temperature;
        this.description = description;
        this.dt = dt;
    }

    public String getDay() {
        return day;
    }

    public String getTime() {
        return time;
    }

    public int getIcon() {
        return icon;
    }

    public String getTemperature() {
        return temperature;
    }

    public String getDescription() {
        return description;
    }

    public Long getDt() {
        return dt;
    }
}

