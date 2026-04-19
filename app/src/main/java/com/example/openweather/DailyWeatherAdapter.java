package com.example.openweather;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;

public class DailyWeatherAdapter extends RecyclerView.Adapter<MyViewHolder2> {

    private ArrayList<DailyWeather> dailyList;

    DailyWeatherAdapter(ArrayList<DailyWeather> dailyList) {
        this.dailyList = dailyList;
    }

    @NonNull
    @Override
    public MyViewHolder2 onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {

        View inflatedLayout = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.daily_weather, parent, false);

        return new MyViewHolder2(inflatedLayout);
    }

    @Override
    public void onBindViewHolder(@NonNull MyViewHolder2 holder, int position) {

        DailyWeather d = dailyList.get(position);

        holder.daydate.setText(d.getDaydate());
        holder.icon.setImageResource(d.getIcon());;
        holder.temp.setText(d.getTemp());
        holder.desc.setText(d.getDesc());
        holder.prec.setText(d.getPrec());
        holder.uvi.setText(d.getUvi());
        holder.tempMorn.setText(d.getTempMorn());
        holder.tempDay.setText(d.getTempDay());
        holder.tempEve.setText(d.getTempEve());
        holder.tempNight.setText(d.getTempNight());
    }

    @Override
    public int getItemCount() {
        return dailyList.size();
    }
}
