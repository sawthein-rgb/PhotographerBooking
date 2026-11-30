package com.example.photographerbooking;

import android.app.DatePickerDialog;
import android.app.TimePickerDialog;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.CompoundButton;
import android.widget.DatePicker;
import android.widget.EditText;
import android.widget.SeekBar;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.TimePicker;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

import java.util.Calendar;
import java.util.HashMap;

public class BookingActivity extends AppCompatActivity {

    EditText etClientName;
    Spinner spShootType;
    CheckBox cbEditing, cbAlbum;
    SeekBar sbHours;
    TextView tvHours, tvPrice;
    Button btnDate, btnTime, btnBook, btnMyBookings;
    DatabaseReference dbRef;
    int hours = 1;
    int price = 0;
    String date = "";
    String time = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_booking);

        etClientName = findViewById(R.id.etClientName);
        spShootType = findViewById(R.id.spShootType);
        cbEditing = findViewById(R.id.cbEditing);
        cbAlbum = findViewById(R.id.cbAlbum);
        sbHours = findViewById(R.id.sbHours);
        tvHours = findViewById(R.id.tvHours);
        tvPrice = findViewById(R.id.tvPrice);
        btnDate = findViewById(R.id.btnDate);
        btnTime = findViewById(R.id.btnTime);
        btnBook = findViewById(R.id.btnBook);
        btnMyBookings = findViewById(R.id.btnMyBookings);

        dbRef = FirebaseDatabase.getInstance("https://photographerbooking-default-rtdb.asia-southeast1.firebasedatabase.app")
                .getReference("bookings");

        String[] types = {"Wedding", "Graduation", "Portrait", "Event", "Product"};
        ArrayAdapter<String> adapter = new ArrayAdapter<String>(this,
                R.layout.item_text, types);
        adapter.setDropDownViewResource(R.layout.item_text);
        spShootType.setAdapter(adapter);

        spShootType.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                updatePrice();
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
            }
        });

        CompoundButton.OnCheckedChangeListener checkListener = new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
                updatePrice();
            }
        };
        cbEditing.setOnCheckedChangeListener(checkListener);
        cbAlbum.setOnCheckedChangeListener(checkListener);

        sbHours.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                hours = progress + 1;
                tvHours.setText("Duration: " + hours + " hour(s)");
                updatePrice();
            }

            @Override
            public void onStartTrackingTouch(SeekBar seekBar) {
            }

            @Override
            public void onStopTrackingTouch(SeekBar seekBar) {
            }
        });

        btnDate.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Calendar cal = Calendar.getInstance();
                DatePickerDialog dialog = new DatePickerDialog(BookingActivity.this,
                        new DatePickerDialog.OnDateSetListener() {
                            @Override
                            public void onDateSet(DatePicker view, int year, int month, int day) {
                                date = day + "/" + (month + 1) + "/" + year;
                                btnDate.setText(date);
                            }
                        }, cal.get(Calendar.YEAR), cal.get(Calendar.MONTH), cal.get(Calendar.DAY_OF_MONTH));
                dialog.getDatePicker().setMinDate(System.currentTimeMillis() - 1000);
                dialog.show();
            }
        });

        btnTime.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                new TimePickerDialog(BookingActivity.this,
                        new TimePickerDialog.OnTimeSetListener() {
                            @Override
                            public void onTimeSet(TimePicker view, int hour, int minute) {
                                time = String.format("%02d:%02d", hour, minute);
                                btnTime.setText(time);
                            }
                        }, 9, 0, true).show();
            }
        });

        btnBook.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String name = etClientName.getText().toString().trim();
                String type = spShootType.getSelectedItem().toString();

                if (name.isEmpty()) {
                    Toast.makeText(BookingActivity.this, "Please enter your name", Toast.LENGTH_SHORT).show();
                    return;
                }
                if (date.isEmpty() || time.isEmpty()) {
                    Toast.makeText(BookingActivity.this, "Please select date and time", Toast.LENGTH_SHORT).show();
                    return;
                }

                String addOns = "";
                if (cbEditing.isChecked()) {
                    addOns = addOns + "Photo editing ";
                }
                if (cbAlbum.isChecked()) {
                    addOns = addOns + "Printed album";
                }
                if (addOns.isEmpty()) {
                    addOns = "None";
                }
                addOns = addOns.trim();

                String userId = FirebaseAuth.getInstance().getCurrentUser().getUid();
                String bookingId = dbRef.push().getKey();

                HashMap<String, Object> booking = new HashMap<>();
                booking.put("userId", userId);
                booking.put("name", name);
                booking.put("shootType", type);
                booking.put("addOns", addOns);
                booking.put("hours", hours);
                booking.put("date", date);
                booking.put("time", time);
                booking.put("price", price);
                booking.put("status", "Pending");

                dbRef.child(bookingId).setValue(booking).addOnCompleteListener(new OnCompleteListener<Void>() {
                    @Override
                    public void onComplete(Task<Void> task) {
                        if (task.isSuccessful()) {
                            Toast.makeText(BookingActivity.this, "Booking sent! Waiting for admin", Toast.LENGTH_SHORT).show();
                            etClientName.setText("");
                            date = "";
                            time = "";
                            btnDate.setText("Select date");
                            btnTime.setText("Select time");
                        } else {
                            Toast.makeText(BookingActivity.this, "Failed: " + task.getException().getMessage(), Toast.LENGTH_LONG).show();
                        }
                    }
                });
            }
        });

        btnMyBookings.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(BookingActivity.this, MyBookingsActivity.class);
                startActivity(intent);
            }
        });

        updatePrice();
    }

    private void updatePrice() {
        String type = spShootType.getSelectedItem().toString();
        int rate = 100;
        if (type.equals("Wedding")) {
            rate = 500;
        } else if (type.equals("Graduation")) {
            rate = 150;
        } else if (type.equals("Portrait")) {
            rate = 100;
        } else if (type.equals("Event")) {
            rate = 300;
        } else if (type.equals("Product")) {
            rate = 200;
        }

        int total = rate * hours;
        if (cbEditing.isChecked()) {
            total = total + 50;
        }
        if (cbAlbum.isChecked()) {
            total = total + 80;
        }

        price = total;
        tvPrice.setText("Total: $" + total);
    }
}