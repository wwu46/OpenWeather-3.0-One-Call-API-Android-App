package com.example.openweather;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;

import android.content.ContentUris;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.SharedPreferences;
import android.location.Address;
import android.location.Geocoder;
import android.net.ConnectivityManager;
import android.net.NetworkInfo;
import android.net.Uri;
import android.os.Bundle;
import android.provider.CalendarContract;
import android.text.InputType;
import android.view.Gravity;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class MainActivity extends AppCompatActivity implements View.OnClickListener {

    private boolean celsius = false;
    private SharedPreferences.Editor editor;
    private final ArrayList<HourlyWeather> hourlyList = new ArrayList<>();
    private RecyclerView recyclerView;
    private HourlyWeatherAdapter hourlyAdapter;
    private String[] dailyDate = new String[7];
    private String[] dailyTemp = new String[7];
    private String[] dailyDesc = new String[7];
    private String[] dailyPrec = new String[7];
    private String[] dailyUVI = new String[7];
    private String[] dailyIcon = new String[7];
    private String[] dailyMorn = new String[7];
    private String[] dailyDay = new String[7];
    private String[] dailyEve = new String[7];
    private String[] dailyNight = new String[7];

    private String locale = "Chicago, US";
    private Double lat = 41.8675766;
    private Double lon = -87.616232;

    private SwipeRefreshLayout swiper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        swiper = findViewById(R.id.swiperefresh);

        swiper.setOnRefreshListener(new SwipeRefreshLayout.OnRefreshListener() {
            @Override
            public void onRefresh() {
                refreshData();
                swiper.setRefreshing(false); // This stops the busy-circle
            }
        });

        recyclerView = findViewById(R.id.hourly_recycler);
        hourlyAdapter = new HourlyWeatherAdapter(hourlyList, this);
        recyclerView.setAdapter(hourlyAdapter);
        recyclerView.setLayoutManager(new LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false));

        SharedPreferences sharedPref = getPreferences(Context.MODE_PRIVATE);
        editor = sharedPref.edit();
        if (!sharedPref.contains("CELSIUS")) {
            editor.putBoolean("CELSIUS", false);
            editor.apply();
        }

        celsius = sharedPref.getBoolean("CELSIUS", false);
        locale = sharedPref.getString("LOCALE", locale);
        lat = (double) sharedPref.getFloat("LAT", lat.floatValue());
        lon = (double) sharedPref.getFloat("LON", lon.floatValue());
        doDownload();
    }

    @Override
    protected void onResume() {
        super.onResume();
    }

    @Override
    protected void onPause() { super.onPause(); }

    @Override
    public void onClick(View view) {
        int pos = recyclerView.getChildLayoutPosition(view);
        Toast toast = Toast.makeText(this, "Opening Calender with epoch: " + hourlyList.get(pos).getDt(), Toast.LENGTH_SHORT);
        toast.show();
        Uri.Builder builder = CalendarContract.CONTENT_URI.buildUpon();
        builder.appendPath("time");
        ContentUris.appendId(builder, hourlyList.get(pos).getDt());
        Intent intent = new Intent(Intent.ACTION_VIEW).setData(builder.build());
        startActivity(intent);
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.main_menu, menu);
        if (celsius)
            menu.findItem(R.id.menu_celsius).setIcon(R.drawable.units_c);
        else
            menu.findItem(R.id.menu_celsius).setIcon(R.drawable.units_f);
        return super.onCreateOptionsMenu(menu);
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {

        if (!hasNetworkConnection()) {
            Toast toast = Toast.makeText(this, "Feature cannot be used when there is no network connection", Toast.LENGTH_SHORT);
            toast.show();
            return super.onOptionsItemSelected(item);
        }

        if (item.getItemId() == R.id.menu_celsius) {
            if (celsius) {
                item.setIcon(R.drawable.units_f);
                celsius = false;
                editor.putBoolean("CELSIUS", false);
            }
            else {
                item.setIcon(R.drawable.units_c);
                celsius = true;
                editor.putBoolean("CELSIUS", true);
            }
            editor.apply();
            doDownload();
        } else if (item.getItemId() == R.id.menu_calendar) {
            Intent intent = new Intent(this, SevenDayWeather.class);
            intent.putExtra("date", dailyDate);
            intent.putExtra("temp", dailyTemp);
            intent.putExtra("desc", dailyDesc);
            intent.putExtra("prec", dailyPrec);
            intent.putExtra("uvi", dailyUVI);
            intent.putExtra("icon", dailyIcon);
            intent.putExtra("morn", dailyMorn);
            intent.putExtra("day", dailyDay);
            intent.putExtra("eve", dailyEve);
            intent.putExtra("night", dailyNight);
            intent.putExtra("locale", locale);
            startActivity(intent);
        }
        else if (item.getItemId() == R.id.menu_location) {
            geoDialog(this);
        }
        return super.onOptionsItemSelected(item);
    }

    private void doDownload() {
        if (!hasNetworkConnection()) {
            clearData();
        }
        else {
            OpenWeatherDownloadRunnable loaderTaskRunnable = new OpenWeatherDownloadRunnable(this, lat, lon, celsius);
            new Thread(loaderTaskRunnable).start();
        }
    }

    public void handleError(String s) {

        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Data Problem")
                .setMessage(s)
                .setPositiveButton("OK", (dialogInterface, i) -> {})
                .create().show();
    }

    public void clearData() {
        TextView city = findViewById(R.id.city);
        city.setText("");

        TextView temp = findViewById(R.id.temp);
        temp.setText("");

        TextView description = findViewById(R.id.description);
        description.setText("");

        TextView date = findViewById(R.id.date);
        date.setText("No internet connection");

        TextView wind = findViewById(R.id.wind);
        wind.setText("");

        TextView humid = findViewById(R.id.humidity);
        humid.setText("");

        ImageView image = findViewById(R.id.imageView);
        image.setVisibility(View.INVISIBLE);

        TextView feelsLike = findViewById(R.id.feels_like);
        feelsLike.setText("");

        TextView uvi = findViewById(R.id.uvi);
        uvi.setText("");

        TextView visibility = findViewById(R.id.visibility);
        visibility.setText("");

        TextView morningTemp = findViewById(R.id.temp1);
        morningTemp.setText("");

        TextView dayTemp = findViewById(R.id.temp2);
        dayTemp.setText("");

        TextView eveningTemp = findViewById(R.id.temp3);
        eveningTemp.setText("");

        TextView nightTemp = findViewById(R.id.temp4);
        nightTemp.setText("");

        TextView sunrise = findViewById(R.id.sunrise);
        sunrise.setText("");

        TextView sunset = findViewById(R.id.sunset);
        sunset.setText("");

        LinearLayout ll = findViewById(R.id.linearLayout2);
        ll.setVisibility(View.INVISIBLE);

        hourlyList.clear();
    }

    public void updateData(Weather weather) {
        if (weather == null) {
            Toast.makeText(this, "Please Enter a Valid City Name", Toast.LENGTH_SHORT).show();
            return;
        }
        TextView city = findViewById(R.id.city);
        city.setText(locale);

        TextView temp = findViewById(R.id.temp);
        temp.setText(String.format("%.0f° " + (celsius ? "C" : "F"), Double.parseDouble(weather.getTemp())));

        TextView description = findViewById(R.id.description);
        description.setText(String.format("%s", weather.getDescription()));

        TextView date = findViewById(R.id.date);
        date.setText(String.format("%s", weather.getDate()));

        TextView wind = findViewById(R.id.wind);
        if (weather.getWindGust().equals("n/a"))
            wind.setText(String.format("Wind: " + getDirection(Double.parseDouble(weather.getWindDeg())) + " at %.0f " + (celsius ? "mps" : "mph"), Double.parseDouble(weather.getWindSpeed())));
        else
            wind.setText(String.format("Wind: " + getDirection(Double.parseDouble(weather.getWindDeg())) + " at %.0f " + (celsius ? "mps" : "mph") + " with %.0f " + (celsius ? "mps" : "mph") + " gusts", Double.parseDouble(weather.getWindSpeed()), Double.parseDouble(weather.getWindGust())));

        TextView humid = findViewById(R.id.humidity);
        humid.setText(String.format(Locale.getDefault(), "Humidity: %.0f%%", Double.parseDouble(weather.getHumidity())));

        ImageView image = findViewById(R.id.imageView);
        image.setImageResource(weather.getIcon());
        image.setVisibility(View.VISIBLE);

        TextView feelsLike = findViewById(R.id.feels_like);
        feelsLike.setText(String.format("Feels Like: %.0f° " + (celsius ? "C" : "F"), Double.parseDouble(weather.getFeelsLike())));

        TextView uvi = findViewById(R.id.uvi);
        uvi.setText(String.format("UI Index: %s", weather.getUvi()));

        TextView visibility = findViewById(R.id.visibility);
        visibility.setText(String.format("Visibility: %.1f " + (celsius ? "m" : "mi"), Double.parseDouble(weather.getVisibility())));

        TextView morningTemp = findViewById(R.id.temp1);
        morningTemp.setText(String.format("%.0f° " + (celsius ? "C" : "F"), Double.parseDouble(weather.getMorningTemp())));

        TextView dayTemp = findViewById(R.id.temp2);
        dayTemp.setText(String.format("%.0f° " + (celsius ? "C" : "F"), Double.parseDouble(weather.getDayTemp())));

        TextView eveningTemp = findViewById(R.id.temp3);
        eveningTemp.setText(String.format("%.0f° " + (celsius ? "C" : "F"), Double.parseDouble(weather.getEveningTemp())));

        TextView nightTemp = findViewById(R.id.temp4);
        nightTemp.setText(String.format("%.0f° " + (celsius ? "C" : "F"), Double.parseDouble(weather.getNightTemp())));

        TextView sunrise = findViewById(R.id.sunrise);
        sunrise.setText(String.format("Sunrise: %s", weather.getSunrise()));

        TextView sunset = findViewById(R.id.sunset);
        sunset.setText(String.format("Sunset: %s", weather.getSunset()));

        LinearLayout ll = findViewById(R.id.linearLayout2);
        ll.setVisibility(View.VISIBLE);

        hourlyList.clear();
        for (int i = 0; i < 48; i++) {
            hourlyList.add(weather.getDailyList()[i]);
            hourlyAdapter.notifyItemChanged(i);
        }

        this.dailyDate = weather.getDailyDate();
        this.dailyTemp = weather.getDailyTemp();
        this.dailyDesc = weather.getDailyDesc();
        this.dailyPrec = weather.getDailyPrec();
        this.dailyUVI = weather.getDailyUVI();
        this.dailyIcon = weather.getDailyIcon();
        this.dailyMorn = weather.getDailyMorn();
        this.dailyDay = weather.getDailyDay();
        this.dailyEve = weather.getDailyEve();
        this.dailyNight = weather.getDailyNight();
    }

    private String getDirection(double degrees) {
        if (degrees >= 337.5 || degrees < 22.5)
            return "N";
        if (degrees >= 22.5 && degrees < 67.5)
            return "NE";
        if (degrees >= 67.5 && degrees < 112.5)
            return "E";
        if (degrees >= 112.5 && degrees < 157.5)
            return "SE";
        if (degrees >= 157.5 && degrees < 202.5)
            return "S";
        if (degrees >= 202.5 && degrees < 247.5)
            return "SW";
        if (degrees >= 247.5 && degrees < 292.5)
            return "W";
        if (degrees >= 292.5 && degrees < 337.5)
            return "NW";
        return "X"; // We'll use 'X' as the default if we get a bad value
    }

    @Nullable
    private String getLocationName(String userProvidedLocation) {
        Geocoder geocoder = new Geocoder(this); // Here, “this” is an Activity
        try {
            List<Address> address =
                    geocoder.getFromLocationName(userProvidedLocation, 1);
            if (address == null || address.isEmpty()) {
                // Nothing returned!
                return null;
            }
            String country = address.get(0).getCountryCode();
            String p1;
            String p2;
            if (country.equals("US")) {
                p1 = address.get(0).getLocality();
                p2 = address.get(0).getAdminArea();
            } else {
                p1 = address.get(0).getLocality();
                if (p1 == null)
                    p1 = address.get(0).getSubAdminArea();
                p2 = address.get(0).getCountryName();
            }
            locale = p1 + ", " + p2;
            editor.putString("LOCALE", locale);
            return locale;
        } catch (IOException e) {
            // Failure to get an Address object
            return null;
        }
    }

    @Nullable
    private double[] getLatLon(String userProvidedLocation) {
        Geocoder geocoder = new Geocoder(this); // Here, “this” is an Activity
        try {
            List<Address> address =
                    geocoder.getFromLocationName(userProvidedLocation, 1);
            if (address == null || address.isEmpty()) {
                // Nothing returned!
                return null;
            }
            lat = address.get(0).getLatitude();
            editor.putFloat("LAT", lat.floatValue());
            lon = address.get(0).getLongitude();
            editor.putFloat("LON", lon.floatValue());

            return new double[] {lat, lon};
        } catch (IOException e) {
            // Failure to get an Address object
            return null;
        }
    }

    public void geoDialog(MainActivity ma) {
        // Single input value dialog
        AlertDialog.Builder builder = new AlertDialog.Builder(this);

        // Create an edittext and set it to be the builder's view
        final EditText et = new EditText(this);
        et.setInputType(InputType.TYPE_CLASS_TEXT);
        et.setGravity(Gravity.CENTER_HORIZONTAL);
        builder.setView(et);

        // lambda can be used here (as is below)
        builder.setPositiveButton("OK", new DialogInterface.OnClickListener() {
            public void onClick(DialogInterface dialog, int id) {
                getLatLon(et.getText().toString());
                getLocationName(et.getText().toString());
                OpenWeatherDownloadRunnable loaderTaskRunnable = new OpenWeatherDownloadRunnable(ma, lat, lon, celsius);
                new Thread(loaderTaskRunnable).start();
            }
        });
        // lambda can be used here (as is below)
        builder.setNegativeButton("CANCEL", new DialogInterface.OnClickListener() {
            public void onClick(DialogInterface dialog, int id) {
                Toast.makeText(MainActivity.this, "You changed your mind!", Toast.LENGTH_SHORT).show();
            }
        });

        builder.setTitle("Enter a Location");
        builder.setMessage("For US location, enter as 'City', or 'City, State'\n\nFor international locations enter as 'City, Country'");

        AlertDialog dialog = builder.create();
        dialog.show();
    }

    private boolean hasNetworkConnection() {
        ConnectivityManager connectivityManager = getSystemService(ConnectivityManager.class);
        NetworkInfo networkInfo = connectivityManager.getActiveNetworkInfo();
        return (networkInfo != null && networkInfo.isConnectedOrConnecting());
    }

    private void refreshData() {
        if (!hasNetworkConnection()) {
            Toast toast = Toast.makeText(this, "No network connection", Toast.LENGTH_SHORT);
            toast.show();
        } else {
            doDownload();
        }
    }
}