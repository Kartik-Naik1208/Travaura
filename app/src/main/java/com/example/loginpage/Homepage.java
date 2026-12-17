package com.example.loginpage;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;
import android.app.AlertDialog;
import android.view.LayoutInflater;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.HorizontalScrollView;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;
import java.util.HashMap;
import java.util.Map;


public class Homepage extends AppCompatActivity {

    private Button bookNowButton;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_homepage);

        // Initialize views
        bookNowButton = findViewById(R.id.bookNowButton);

        // Add click listeners for navigation
        TextView aboutUsText = findViewById(R.id.textView4);
        TextView helpText = findViewById(R.id.texthelp);
        
        // Logo click listener for profile
        ImageView logoImage = findViewById(R.id.imageView4);
        if (logoImage != null) {
            logoImage.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    Toast.makeText(Homepage.this, "Opening Profile...", Toast.LENGTH_SHORT).show();
                    startActivity(new Intent(Homepage.this, Profile.class));
                }
            });
            logoImage.setClickable(true);
            logoImage.setFocusable(true);
        }

        // About Us click listener
        if (aboutUsText != null) {
            aboutUsText.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    Toast.makeText(Homepage.this, "Opening About Us...", Toast.LENGTH_SHORT).show();
                    startActivity(new Intent(Homepage.this, Aboutus.class));
                }
            });
            aboutUsText.setClickable(true);
            aboutUsText.setFocusable(true);
        } else {
            Toast.makeText(this, "About Us TextView not found!", Toast.LENGTH_SHORT).show();
        }

        // Help click listener
        if (helpText != null) {
            helpText.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    Toast.makeText(Homepage.this, "Opening Help...", Toast.LENGTH_SHORT).show();
                    startActivity(new Intent(Homepage.this, help.class));
                }
            });
            helpText.setClickable(true);
            helpText.setFocusable(true);
        } else {
            Toast.makeText(this, "Help TextView not found!", Toast.LENGTH_SHORT).show();
        }

        // Book Now button
        if (bookNowButton != null) {
            bookNowButton.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    Toast.makeText(Homepage.this, "Special offer applied! Redirecting to booking...", Toast.LENGTH_LONG).show();
                    // Here you can add booking functionality
                }
            });
        }

        // Service cards click listeners
        setupServiceCards();
        setupDestinationCardDialogs();

        // Belghavi images click listeners
        CardView cardYellurFort = findViewById(R.id.cardYellurFort);
        CardView cardSuvarnaSoudha = findViewById(R.id.cardSuvarnaSoudha);
        CardView cardKamalBasti = findViewById(R.id.cardKamalBasti);
        CardView cardGokakFalls = findViewById(R.id.cardGokakFalls);

        if (cardYellurFort != null) {
            cardYellurFort.setOnClickListener(v -> showTourDialog(
                R.drawable.shivaji, // Replace with correct image if needed
                "Yellur Fort",
                "Historic fort with panoramic views near Belagavi.",
                "From ₹500",
                "1 Day"
            ));
        }
        if (cardSuvarnaSoudha != null) {
            cardSuvarnaSoudha.setOnClickListener(v -> showTourDialog(
                R.drawable.suvarna, // Replace with correct image if needed
                "Suvarna Soudha",
                "Iconic legislative building and landmark.",
                "From ₹300",
                "1 Day"
            ));
        }
        if (cardKamalBasti != null) {
            cardKamalBasti.setOnClickListener(v -> showTourDialog(
                R.drawable.kamala, // Replace with correct image if needed
                "Kamal Basti",
                "Ancient Jain temple with unique architecture.",
                "From ₹200",
                "1 Day"
            ));
        }
        if (cardGokakFalls != null) {
            cardGokakFalls.setOnClickListener(v -> showTourDialog(
                R.drawable.gokak, // Replace with correct image if needed
                "Gokak Falls",
                "Spectacular waterfall and scenic spot.",
                "From ₹400",
                "1 Day"
            ));
        }
    }

    private void setupServiceCards() {
        // Find all service cards and add click listeners
        CardView flightsCard = findViewById(R.id.flightsCard);
        CardView hotelsCard = findViewById(R.id.hotelsCard);

        if (flightsCard != null) {
            flightsCard.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    Toast.makeText(Homepage.this, "Opening Flights Booking", Toast.LENGTH_SHORT).show();
                    startActivity(new Intent(Homepage.this, FlightsBookingActivity.class));
                }
            });
        }

        if (hotelsCard != null) {
            hotelsCard.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    Toast.makeText(Homepage.this, "Opening Hotels Booking", Toast.LENGTH_SHORT).show();
                    startActivity(new Intent(Homepage.this, HotelBookingActivity.class));
                }
            });
        }
    }

    private void setupDestinationCardDialogs() {
        // International Destinations
        LinearLayout internationalLayout = findInternationalDestinationsLayout();
        if (internationalLayout != null) {
            String[] intlTitles = {"Australia", "Switzerland", "Maldives", "Mauritius", "Bali", "Dubai"};
            int[] intlImages = {R.drawable.australia, R.drawable.switzerland, R.drawable.maldives, R.drawable.mauritius, R.drawable.bali, R.drawable.dubai};
            String[] intlPrices = {"From ₹49,999", "From ₹64,999", "From ₹74,999", "From ₹54,999", "From ₹44,999", "From ₹59,999"};
            String[] intlDescriptions = {
                "Explore the wonders of Australia! Beaches, cities, and wildlife await.",
                "Experience the beauty of Switzerland's Alps and lakes.",
                "Relax in the tropical paradise of Maldives.",
                "Discover the vibrant culture and beaches of Mauritius.",
                "Enjoy the serene landscapes and culture of Bali.",
                "Visit the dazzling city of Dubai, where modern meets tradition."
            };
            String[] intlDays = {"7 Days", "8 Days", "6 Days", "7 Days", "5 Days", "6 Days"};
            for (int i = 0; i < intlTitles.length; i++) {
                final int index = i;
                View card = internationalLayout.getChildAt(i);
                if (card != null) {
                    card.setOnClickListener(v -> showTourDialog(intlImages[index], intlTitles[index], intlDescriptions[index], intlPrices[index], intlDays[index]));
                }
            }
        }
        // National Destinations
        LinearLayout nationalLayout = findNationalDestinationsLayout();
        if (nationalLayout != null) {
            String[] natTitles = {"Andaman and Nicobar", "Ladakh", "Kashmir", "Munnar", "Shimla", "Kanyakumari"};
            int[] natImages = {R.drawable.andaman, R.drawable.ladakh, R.drawable.kashmir, R.drawable.munnar, R.drawable.shimla, R.drawable.kanyakumari};
            String[] natPrices = {"From ₹24,999", "From ₹29,999", "From ₹21,999", "From ₹16,999", "From ₹15,999", "From ₹18,999"};
            String[] natDescriptions = {
                "Pristine beaches and blue waters in Andaman and Nicobar.",
                "Adventure and breathtaking views in Ladakh.",
                "Heaven on earth: the valleys of Kashmir.",
                "Tea gardens and hills in Munnar.",
                "Cool climate and colonial charm in Shimla.",
                "The southern tip of India: Kanyakumari."
            };
            String[] natDays = {"5 Days", "6 Days", "5 Days", "4 Days", "4 Days", "3 Days"};
            for (int i = 0; i < natTitles.length; i++) {
                final int index = i;
                View card = nationalLayout.getChildAt(i);
                if (card != null) {
                    card.setOnClickListener(v -> showTourDialog(natImages[index], natTitles[index], natDescriptions[index], natPrices[index], natDays[index]));
                }
            }
        }
    }

    private LinearLayout findInternationalDestinationsLayout() {
        // Find the LinearLayout inside the first HorizontalScrollView after the "Internationals" TextView
        ScrollView mainScroll = findViewById(R.id.mainScrollView);
        if (mainScroll == null) return null;
        LinearLayout mainLinear = (LinearLayout) mainScroll.getChildAt(0);
        int childCount = mainLinear.getChildCount();
        for (int i = 0; i < childCount; i++) {
            View v = mainLinear.getChildAt(i);
            if (v instanceof HorizontalScrollView) {
                // Assume first HorizontalScrollView is international
                HorizontalScrollView hsv = (HorizontalScrollView) v;
                if (hsv.getChildCount() > 0 && hsv.getChildAt(0) instanceof LinearLayout) {
                    return (LinearLayout) hsv.getChildAt(0);
                }
            }
        }
        return null;
    }

    private LinearLayout findNationalDestinationsLayout() {
        // Find the LinearLayout inside the second HorizontalScrollView after the "National" TextView
        ScrollView mainScroll = findViewById(R.id.mainScrollView);
        if (mainScroll == null) return null;
        LinearLayout mainLinear = (LinearLayout) mainScroll.getChildAt(0);
        int found = 0;
        int childCount = mainLinear.getChildCount();
        for (int i = 0; i < childCount; i++) {
            View v = mainLinear.getChildAt(i);
            if (v instanceof HorizontalScrollView) {
                found++;
                if (found == 2) { // second HorizontalScrollView
                    HorizontalScrollView hsv = (HorizontalScrollView) v;
                    if (hsv.getChildCount() > 0 && hsv.getChildAt(0) instanceof LinearLayout) {
                        return (LinearLayout) hsv.getChildAt(0);
                    }
                }
            }
        }
        return null;
    }

    private void showTourDialog(int imageRes, String title, String description, String price, String days) {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        LayoutInflater inflater = getLayoutInflater();
        View dialogView = inflater.inflate(R.layout.dialog_tour_info, null);
        ImageView imageView = dialogView.findViewById(R.id.tourImageView);
        TextView titleView = dialogView.findViewById(R.id.tourTitleTextView);
        TextView descView = dialogView.findViewById(R.id.tourDescriptionTextView);
        TextView priceView = dialogView.findViewById(R.id.tourPriceTextView);
        TextView daysView = dialogView.findViewById(R.id.tourDaysTextView);
        Button bookButton = dialogView.findViewById(R.id.bookTourButton);
        imageView.setImageResource(imageRes);
        titleView.setText(title);
        descView.setText(description);
        priceView.setText(price);
        daysView.setText("Duration: " + days);
        bookButton.setOnClickListener(v -> {
            FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
            if (user == null) {
                Toast.makeText(this, "Please login to book.", Toast.LENGTH_SHORT).show();
                return;
            }
            Map<String, Object> bookingMap = new HashMap<>();
            bookingMap.put("userId", user.getUid());
            bookingMap.put("tourTitle", title);
            bookingMap.put("tourDescription", description);
            bookingMap.put("tourPrice", price);
            bookingMap.put("tourDays", days);
            bookingMap.put("bookingDate", new java.text.SimpleDateFormat("dd/MM/yyyy HH:mm").format(new java.util.Date()));
            bookingMap.put("bookingStatus", "Confirmed");
            FirebaseFirestore db = FirebaseFirestore.getInstance();
            db.collection("tour_bookings")
                .add(bookingMap)
                .addOnSuccessListener(documentReference -> {
                    Toast.makeText(this, "Booking done successfully!", Toast.LENGTH_LONG).show();
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(this, "Failed to book tour.", Toast.LENGTH_SHORT).show();
                });
        });
        builder.setView(dialogView);
        builder.setCancelable(true);
        builder.show();
    }
}