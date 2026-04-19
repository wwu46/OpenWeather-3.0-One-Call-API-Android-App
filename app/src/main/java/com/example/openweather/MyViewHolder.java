package com.example.openweather;

import androidx.recyclerview.widget.RecyclerView;

import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;

public class MyViewHolder extends RecyclerView.ViewHolder {

    public TextView day;
    public TextView time;
    public ImageView icon;
    public TextView temp;
    public TextView description;

    MyViewHolder(View view) {
        super(view);
        day = view.findViewById(R.id.daily_day);
        time = view.findViewById(R.id.daily_time);
        icon = view.findViewById(R.id.daily_icon);
        temp = view.findViewById(R.id.daily_temp);
        description = view.findViewById(R.id.daily_description);
    }
}
