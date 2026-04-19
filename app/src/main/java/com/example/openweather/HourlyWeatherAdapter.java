package com.example.openweather;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;

public class HourlyWeatherAdapter extends RecyclerView.Adapter<MyViewHolder> {

    private ArrayList<HourlyWeather> dailyList;
    private MainActivity ma;

    HourlyWeatherAdapter(ArrayList<HourlyWeather> dailyList, MainActivity ma) {
        this.dailyList = dailyList;
        this.ma = ma;
    }

    @NonNull
    @Override
    public MyViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View inflatedLayout = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.hourly_weather, parent, false);

        inflatedLayout.setOnClickListener(ma);

        return new MyViewHolder(inflatedLayout);
    }

    @Override
    public void onBindViewHolder(@NonNull MyViewHolder holder, int position) {

        HourlyWeather d = dailyList.get(position);

        holder.day.setText(d.getDay());
        holder.time.setText(d.getTime());
        holder.icon.setImageResource(d.getIcon());
        holder.temp.setText(d.getTemperature());
        holder.description.setText(d.getDescription());
    }

    @Override
    public int getItemCount() {
        return dailyList.size();
    }
}
