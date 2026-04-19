package com.example.openweather;

public class DailyWeather {

    private final String daydate;
    private final int icon;
    private final String temp;
    private final String desc;
    private final String prec;
    private final String uvi;
    private final String tempMorn;
    private final String tempDay;
    private final String tempEve;
    private final String tempNight;

    DailyWeather(String daydate, int icon, String temp, String desc, String prec, String uvi, String tempMorn, String tempDay, String tempEve, String tempNight) {
        this.daydate = daydate;
        this.icon = icon;
        this.temp = temp;
        this.desc = desc;
        this.prec = prec;
        this.uvi = uvi;
        this.tempMorn = tempMorn;
        this.tempDay = tempDay;
        this.tempEve = tempEve;
        this.tempNight = tempNight;
    }

    public String getDaydate() {
        return daydate;
    }

    public int getIcon() {
        return icon;
    }

    public String getTemp() {
        return temp;
    }

    public String getDesc() {
        return desc;
    }

    public String getPrec() {
        return prec;
    }

    public String getUvi() {
        return uvi;
    }

    public String getTempMorn() {
        return tempMorn;
    }

    public String getTempDay() {
        return tempDay;
    }

    public String getTempEve() {
        return tempEve;
    }

    public String getTempNight() {
        return tempNight;
    }
}
