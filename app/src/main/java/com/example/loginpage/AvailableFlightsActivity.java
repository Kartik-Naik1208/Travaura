package com.example.loginpage;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;

public class AvailableFlightsActivity extends AppCompatActivity {

    private RecyclerView flightsRecyclerView;
    private TextView routeText, dateText, passengerText;
    private Button backButton;
    private List<Flight> flightsList;
    private FlightsAdapter flightsAdapter;
    private FlightBookingDatabase database;
    private String departureDate, classType, passengers;
    private FirebaseAuth mAuth;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_available_flights);

        // Initialize Firebase Auth and database
        mAuth = FirebaseAuth.getInstance();
        database = new FlightBookingDatabase(this);

        // Initialize views
        flightsRecyclerView = findViewById(R.id.flightsRecyclerView);
        routeText = findViewById(R.id.routeText);
        dateText = findViewById(R.id.dateText);
        passengerText = findViewById(R.id.passengerText);
        backButton = findViewById(R.id.backButton);

        // Get data from intent
        Intent intent = getIntent();
        String from = intent.getStringExtra("from");
        String to = intent.getStringExtra("to");
        departureDate = intent.getStringExtra("departureDate");
        classType = intent.getStringExtra("class");
        passengers = intent.getStringExtra("passengers");

        // Set search summary
        routeText.setText(from + " → " + to);
        dateText.setText("Date: " + departureDate);
        passengerText.setText("Passengers: " + passengers);

        // Setup back button
        backButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });

        // Generate random flights
        generateRandomFlights(from, to, classType);

        // Setup RecyclerView
        flightsRecyclerView.setLayoutManager(new LinearLayoutManager(this));
        flightsAdapter = new FlightsAdapter(flightsList);
        flightsRecyclerView.setAdapter(flightsAdapter);
    }

    private void generateRandomFlights(String from, String to, String classType) {
        flightsList = new ArrayList<>();
        Random random = new Random();

        String[] airlines = {"Air India", "IndiGo", "SpiceJet", "Vistara", "GoAir", "AirAsia India"};
        String[] flightCodes = {"AI", "6E", "SG", "UK", "G8", "I5"};

        // Generate 6-10 random flights
        int numFlights = random.nextInt(5) + 6; // 6 to 10 flights

        for (int i = 0; i < numFlights; i++) {
            String airline = airlines[random.nextInt(airlines.length)];
            String flightCode = flightCodes[random.nextInt(flightCodes.length)];
            String flightNumber = flightCode + "-" + (100 + random.nextInt(900));

            // Generate random departure time (6 AM to 10 PM)
            int departureHour = 6 + random.nextInt(16);
            int departureMinute = random.nextInt(4) * 15; // 0, 15, 30, 45
            String departureTime = String.format("%02d:%02d", departureHour, departureMinute);

            // Generate random duration (1h to 4h)
            int durationHours = 1 + random.nextInt(4);
            int durationMinutes = random.nextInt(4) * 15;
            String duration = durationHours + "h " + durationMinutes + "m";

            // Calculate arrival time
            int arrivalHour = (departureHour + durationHours) % 24;
            int arrivalMinute = (departureMinute + durationMinutes) % 60;
            if (departureMinute + durationMinutes >= 60) {
                arrivalHour = (arrivalHour + 1) % 24;
            }
            String arrivalTime = String.format("%02d:%02d", arrivalHour, arrivalMinute);

            // Generate random price based on class
            int basePrice = 0;
            switch (classType) {
                case "Economy":
                    basePrice = 2000 + random.nextInt(8000);
                    break;
                case "Business":
                    basePrice = 8000 + random.nextInt(15000);
                    break;
                case "First Class":
                    basePrice = 15000 + random.nextInt(25000);
                    break;
            }

            Flight flight = new Flight(
                airline,
                flightNumber,
                departureTime,
                arrivalTime,
                duration,
                from,
                to,
                classType,
                basePrice
            );

            flightsList.add(flight);
        }
    }

    // Flight data class
    public static class Flight {
        String airlineName;
        String flightNumber;
        String departureTime;
        String arrivalTime;
        String duration;
        String departureCity;
        String arrivalCity;
        String classType;
        int price;

        public Flight(String airlineName, String flightNumber, String departureTime, 
                     String arrivalTime, String duration, String departureCity, 
                     String arrivalCity, String classType, int price) {
            this.airlineName = airlineName;
            this.flightNumber = flightNumber;
            this.departureTime = departureTime;
            this.arrivalTime = arrivalTime;
            this.duration = duration;
            this.departureCity = departureCity;
            this.arrivalCity = arrivalCity;
            this.classType = classType;
            this.price = price;
        }
    }

    // RecyclerView Adapter
    private class FlightsAdapter extends RecyclerView.Adapter<FlightsAdapter.FlightViewHolder> {
        private List<Flight> flights;

        public FlightsAdapter(List<Flight> flights) {
            this.flights = flights;
        }

        @NonNull
        @Override
        public FlightViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            View view = LayoutInflater.from(parent.getContext())
                    .inflate(R.layout.item_flight, parent, false);
            return new FlightViewHolder(view);
        }

        @Override
        public void onBindViewHolder(@NonNull FlightViewHolder holder, int position) {
            Flight flight = flights.get(position);
            
            holder.airlineName.setText(flight.airlineName);
            holder.flightNumber.setText("Flight: " + flight.flightNumber);
            holder.departureTime.setText(flight.departureTime);
            holder.arrivalTime.setText(flight.arrivalTime);
            holder.departureCity.setText(flight.departureCity);
            holder.arrivalCity.setText(flight.arrivalCity);
            holder.flightDuration.setText(flight.duration);
            holder.classType.setText(flight.classType);
            holder.flightPrice.setText("₹" + flight.price);

            holder.bookFlightButton.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    // Get current user ID
                    FirebaseUser currentUser = mAuth.getCurrentUser();
                    if (currentUser == null) {
                        Toast.makeText(AvailableFlightsActivity.this, "Please login to book flights", Toast.LENGTH_SHORT).show();
                        return;
                    }

                    String userId = currentUser.getUid();

                    // Save booking to database with user ID
                    FlightBooking booking = new FlightBooking(
                        userId,
                        flight.airlineName,
                        flight.flightNumber,
                        flight.departureTime,
                        flight.arrivalTime,
                        flight.duration,
                        flight.departureCity,
                        flight.arrivalCity,
                        flight.classType,
                        flight.price,
                        Integer.parseInt(passengers),
                        departureDate
                    );

                    // Save to local database
                    long bookingId = database.addFlightBooking(booking);

                    // Save to Firestore
                    FirebaseFirestore db = FirebaseFirestore.getInstance();
                    Map<String, Object> bookingMap = new HashMap<>();
                    bookingMap.put("userId", booking.getUserId());
                    bookingMap.put("airlineName", booking.getAirlineName());
                    bookingMap.put("flightNumber", booking.getFlightNumber());
                    bookingMap.put("departureTime", booking.getDepartureTime());
                    bookingMap.put("arrivalTime", booking.getArrivalTime());
                    bookingMap.put("duration", booking.getDuration());
                    bookingMap.put("fromCity", booking.getFromCity());
                    bookingMap.put("toCity", booking.getToCity());
                    bookingMap.put("classType", booking.getClassType());
                    bookingMap.put("price", booking.getPrice());
                    bookingMap.put("passengers", booking.getPassengers());
                    bookingMap.put("departureDate", booking.getDepartureDate());
                    bookingMap.put("bookingDate", booking.getBookingDate());
                    bookingMap.put("bookingStatus", booking.getBookingStatus());
                    db.collection("flight_bookings")
                        .add(bookingMap)
                        .addOnSuccessListener(documentReference -> {
                            // Optionally handle success
                        })
                        .addOnFailureListener(e -> {
                            // Optionally handle error
                        });

                    if (bookingId != -1) {
                        Toast.makeText(AvailableFlightsActivity.this, 
                            "Flight booked successfully! Booking ID: " + bookingId, 
                            Toast.LENGTH_LONG).show();
                        
                        // Navigate back to homepage
                        Intent intent = new Intent(AvailableFlightsActivity.this, Homepage.class);
                        intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
                        startActivity(intent);
                        finish();
                    } else {
                        Toast.makeText(AvailableFlightsActivity.this, 
                            "Failed to book flight. Please try again.", 
                            Toast.LENGTH_SHORT).show();
                    }
                }
            });
        }

        @Override
        public int getItemCount() {
            return flights.size();
        }

        class FlightViewHolder extends RecyclerView.ViewHolder {
            TextView airlineName, flightNumber, departureTime, arrivalTime;
            TextView departureCity, arrivalCity, flightDuration, classType, flightPrice;
            Button bookFlightButton;

            public FlightViewHolder(@NonNull View itemView) {
                super(itemView);
                airlineName = itemView.findViewById(R.id.airlineName);
                flightNumber = itemView.findViewById(R.id.flightNumber);
                departureTime = itemView.findViewById(R.id.departureTime);
                arrivalTime = itemView.findViewById(R.id.arrivalTime);
                departureCity = itemView.findViewById(R.id.departureCity);
                arrivalCity = itemView.findViewById(R.id.arrivalCity);
                flightDuration = itemView.findViewById(R.id.flightDuration);
                classType = itemView.findViewById(R.id.classType);
                flightPrice = itemView.findViewById(R.id.flightPrice);
                bookFlightButton = itemView.findViewById(R.id.bookFlightButton);
            }
        }
    }
} 