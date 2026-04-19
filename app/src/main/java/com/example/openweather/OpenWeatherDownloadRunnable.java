package com.example.openweather;

import android.net.Uri;
import android.os.Build;
import android.util.Log;

import androidx.annotation.RequiresApi;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.net.URL;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

import javax.net.ssl.HttpsURLConnection;

public class OpenWeatherDownloadRunnable implements Runnable {

    private static final String TAG = "WeatherDownloadRunnable";

    private final MainActivity mainActivity;
    private final boolean celsius;

    //private static final String weatherURL = "https://api.openweathermap.org/data/2.5/weather";
    //private static final String weatherURL = "https://api.openweathermap.org/data/2.5/onecall";
    private static final String weatherURL = "https://api.openweathermap.org/data/3.0/onecall";
    private double lat = 41.8675766;
    private double lon = -87.616232;
    private static final String iconUrl = "https://openweathermap.org/img/w/";
    private static final String myAPIKey = "3f737cefb097e9dd654e9ea1fa450fb1";

    OpenWeatherDownloadRunnable(MainActivity mainActivity, double lat, double lon, boolean celsius) {
        this.mainActivity = mainActivity;
        this.lat = lat;
        this.lon = lon;
        this.celsius = celsius;
    }

    @RequiresApi(api = Build.VERSION_CODES.O)
    @Override
    public void run() {
        //Build Url for API call. current version is 3.0 OneCall
        Uri.Builder buildURL = Uri.parse(weatherURL).buildUpon();
        buildURL.appendQueryParameter("lat", lat + "");
        buildURL.appendQueryParameter("lon", lon + "");
        buildURL.appendQueryParameter("appid", myAPIKey);
        buildURL.appendQueryParameter("units", (celsius ? "metric" : "imperial"));
        buildURL.appendQueryParameter("lang", "en");
        buildURL.appendQueryParameter("exclude", "minutely");

        String urlToUse = buildURL.build().toString();
        Log.d(TAG, "doInBackground: " + urlToUse);

        StringBuilder sb = new StringBuilder();
        try {
            URL url = new URL(urlToUse);

            HttpsURLConnection connection = (HttpsURLConnection) url.openConnection();
            connection.setRequestMethod("GET");
            connection.setRequestProperty("Content-Type", "application/json; charset=UTF-8");
            connection.setRequestProperty("Accept", "application/json");
            connection.connect();

            //GET returns something other than HTTP_OK
            if (connection.getResponseCode() != HttpsURLConnection.HTTP_OK) {
                InputStream is = connection.getErrorStream();
                BufferedReader reader = new BufferedReader((new InputStreamReader(is)));

                String line;
                while ((line = reader.readLine()) != null) {
                    sb.append(line).append('\n');
                }
                handleError(sb.toString());
                return;
            }

            InputStream is = connection.getInputStream();
            BufferedReader reader = new BufferedReader((new InputStreamReader(is)));

            String line;
            while ((line = reader.readLine()) != null) {
                sb.append(line).append('\n');
            }

            Log.d(TAG, "doInBackground: " + sb.toString());

        } catch (Exception e) {
            Log.e(TAG, "doInBackground: ", e);
            handleResults(null);
            return;
        }

        handleResults(sb.toString());
    }

    public void handleError(String s) {
        String msg = "Error: ";
        try {
            JSONObject jObjMain = new JSONObject(s);
            msg += jObjMain.getString("message");

        } catch (JSONException e) {
            msg += e.getMessage();
        }

        String finalMsg = String.format("%s", msg);
        mainActivity.runOnUiThread(() -> mainActivity.handleError(finalMsg));
    }

    @RequiresApi(api = Build.VERSION_CODES.O)
    public void handleResults(final String jsonString) {

        final Weather w = parseJSON(jsonString);
        mainActivity.runOnUiThread(() -> mainActivity.updateData(w));
    }

