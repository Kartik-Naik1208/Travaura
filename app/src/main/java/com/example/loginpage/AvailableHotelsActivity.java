package com.example.loginpage;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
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

public class AvailableHotelsActivity extends AppCompatActivity {

    private RecyclerView recyclerView;
    private HotelAdapter adapter;
    private List<Hotel> hotelList;
    private String location, checkInDate, checkOutDate, roomType, guests;
    private HotelBookingDatabase hotelBookingDatabase;
    private FirebaseAuth mAuth;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_available_hotels);

        // Initialize Firebase Auth and database
        mAuth = FirebaseAuth.getInstance();
        hotelBookingDatabase = new HotelBookingDatabase(this);

        // Get data from intent
        Intent intent = getIntent();
        location = intent.getStringExtra("location");
        checkInDate = intent.getStringExtra("checkInDate");
        checkOutDate = intent.getStringExtra("checkOutDate");
        roomType = intent.getStringExtra("roomType");
        guests = intent.getStringExtra("guests");

        // Initialize views
        recyclerView = findViewById(R.id.recyclerView);
        Button backButton = findViewById(R.id.backButton);
        TextView titleText = findViewById(R.id.titleText);

        // Set title
        titleText.setText("Available Hotels in " + location);

        // Back button
        backButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });

        // Setup RecyclerView
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        hotelList = generateRandomHotels();
        adapter = new HotelAdapter(hotelList);
        recyclerView.setAdapter(adapter);
    }

    private List<Hotel> generateRandomHotels() {
        List<Hotel> hotels = new ArrayList<>();
        String[] hotelNames = {
            "Grand Plaza Hotel", "Royal Palace Resort", "Comfort Inn", "Luxury Suites",
            "Business Center Hotel", "Seaside Resort", "Mountain View Lodge", "City Center Hotel",
            "Garden Paradise Resort", "Executive Hotel", "Holiday Inn Express", "Marriott Hotel"
        };
        
        String[] ratings = {"4.2", "4.5", "4.0", "4.8", "4.3", "4.6", "4.1", "4.7", "4.4", "4.9", "4.0", "4.5"};
        
        Random random = new Random();
        
        for (int i = 0; i < 8; i++) {
            String name = hotelNames[random.nextInt(hotelNames.length)];
            String rating = ratings[random.nextInt(ratings.length)];
            // Generate price in Indian Rupees (₹) - range from ₹2000 to ₹15000 per night
            int price = 2000 + random.nextInt(13000); // Price between ₹2000-₹15000
            
            hotels.add(new Hotel(name, rating, "₹" + price + "/night", roomType, guests));
        }
        
        return hotels;
    }

    // Hotel data class
    public static class Hotel {
        private String name, rating, price, roomType, guests;

        public Hotel(String name, String rating, String price, String roomType, String guests) {
            this.name = name;
            this.rating = rating;
            this.price = price;
            this.roomType = roomType;
            this.guests = guests;
        }

        public String getName() { return name; }
        public String getRating() { return rating; }
        public String getPrice() { return price; }
        public String getRoomType() { return roomType; }
        public String getGuests() { return guests; }
    }

    // Hotel Adapter
    private class HotelAdapter extends RecyclerView.Adapter<HotelAdapter.HotelViewHolder> {
        private List<Hotel> hotels;

        public HotelAdapter(List<Hotel> hotels) {
            this.hotels = hotels;
        }

        @NonNull
        @Override
        public HotelViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_hotel, parent, false);
            return new HotelViewHolder(view);
        }

        @Override
        public void onBindViewHolder(@NonNull HotelViewHolder holder, int position) {
            Hotel hotel = hotels.get(position);
            holder.hotelNameText.setText(hotel.getName());
            holder.ratingText.setText("★ " + hotel.getRating());
            holder.priceText.setText(hotel.getPrice());
            holder.roomTypeText.setText(hotel.getRoomType());
            holder.guestsText.setText(hotel.getGuests());

            holder.bookButton.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    // Save hotel booking to database
                    saveHotelBooking(hotel);
                    Toast.makeText(AvailableHotelsActivity.this, 
                        "Hotel booked successfully!", Toast.LENGTH_SHORT).show();
                    finish();
                }
            });
        }

        @Override
        public int getItemCount() {
            return hotels.size();
        }

        class HotelViewHolder extends RecyclerView.ViewHolder {
            TextView hotelNameText, ratingText, priceText, roomTypeText, guestsText;
            Button bookButton;

            public HotelViewHolder(@NonNull View itemView) {
                super(itemView);
                hotelNameText = itemView.findViewById(R.id.hotelNameText);
                ratingText = itemView.findViewById(R.id.ratingText);
                priceText = itemView.findViewById(R.id.priceText);
                roomTypeText = itemView.findViewById(R.id.roomTypeText);
                guestsText = itemView.findViewById(R.id.guestsText);
                bookButton = itemView.findViewById(R.id.bookButton);
            }
        }
    }

    private void saveHotelBooking(Hotel hotel) {
        // Get current user ID
        FirebaseUser currentUser = mAuth.getCurrentUser();
        if (currentUser == null) {
            Toast.makeText(this, "Please login to book hotels", Toast.LENGTH_SHORT).show();
            return;
        }

        String userId = currentUser.getUid();

        // Create a new HotelBooking object with all the details including user ID
        HotelBooking booking = new HotelBooking(
            userId,
            hotel.getName(),
            location,
            checkInDate,
            checkOutDate,
            hotel.getRoomType(),
            hotel.getGuests(),
            hotel.getRating(),
            hotel.getPrice()
        );
        
        // Save to local database
        long bookingId = hotelBookingDatabase.addHotelBooking(booking);

        // Save to Firestore
        FirebaseFirestore db = FirebaseFirestore.getInstance();
        Map<String, Object> bookingMap = new HashMap<>();
        bookingMap.put("userId", booking.getUserId());
        bookingMap.put("hotelName", booking.getHotelName());
        bookingMap.put("location", booking.getLocation());
        bookingMap.put("checkInDate", booking.getCheckInDate());
        bookingMap.put("checkOutDate", booking.getCheckOutDate());
        bookingMap.put("roomType", booking.getRoomType());
        bookingMap.put("guests", booking.getGuests());
        bookingMap.put("rating", booking.getRating());
        bookingMap.put("price", booking.getPrice());
        bookingMap.put("bookingDate", booking.getBookingDate());
        bookingMap.put("bookingStatus", booking.getBookingStatus());
        db.collection("hotel_bookings")
            .add(bookingMap)
            .addOnSuccessListener(documentReference -> {
                // Optionally handle success
            })
            .addOnFailureListener(e -> {
                // Optionally handle error
            });

        if (bookingId != -1) {
            Toast.makeText(this, "Hotel booking saved successfully!", Toast.LENGTH_SHORT).show();
        } else {
            Toast.makeText(this, "Failed to save hotel booking!", Toast.LENGTH_SHORT).show();
        }
    }
} 