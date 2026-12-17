package com.example.loginpage;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;

public class Aboutus extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        
        try {
            setContentView(R.layout.activity_aboutus);
            initializeViews();
        } catch (Exception e) {
            Toast.makeText(this, "Error loading About Us page: " + e.getMessage(), Toast.LENGTH_LONG).show();
            e.printStackTrace();
            finish(); // Close the activity if there's an error
        }
    }

    private void initializeViews() {
        // Back button functionality
        Button backButton = findViewById(R.id.backButton);
        if (backButton != null) {
            backButton.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    finish(); // Go back to previous activity
                }
            });
        } else {
            Toast.makeText(this, "Back button not found", Toast.LENGTH_SHORT).show();
        }

        // Facebook social media link
        CardView facebookCard = findViewById(R.id.facebookCard);
        if (facebookCard != null) {
            facebookCard.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    openFacebook();
                }
            });
        } else {
            Toast.makeText(this, "Facebook card not found", Toast.LENGTH_SHORT).show();
        }

        // Instagram social media link
        CardView instagramCard = findViewById(R.id.instagramCard);
        if (instagramCard != null) {
            instagramCard.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    openInstagram();
                }
            });
        } else {
            Toast.makeText(this, "Instagram card not found", Toast.LENGTH_SHORT).show();
        }

        // Twitter social media link
        CardView twitterCard = findViewById(R.id.twitterCard);
        if (twitterCard != null) {
            twitterCard.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    openTwitter();
                }
            });
        } else {
            Toast.makeText(this, "Twitter card not found", Toast.LENGTH_SHORT).show();
        }
    }

    private void openFacebook() {
        try {
            // Try to open Facebook app first
            Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse("fb://page/TRAVAURA"));
            startActivity(intent);
        } catch (Exception e) {
            // If Facebook app is not installed, open in browser
            try {
                Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse("https://www.facebook.com/TRAVAURA"));
                startActivity(intent);
            } catch (Exception ex) {
                Toast.makeText(this, "Unable to open Facebook", Toast.LENGTH_SHORT).show();
            }
        }
    }

    private void openInstagram() {
        try {
            // Try to open Instagram app first
            Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse("http://instagram.com/_u/travaura"));
            intent.setPackage("com.instagram.android");
            startActivity(intent);
        } catch (Exception e) {
            // If Instagram app is not installed, open in browser
            try {
                Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse("https://www.instagram.com/travaura"));
                startActivity(intent);
            } catch (Exception ex) {
                Toast.makeText(this, "Unable to open Instagram", Toast.LENGTH_SHORT).show();
            }
        }
    }

    private void openTwitter() {
        try {
            // Try to open Twitter app first
            Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse("twitter://user?screen_name=TRAVAURA"));
            startActivity(intent);
        } catch (Exception e) {
            // If Twitter app is not installed, open in browser
            try {
                Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse("https://twitter.com/TRAVAURA"));
                startActivity(intent);
            } catch (Exception ex) {
                Toast.makeText(this, "Unable to open Twitter", Toast.LENGTH_SHORT).show();
            }
        }
    }
}