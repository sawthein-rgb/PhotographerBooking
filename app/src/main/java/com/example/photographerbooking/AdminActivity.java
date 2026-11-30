package com.example.photographerbooking;
import android.content.DialogInterface;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.Button;
import android.widget.ListView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;
import java.util.Collections;

public class AdminActivity extends AppCompatActivity {

    ListView lvAdmin;
    Button btnLogout;
    ArrayList<Booking> bookingList;
    BookingAdapter adapter;
    DatabaseReference dbRef;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin);

        lvAdmin = findViewById(R.id.lvAdmin);
        btnLogout = findViewById(R.id.btnLogout);
        bookingList = new ArrayList<>();
        adapter = new BookingAdapter(this, bookingList, false);
        lvAdmin.setAdapter(adapter);

        dbRef = FirebaseDatabase.getInstance("https://photographerbooking-default-rtdb.asia-southeast1.firebasedatabase.app")
                .getReference("bookings");

        dbRef.addValueEventListener(new ValueEventListener() {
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
                Toast.makeText(AdminActivity.this, "Failed to load", Toast.LENGTH_SHORT).show();
            }
        });

        lvAdmin.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            @Override
            public void onItemClick(AdapterView<?> parent, View view, int position, long id) {
                final Booking b = bookingList.get(position);

                if ("Cancelled".equals(b.status)) {
                    Toast.makeText(AdminActivity.this, "User already cancelled this booking", Toast.LENGTH_SHORT).show();
                    return;
                }

                String[] options = {"Confirm", "Reject"};
                new AlertDialog.Builder(AdminActivity.this)
                        .setTitle(b.name + " - " + b.shootType)
                        .setItems(options, new DialogInterface.OnClickListener() {
                            @Override
                            public void onClick(DialogInterface dialog, int which) {
                                String newStatus = "Confirmed";
                                if (which == 1) {
                                    newStatus = "Rejected";
                                }
                                dbRef.child(b.id).child("status").setValue(newStatus);
                            }
                        })
                        .show();
            }
        });

        btnLogout.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                FirebaseAuth.getInstance().signOut();
                startActivity(new Intent(AdminActivity.this, MainActivity.class));
                finish();
            }
        });
    }
}