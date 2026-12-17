package com.example.loginpage;

import android.app.DatePickerDialog;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Spinner;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Locale;

public class FlightsBookingActivity extends AppCompatActivity {

    private EditText fromInput, toInput, departureDateInput, passengerInput;
    private Spinner classSpinner;
    private Button nextButton;
    private Button backButton;
    private Calendar calendar;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_flights_booking);

        // Initialize views
        fromInput = findViewById(R.id.fromInput);
        toInput = findViewById(R.id.toInput);
        departureDateInput = findViewById(R.id.departureDateInput);
        passengerInput = findViewById(R.id.passengerInput);
        classSpinner = findViewById(R.id.classSpinner);
        nextButton = findViewById(R.id.nextButton);
        backButton = findViewById(R.id.backButton);

        // Initialize calendar
        calendar = Calendar.getInstance();

        // Setup class spinner
        setupClassSpinner();

        // Setup date picker
        setupDatePicker();

        // Setup back button
        backButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });

        // Setup next button
        nextButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (validateInputs()) {
                    // Pass data to available flights activity
                    Intent intent = new Intent(FlightsBookingActivity.this, AvailableFlightsActivity.class);
                    intent.putExtra("from", fromInput.getText().toString().trim());
                    intent.putExtra("to", toInput.getText().toString().trim());
                    intent.putExtra("departureDate", departureDateInput.getText().toString().trim());
                    intent.putExtra("class", classSpinner.getSelectedItem().toString());
                    intent.putExtra("passengers", passengerInput.getText().toString().trim());
                    startActivity(intent);
                }
            }
        });
    }

    private void setupClassSpinner() {
        String[] classes = {"Economy", "Business", "First Class"};
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, R.layout.spinner_item, classes);
        adapter.setDropDownViewResource(R.layout.spinner_dropdown_item);
        classSpinner.setAdapter(adapter);
    }

    private void setupDatePicker() {
        departureDateInput.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                DatePickerDialog datePickerDialog = new DatePickerDialog(
                    FlightsBookingActivity.this,
                    (view, year, month, dayOfMonth) -> {
                        calendar.set(Calendar.YEAR, year);
                        calendar.set(Calendar.MONTH, month);
                        calendar.set(Calendar.DAY_OF_MONTH, dayOfMonth);
                        
                        SimpleDateFormat dateFormat = new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault());
                        departureDateInput.setText(dateFormat.format(calendar.getTime()));
                    },
                    calendar.get(Calendar.YEAR),
                    calendar.get(Calendar.MONTH),
                    calendar.get(Calendar.DAY_OF_MONTH)
                );
                
                // Set minimum date to today
                datePickerDialog.getDatePicker().setMinDate(System.currentTimeMillis());
                datePickerDialog.show();
            }
        });
    }

    private boolean validateInputs() {
        String from = fromInput.getText().toString().trim();
        String to = toInput.getText().toString().trim();
        String departureDate = departureDateInput.getText().toString().trim();
        String passengers = passengerInput.getText().toString().trim();

        if (from.isEmpty()) {
            Toast.makeText(this, "Please enter departure city", Toast.LENGTH_SHORT).show();
            return false;
        }

        if (to.isEmpty()) {
            Toast.makeText(this, "Please enter destination city", Toast.LENGTH_SHORT).show();
            return false;
        }

        if (from.equalsIgnoreCase(to)) {
            Toast.makeText(this, "Departure and destination cannot be the same", Toast.LENGTH_SHORT).show();
            return false;
        }

        if (departureDate.isEmpty()) {
            Toast.makeText(this, "Please select departure date", Toast.LENGTH_SHORT).show();
            return false;
        }

        if (passengers.isEmpty()) {
            Toast.makeText(this, "Please enter number of passengers", Toast.LENGTH_SHORT).show();
            return false;
        }

        try {
            int passengerCount = Integer.parseInt(passengers);
            if (passengerCount <= 0 || passengerCount > 9) {
                Toast.makeText(this, "Number of passengers must be between 1 and 9", Toast.LENGTH_SHORT).show();
                return false;
            }
        } catch (NumberFormatException e) {
            Toast.makeText(this, "Please enter a valid number of passengers", Toast.LENGTH_SHORT).show();
            return false;
        }

        return true;
    }
} 