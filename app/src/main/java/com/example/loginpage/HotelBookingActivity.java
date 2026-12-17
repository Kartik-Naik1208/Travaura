package com.example.loginpage;

import android.app.DatePickerDialog;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Locale;

public class HotelBookingActivity extends AppCompatActivity {

    private EditText locationEditText, checkInDateEditText, checkOutDateEditText;
    private Spinner roomTypeSpinner, guestsSpinner;
    private Button nextButton, backButton;
    private Calendar calendar;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_hotel_booking);

        // Initialize views
        locationEditText = findViewById(R.id.locationEditText);
        checkInDateEditText = findViewById(R.id.checkInDateEditText);
        checkOutDateEditText = findViewById(R.id.checkOutDateEditText);
        roomTypeSpinner = findViewById(R.id.roomTypeSpinner);
        guestsSpinner = findViewById(R.id.guestsSpinner);
        nextButton = findViewById(R.id.nextButton);
        backButton = findViewById(R.id.backButton);

        calendar = Calendar.getInstance();

        // Set up spinners with custom adapters
        setupSpinners();

        // Set up date pickers
        setupDatePicker(checkInDateEditText, "Check-in Date");
        setupDatePicker(checkOutDateEditText, "Check-out Date");

        // Back button
        backButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });

        // Next button
        nextButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (validateInputs()) {
                    // Navigate to available hotels
                    Intent intent = new Intent(HotelBookingActivity.this, AvailableHotelsActivity.class);
                    intent.putExtra("location", locationEditText.getText().toString());
                    intent.putExtra("checkInDate", checkInDateEditText.getText().toString());
                    intent.putExtra("checkOutDate", checkOutDateEditText.getText().toString());
                    intent.putExtra("roomType", roomTypeSpinner.getSelectedItem().toString());
                    intent.putExtra("guests", guestsSpinner.getSelectedItem().toString());
                    startActivity(intent);
                }
            }
        });
    }

    private void setupDatePicker(final EditText editText, final String title) {
        editText.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                DatePickerDialog datePickerDialog = new DatePickerDialog(
                    HotelBookingActivity.this,
                    (view, year, month, dayOfMonth) -> {
                        calendar.set(Calendar.YEAR, year);
                        calendar.set(Calendar.MONTH, month);
                        calendar.set(Calendar.DAY_OF_MONTH, dayOfMonth);
                        
                        SimpleDateFormat dateFormat = new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault());
                        editText.setText(dateFormat.format(calendar.getTime()));
                    },
                    calendar.get(Calendar.YEAR),
                    calendar.get(Calendar.MONTH),
                    calendar.get(Calendar.DAY_OF_MONTH)
                );
                datePickerDialog.setTitle(title);
                datePickerDialog.show();
            }
        });
    }

    private boolean validateInputs() {
        if (locationEditText.getText().toString().trim().isEmpty()) {
            Toast.makeText(this, "Please enter location", Toast.LENGTH_SHORT).show();
            return false;
        }
        if (checkInDateEditText.getText().toString().trim().isEmpty()) {
            Toast.makeText(this, "Please select check-in date", Toast.LENGTH_SHORT).show();
            return false;
        }
        if (checkOutDateEditText.getText().toString().trim().isEmpty()) {
            Toast.makeText(this, "Please select check-out date", Toast.LENGTH_SHORT).show();
            return false;
        }
        return true;
    }

    private void setupSpinners() {
        // Set up room type spinner with custom adapter for black text
        ArrayAdapter<CharSequence> roomTypeAdapter = ArrayAdapter.createFromResource(
            this, R.array.room_types, R.layout.spinner_item);
        roomTypeAdapter.setDropDownViewResource(R.layout.spinner_dropdown_item);
        roomTypeSpinner.setAdapter(roomTypeAdapter);

        // Set up guests spinner with custom adapter for black text
        ArrayAdapter<CharSequence> guestsAdapter = ArrayAdapter.createFromResource(
            this, R.array.guests_numbers, R.layout.spinner_item);
        guestsAdapter.setDropDownViewResource(R.layout.spinner_dropdown_item);
        guestsSpinner.setAdapter(guestsAdapter);
    }
} 