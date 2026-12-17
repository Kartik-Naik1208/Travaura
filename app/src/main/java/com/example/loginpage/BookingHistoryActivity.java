package com.example.loginpage;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;
import com.google.firebase.firestore.QuerySnapshot;

import java.util.ArrayList;
import java.util.List;

public class BookingHistoryActivity extends AppCompatActivity {

    private RecyclerView bookingHistoryRecyclerView;
    private Button backButton;
    private FlightBookingDatabase flightBookingDatabase;
    private HotelBookingDatabase hotelBookingDatabase;
    private List<BookingItem> allBookings;
    private BookingHistoryAdapter bookingAdapter;
    private FirebaseAuth mAuth;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_booking_history);

        // Initialize Firebase Auth and databases
        mAuth = FirebaseAuth.getInstance();
        flightBookingDatabase = new FlightBookingDatabase(this);
        hotelBookingDatabase = new HotelBookingDatabase(this);

        // Initialize views
        bookingHistoryRecyclerView = findViewById(R.id.bookingHistoryRecyclerView);
        backButton = findViewById(R.id.backButton);

        // Setup back button
        backButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });

        // Setup booking history
        setupBookingHistory();
    }

    private void setupBookingHistory() {
        // Get current user
        FirebaseUser currentUser = mAuth.getCurrentUser();
        if (currentUser == null) {
            Toast.makeText(this, "Please login to view booking history", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        String userId = currentUser.getUid();
        allBookings = new ArrayList<>();
        
        // Add flight bookings for current user
        List<FlightBooking> flightBookings = flightBookingDatabase.getFlightBookingsByUserId(userId);
        for (FlightBooking booking : flightBookings) {
            allBookings.add(new BookingItem(booking, null, null));
        }
        
        // Add hotel bookings for current user
        List<HotelBooking> hotelBookings = hotelBookingDatabase.getHotelBookingsByUserId(userId);
        for (HotelBooking booking : hotelBookings) {
            allBookings.add(new BookingItem(null, booking, null));
        }

        // Fetch tour bookings from Firestore
        FirebaseFirestore db = FirebaseFirestore.getInstance();
        db.collection("tour_bookings")
            .whereEqualTo("userId", userId)
            .get()
            .addOnCompleteListener(task -> {
                if (task.isSuccessful()) {
                    for (QueryDocumentSnapshot document : task.getResult()) {
                        TourBooking tour = new TourBooking(
                            document.getString("tourTitle"),
                            document.getString("tourDescription"),
                            document.getString("tourPrice"),
                            document.getString("tourDays"),
                            document.getString("bookingDate"),
                            document.getString("bookingStatus")
                        );
                        allBookings.add(new BookingItem(null, null, tour));
                    }
                    // Sort by booking date (most recent first)
                    allBookings.sort((a, b) -> {
                        String dateA = a.getBookingDate();
                        String dateB = b.getBookingDate();
                        return dateB.compareTo(dateA);
                    });
                    bookingAdapter = new BookingHistoryAdapter(this, allBookings);
                    bookingHistoryRecyclerView.setLayoutManager(new LinearLayoutManager(this));
                    bookingHistoryRecyclerView.setAdapter(bookingAdapter);
                } else {
                    Toast.makeText(this, "Failed to load tour bookings.", Toast.LENGTH_SHORT).show();
                }
            });
    }

    // Add TourBooking class
    public static class TourBooking {
        private String tourTitle, tourDescription, tourPrice, tourDays, bookingDate, bookingStatus;
        public TourBooking(String tourTitle, String tourDescription, String tourPrice, String tourDays, String bookingDate, String bookingStatus) {
            this.tourTitle = tourTitle;
            this.tourDescription = tourDescription;
            this.tourPrice = tourPrice;
            this.tourDays = tourDays;
            this.bookingDate = bookingDate;
            this.bookingStatus = bookingStatus;
        }
        public String getTourTitle() { return tourTitle; }
        public String getTourDescription() { return tourDescription; }
        public String getTourPrice() { return tourPrice; }
        public String getTourDays() { return tourDays; }
        public String getBookingDate() { return bookingDate; }
        public String getBookingStatus() { return bookingStatus; }
    }

    // Update BookingItem to support tour bookings
    public static class BookingItem {
        private FlightBooking flightBooking;
        private HotelBooking hotelBooking;
        private TourBooking tourBooking;
        public BookingItem(FlightBooking flightBooking, HotelBooking hotelBooking, TourBooking tourBooking) {
            this.flightBooking = flightBooking;
            this.hotelBooking = hotelBooking;
            this.tourBooking = tourBooking;
        }
        public boolean isFlight() { return flightBooking != null; }
        public boolean isHotel() { return hotelBooking != null; }
        public boolean isTour() { return tourBooking != null; }
        public FlightBooking getFlightBooking() { return flightBooking; }
        public HotelBooking getHotelBooking() { return hotelBooking; }
        public TourBooking getTourBooking() { return tourBooking; }
        public String getBookingDate() {
            if (isFlight()) return flightBooking.getBookingDate();
            if (isHotel()) return hotelBooking.getBookingDate();
            if (isTour()) return tourBooking.getBookingDate();
            return "";
        }
    }

    // Update BookingHistoryAdapter to display tour bookings
    private class BookingHistoryAdapter extends RecyclerView.Adapter<BookingHistoryAdapter.BookingViewHolder> {
        private List<BookingItem> bookings;
        private BookingHistoryActivity context;
        public BookingHistoryAdapter(BookingHistoryActivity context, List<BookingItem> bookings) {
            this.context = context;
            this.bookings = bookings;
        }
        @NonNull
        @Override
        public BookingViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            View view = LayoutInflater.from(parent.getContext())
                    .inflate(R.layout.item_booking_history, parent, false);
            return new BookingViewHolder(view);
        }
        @Override
        public void onBindViewHolder(@NonNull BookingViewHolder holder, int position) {
            BookingItem bookingItem = bookings.get(position);
            if (bookingItem.isFlight()) {
                // Display flight booking
                FlightBooking booking = bookingItem.getFlightBooking();
                holder.bookingType.setText("✈️ FLIGHT");
                holder.airlineName.setText(booking.getAirlineName());
                holder.flightNumber.setText("Flight: " + booking.getFlightNumber());
                holder.departureTime.setText(booking.getDepartureTime());
                holder.arrivalTime.setText(booking.getArrivalTime());
                holder.fromCity.setText(booking.getFromCity());
                holder.toCity.setText(booking.getToCity());
                holder.duration.setText(booking.getDuration());
                holder.classType.setText(booking.getClassType());
                holder.departureDate.setText("Date: " + booking.getDepartureDate());
                holder.passengers.setText(booking.getPassengers() + " Passengers");
                holder.price.setText("₹" + booking.getPrice());
                holder.bookingStatus.setText(booking.getBookingStatus());
            } else if (bookingItem.isHotel()) {
                // Display hotel booking
                HotelBooking booking = bookingItem.getHotelBooking();
                holder.bookingType.setText("🏨 HOTEL");
                holder.airlineName.setText(booking.getHotelName());
                holder.flightNumber.setText("Location: " + booking.getLocation());
                holder.departureTime.setText("Check-in: " + booking.getCheckInDate());
                holder.arrivalTime.setText("Check-out: " + booking.getCheckOutDate());
                holder.fromCity.setText("Room Type: " + booking.getRoomType());
                holder.toCity.setText("Guests: " + booking.getGuests());
                holder.duration.setText("Rating: ★ " + booking.getRating());
                holder.classType.setText("Booking Date: " + booking.getBookingDate());
                holder.departureDate.setText("Check-in: " + booking.getCheckInDate());
                holder.passengers.setText("Check-out: " + booking.getCheckOutDate());
                holder.price.setText(booking.getPrice());
                holder.bookingStatus.setText(booking.getBookingStatus());
            } else if (bookingItem.isTour()) {
                // Display tour booking
                TourBooking booking = bookingItem.getTourBooking();
                holder.bookingType.setText("🌏 TOUR");
                holder.airlineName.setText(booking.getTourTitle());
                holder.flightNumber.setText(booking.getTourDescription());
                holder.departureTime.setText(booking.getTourDays());
                holder.arrivalTime.setText("");
                holder.fromCity.setText("");
                holder.toCity.setText("");
                holder.duration.setText("");
                holder.classType.setText("");
                holder.departureDate.setText("");
                holder.passengers.setText("");
                holder.price.setText(booking.getTourPrice());
                holder.bookingStatus.setText(booking.getBookingStatus());
            }
            // Set status color based on booking status
            String status = bookingItem.isFlight() ? 
                bookingItem.getFlightBooking().getBookingStatus() : 
                bookingItem.isHotel() ? bookingItem.getHotelBooking().getBookingStatus() : 
                bookingItem.isTour() ? bookingItem.getTourBooking().getBookingStatus() : "";
            if ("Confirmed".equals(status)) {
                holder.bookingStatus.setBackgroundResource(android.R.color.holo_green_light);
                holder.bookingStatus.setTextColor(context.getResources().getColor(android.R.color.white));
            } else if ("Cancelled".equals(status)) {
                holder.bookingStatus.setBackgroundResource(android.R.color.holo_red_light);
                holder.bookingStatus.setTextColor(context.getResources().getColor(android.R.color.white));
            }
            holder.cancelButton.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    if (bookingItem.isFlight()) {
                        showCancelFlightBookingDialog(bookingItem.getFlightBooking());
                    } else if (bookingItem.isHotel()) {
                        showCancelHotelBookingDialog(bookingItem.getHotelBooking());
                    } else {
                        Toast.makeText(context, "Tour bookings cannot be cancelled.", Toast.LENGTH_SHORT).show();
                    }
                }
            });
        }
        @Override
        public int getItemCount() {
            return bookings.size();
        }
        class BookingViewHolder extends RecyclerView.ViewHolder {
            TextView bookingType, airlineName, flightNumber, departureTime, arrivalTime;
            TextView fromCity, toCity, duration, classType, departureDate, passengers, price, bookingStatus;
            Button cancelButton;
            public BookingViewHolder(@NonNull View itemView) {
                super(itemView);
                bookingType = itemView.findViewById(R.id.bookingType);
                airlineName = itemView.findViewById(R.id.airlineName);
                flightNumber = itemView.findViewById(R.id.flightNumber);
                departureTime = itemView.findViewById(R.id.departureTime);
                arrivalTime = itemView.findViewById(R.id.arrivalTime);
                fromCity = itemView.findViewById(R.id.fromCity);
                toCity = itemView.findViewById(R.id.toCity);
                duration = itemView.findViewById(R.id.duration);
                classType = itemView.findViewById(R.id.classType);
                departureDate = itemView.findViewById(R.id.departureDate);
                passengers = itemView.findViewById(R.id.passengers);
                price = itemView.findViewById(R.id.price);
                bookingStatus = itemView.findViewById(R.id.bookingStatus);
                cancelButton = itemView.findViewById(R.id.cancelButton);
            }
        }
    }

    private void showCancelFlightBookingDialog(FlightBooking booking) {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Cancel Flight Booking");
        builder.setMessage("Are you sure you want to cancel this flight booking?");
        builder.setPositiveButton("Yes", (dialog, which) -> {
            flightBookingDatabase.updateBookingStatus(booking.getId(), "Cancelled");
            Toast.makeText(this, "Flight booking cancelled successfully", Toast.LENGTH_SHORT).show();
            // Refresh the booking history
            setupBookingHistory();
        });
        builder.setNegativeButton("No", (dialog, which) -> dialog.dismiss());
        builder.show();
    }

    private void showCancelHotelBookingDialog(HotelBooking booking) {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Cancel Hotel Booking");
        builder.setMessage("Are you sure you want to cancel this hotel booking?");
        builder.setPositiveButton("Yes", (dialog, which) -> {
            hotelBookingDatabase.updateBookingStatus(booking.getId(), "Cancelled");
            Toast.makeText(this, "Hotel booking cancelled successfully", Toast.LENGTH_SHORT).show();
            // Refresh the booking history
            setupBookingHistory();
        });
        builder.setNegativeButton("No", (dialog, which) -> dialog.dismiss());
        builder.show();
    }
} 