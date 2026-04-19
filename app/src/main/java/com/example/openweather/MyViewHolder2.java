package com.example.openweather;

import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.recyclerview.widget.RecyclerView;

public class MyViewHolder2 extends RecyclerView.ViewHolder {

    public TextView daydate;
    public ImageView icon;
    public TextView temp;
    public TextView desc;
    public TextView prec;
    public TextView uvi;
    public TextView tempMorn;
    public TextView tempDay;
    public TextView tempEve;
    public TextView tempNight;

    MyViewHolder2(View view) {
        super(view);
        daydate = view.findViewById(R.id.dailyDayDate);
        icon = view.findViewById(R.id.dailyIcon);
        temp = view.findViewById(R.id.dailyTemp);
        desc = view.findViewById(R.id.dailyDesc);
        prec = view.findViewById(R.id.dailyPrec);
        uvi = view.findViewById(R.id.dailyUVI);
        tempMorn = view.findViewById(R.id.temp5);
        tempDay = view.findViewById(R.id.temp6);
        tempEve = view.findViewById(R.id.temp7);
        tempNight = view.findViewById(R.id.temp8);
    }
}
