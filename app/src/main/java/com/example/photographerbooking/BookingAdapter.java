package com.example.photographerbooking;

import android.content.Context;
import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.TextView;

import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

import java.util.ArrayList;

public class BookingAdapter extends ArrayAdapter<Booking> {

    boolean showCancel;
    DatabaseReference dbRef;

    public BookingAdapter(Context context, ArrayList<Booking> list, boolean showCancel) {
        super(context, 0, list);
        this.showCancel = showCancel;
        dbRef = FirebaseDatabase.getInstance("https://photographerbooking-default-rtdb.asia-southeast1.firebasedatabase.app")
                .getReference("bookings");
    }

    @Override
    public View getView(int position, View convertView, ViewGroup parent) {
        if (convertView == null) {
            convertView = LayoutInflater.from(getContext()).inflate(R.layout.item_booking, parent, false);
        }

        final Booking b = getItem(position);

        TextView tvTitle = convertView.findViewById(R.id.tvTitle);
        TextView tvDetails = convertView.findViewById(R.id.tvDetails);
        TextView tvStatus = convertView.findViewById(R.id.tvStatus);
        Button btnCancel = convertView.findViewById(R.id.btnCancel);

        String date = b.date;
        if (date == null) {
            date = "-";
        }
        String time = b.time;
        if (time == null) {
            time = "-";
        }
        String status = b.status;
        if (status == null) {
            status = "Pending";
        }

        tvTitle.setText(b.name + " - " + b.shootType);
        tvDetails.setText("Date: " + date + " at " + time
                + "\n" + b.hours + " hour(s) | Add-ons: " + b.addOns
                + "\nTotal: $" + b.price);

        tvStatus.setText("Status: " + status);
        if (status.equals("Confirmed")) {
            tvStatus.setTextColor(Color.parseColor("#4CAF50"));
        } else if (status.equals("Pending")) {
            tvStatus.setTextColor(Color.parseColor("#FFA726"));
        } else {
            tvStatus.setTextColor(Color.parseColor("#EF5350"));
        }

        if (showCancel && status.equals("Pending")) {
            btnCancel.setVisibility(View.VISIBLE);
        } else {
            btnCancel.setVisibility(View.GONE);
        }

        btnCancel.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                dbRef.child(b.id).child("status").setValue("Cancelled");
            }
        });

        return convertView;
    }
}