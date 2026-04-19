package com.example.openweather;

import android.content.Intent;
import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;

public class SevenDayWeather extends AppCompatActivity {

    private RecyclerView recyclerView;
    private DailyWeatherAdapter dailyAdapter;
    private ArrayList<DailyWeather> dailyList = new ArrayList<>();
    private static final String iconUrl = "https://openweathermap.org/img/w/";

    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.seven_day_weather);

        recyclerView = findViewById(R.id.daily_recycler);
        dailyAdapter = new DailyWeatherAdapter(this.dailyList);
        recyclerView.setAdapter(dailyAdapter);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        Intent intent = getIntent();
        String title = intent.getStringExtra("locale");
        this.getSupportActionBar().setTitle(title);

        for (int i = 0; i < 7; i++) {
            String dailyIcon = intent.getStringArrayExtra("icon")[i];
            dailyIcon = "_" + dailyIcon;
            int iconResId =  this.getResources().getIdentifier(dailyIcon, "drawable", this.getPackageName());
            this.dailyList.add(new DailyWeather(intent.getStringArrayExtra("date")[i],
                    iconResId,
                    intent.getStringArrayExtra("temp")[i],
                    intent.getStringArrayExtra("desc")[i],
                    intent.getStringArrayExtra("prec")[i],
                    intent.getStringArrayExtra("uvi")[i],
                    intent.getStringArrayExtra("morn")[i],
                    intent.getStringArrayExtra("day")[i],
                    intent.getStringArrayExtra("eve")[i],
                    intent.getStringArrayExtra("night")[i]));
            dailyAdapter.notifyItemChanged(i);
        }
    }
}