    @RequiresApi(api = Build.VERSION_CODES.O)
    private Weather parseJSON(String s) {

        try {
            JSONObject jObjMain = new JSONObject(s);
            long offset = jObjMain.getLong("timezone_offset");

            // "current" section
            JSONObject jMain = jObjMain.getJSONObject("current");
            String temp = jMain.getString("temp");
            String humidity = jMain.getString("humidity");
            String feelsLike = jMain.getString("feels_like");
            String uvi = jMain.getString("uvi");
            double vis;
            if (celsius)
                vis = jMain.getDouble("visibility");
            else
                vis = jMain.getDouble("visibility") * 0.000621371;
            String visibility = vis + "";
            DateTimeFormatter hourMinA = DateTimeFormatter.ofPattern("h:mm a", Locale.getDefault());
            long sunriseT = jMain.getLong("sunrise");
            LocalDateTime lsunrise = LocalDateTime.ofEpochSecond(sunriseT + offset, 0, ZoneOffset.UTC);
            String sunrise = lsunrise.format(hourMinA);
            long sunsetT = jMain.getLong("sunset");
            LocalDateTime lsunset = LocalDateTime.ofEpochSecond(sunsetT + offset, 0, ZoneOffset.UTC);
            String sunset = lsunset.format(hourMinA);

            // "weather" section
            JSONArray weather = jMain.getJSONArray("weather");
            JSONObject jWeather = (JSONObject) weather.get(0);
            String condition = jWeather.getString("main");
            String desc = jWeather.getString("description");//
            int cloudsPer = Integer.parseInt(jMain.getString("clouds"));
            String description = desc + " (" + cloudsPer + "% clouds)";
            String icon = jWeather.getString("icon");
            icon = "_" + icon;
            int iconResId =  mainActivity.getResources().getIdentifier(icon, "drawable", mainActivity.getPackageName());

            // "wind" section
            String wind_speed = jMain.getString("wind_speed");
            String wind_deg = jMain.getString("wind_deg");
            String wind_gust = "n/a";
            try {
                wind_gust = jMain.getString("wind_gust");
            } catch (Exception e) {
                e.printStackTrace();
            }

            // "dt" section
            long dt = jMain.getLong("dt");
            DateTimeFormatter mainf = DateTimeFormatter.ofPattern("EEE MMM dd h:mm a, yyyy", Locale.getDefault());
            DateTimeFormatter weekdate = DateTimeFormatter.ofPattern("EEEE", Locale.getDefault());
            LocalDateTime ldate = LocalDateTime.ofEpochSecond(dt + offset, 0, ZoneOffset.UTC);
            LocalDateTime lweekdate = LocalDateTime.ofEpochSecond(dt + offset, 0, ZoneOffset.UTC);
            String date = ldate.format(mainf);
            String dateTemp = lweekdate.format(weekdate);

            // "daily" section
            JSONArray daily = jObjMain.getJSONArray("daily");
            JSONObject jDaily = (JSONObject) daily.get(0);
            JSONObject jDailyTemp = jDaily.getJSONObject("temp");
            String morningTemp = jDailyTemp.getString("morn");
            String dayTemp = jDailyTemp.getString("day");
            String eveningTemp = jDailyTemp.getString("eve");
            String nightTemp = jDailyTemp.getString("night");
            String[] dailyDate = new String[7];
            String[] dailyTemp = new String[7];
            String[] dailyDesc = new String[7];
            String[] dailyPrec = new String[7];
            String[] dailyUVI = new String[7];
            String[] dailyIcon = new String[7];
            String[] dailyMorn = new String[7];
            String[] dailyDay = new String[7];
            String[] dailyEve = new String[7];
            String[] dailyNight = new String[7];
            JSONObject jDailyWeather;
            DateTimeFormatter dailyf = DateTimeFormatter.ofPattern(" EEEE, d/MM", Locale.getDefault());
            LocalDateTime ldaily;
            for (int i = 0; i < 7; i++) {
                jDaily = (JSONObject) daily.get(i);
                jDailyTemp = jDaily.getJSONObject("temp");
                JSONArray dw = jDaily.getJSONArray("weather");
                jDailyWeather = (JSONObject) dw.get(0);
                long dddt = jDaily.getLong("dt");
                ldaily = LocalDateTime.ofEpochSecond(dddt + offset, 0, ZoneOffset.UTC);
                dailyDate[i] = ldaily.format(dailyf);
                dailyTemp[i] = String.format("%.0f° " + (celsius ? "C" : "F") + "/%.0f° " + (celsius ? "C" : "F"), jDailyTemp.getDouble("max"), jDailyTemp.getDouble("min"));
                dailyDesc[i] = jDailyWeather.getString("description");
                dailyPrec[i] = "(" + jDaily.getString("pop") + "% precip.)";
                dailyUVI[i] = "UIV Index: " + jDaily.getString("uvi");
                dailyIcon[i] = jDailyWeather.getString("icon");
                dailyMorn[i] = String.format("%.0f° " + (celsius ? "C" : "F"), jDailyTemp.getDouble("morn"));
                dailyDay[i] = String.format("%.0f° " + (celsius ? "C" : "F"), jDailyTemp.getDouble("day"));
                dailyEve[i] = String.format("%.0f° " + (celsius ? "C" : "F"), jDailyTemp.getDouble("eve"));
                dailyNight[i] = String.format("%.0f° " + (celsius ? "C" : "F"), jDailyTemp.getDouble("night"));
            }

            //hourly section
            JSONArray hourly = jObjMain.getJSONArray("hourly");
            JSONObject jHourly;
            LocalDateTime lhourly;
            HourlyWeather[] hourlyList = new HourlyWeather[48];
            for (int i = 0; i < 48; i++) {
                try {
                    jHourly = (JSONObject) hourly.get(i);
                    JSONArray hourlyw = jHourly.getJSONArray("weather");
                    JSONObject jHourlyWeather = (JSONObject) hourlyw.get(0);
                    long ddt = jHourly.getLong("dt");
                    lhourly = LocalDateTime.ofEpochSecond(ddt + offset, 0, ZoneOffset.UTC);
                    String hourlyDay = lhourly.format(weekdate);
                    if (hourlyDay.equals(dateTemp))
                        hourlyDay = "Today";
                    String hourlyTime = lhourly.format(hourMinA);
                    String hourlyIcon = jHourlyWeather.getString("icon");
                    hourlyIcon = "_" + hourlyIcon;
                    int iconResId2 =  mainActivity.getResources().getIdentifier(hourlyIcon, "drawable", mainActivity.getPackageName());
                    String hourlyTemp = String.format("%.0f° " + (celsius ? "C" : "F"), Double.parseDouble(jHourly.getString("temp")));
                    String hourlyDesc = jHourlyWeather.getString("description").replaceAll(" ","\n");
                    HourlyWeather hourlyWeather = new HourlyWeather(hourlyDay, hourlyTime, iconResId2, hourlyTemp, hourlyDesc, (dt));
                    hourlyList[i] = hourlyWeather;
                }
                catch (Exception e) {  e.printStackTrace(); }
            }

            return new Weather(date, temp, feelsLike, description, wind_speed, wind_deg, wind_gust, humidity, uvi, visibility, morningTemp, dayTemp, eveningTemp, nightTemp, hourlyList, sunrise, sunset, iconResId, dailyDate,dailyTemp,dailyDesc,dailyPrec,dailyUVI,dailyIcon,dailyMorn,dailyDay,dailyEve,dailyNight);

        } catch (Exception e) {
            e.printStackTrace();
        }

        return null;
    }
}
