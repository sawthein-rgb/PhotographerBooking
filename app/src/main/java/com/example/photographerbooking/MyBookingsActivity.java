package com.example.photographerbooking;

import android.os.Bundle;
import android.widget.ListView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;
import java.util.Collections;

public class MyBookingsActivity extends AppCompatActivity {

    ListView lvBookings;
    ArrayList<Booking> bookingList;
    BookingAdapter adapter;
    DatabaseReference dbRef;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_my_bookings);

        lvBookings = findViewById(R.id.lvBookings);
        bookingList = new ArrayList<>();
        adapter = new BookingAdapter(this, bookingList, true);
        lvBookings.setAdapter(adapter);

        dbRef = FirebaseDatabase.getInstance("https://photographerbooking-default-rtdb.asia-southeast1.firebasedatabase.app")
                .getReference("bookings");

        String userId = FirebaseAuth.getInstance().getCurrentUser().getUid();

        dbRef.orderByChild("userId").equalTo(userId).addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot snapshot) {
                bookingList.clear();
                for (DataSnapshot item : snapshot.getChildren()) {
                    Booking b = item.getValue(Booking.class);
                    if (b != null) {
                        b.id = item.getKey();
                        bookingList.add(b);
                    }
                }
                Collections.reverse(bookingList); // newest first
                adapter.notifyDataSetChanged();
            }

            @Override
            public void onCancelled(DatabaseError error) {
                Toast.makeText(MyBookingsActivity.this, "Failed to load", Toast.LENGTH_SHORT).show();
            }
        });
    }
}