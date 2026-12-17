package com.example.loginpage;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseAuthInvalidUserException;

public class ForgotPasswordActivity extends AppCompatActivity {

    private static final String TAG = "ForgotPasswordActivity";
    private EditText emailInput;
    private Button resetPasswordButton;
    private Button backButton;
    private TextView backToLoginText;
    private FirebaseAuth mAuth;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_forgot_password);

        // Initialize Firebase Auth
        mAuth = FirebaseAuth.getInstance();

        // Initialize views
        emailInput = findViewById(R.id.emailInput);
        resetPasswordButton = findViewById(R.id.resetPasswordButton);
        backButton = findViewById(R.id.backButton);
        backToLoginText = findViewById(R.id.backToLoginText);

        // Back button click listener
        backButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });

        // Back to login text click listener
        backToLoginText.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(ForgotPasswordActivity.this, MainActivity.class);
                intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
                startActivity(intent);
                finish();
            }
        });

        // Reset password button click listener
        resetPasswordButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                resetPassword();
            }
        });
    }

    private void resetPassword() {
        String email = emailInput.getText().toString().trim();

        // Validate email
        if (TextUtils.isEmpty(email)) {
            Toast.makeText(this, "Please enter your email address", Toast.LENGTH_SHORT).show();
            return;
        }

        if (!android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            Toast.makeText(this, "Please enter a valid email address", Toast.LENGTH_SHORT).show();
            return;
        }

        // Show loading message
        Toast.makeText(this, "Sending reset email...", Toast.LENGTH_SHORT).show();
        Log.d(TAG, "Attempting to send password reset email to: " + email);

        // Send password reset email
        mAuth.sendPasswordResetEmail(email)
                .addOnCompleteListener(new OnCompleteListener<Void>() {
                    @Override
                    public void onComplete(@NonNull Task<Void> task) {
                        if (task.isSuccessful()) {
                            Log.d(TAG, "Password reset email sent successfully");
                            Toast.makeText(ForgotPasswordActivity.this, 
                                "Password reset email sent! Check your inbox and spam folder.", 
                                Toast.LENGTH_LONG).show();
                            
                            // Clear the email input
                            emailInput.setText("");
                            
                            // Show additional instructions
                            showResetInstructions();
                            
                        } else {
                            Log.e(TAG, "Failed to send password reset email", task.getException());
                            String errorMessage = getErrorMessage(task.getException());
                            Toast.makeText(ForgotPasswordActivity.this, 
                                errorMessage, 
                                Toast.LENGTH_LONG).show();
                        }
                    }
                });
    }

    private String getErrorMessage(Exception exception) {
        if (exception instanceof FirebaseAuthInvalidUserException) {
            return "No account found with this email address. Please check your email or create a new account.";
        } else if (exception != null) {
            String message = exception.getMessage();
            if (message != null) {
                if (message.contains("network")) {
                    return "Network error. Please check your internet connection and try again.";
                } else if (message.contains("too many requests")) {
                    return "Too many requests. Please wait a few minutes before trying again.";
                } else if (message.contains("invalid email")) {
                    return "Invalid email address. Please check and try again.";
                }
            }
            return "Failed to send reset email: " + message;
        }
        return "Failed to send reset email. Please try again.";
    }

    private void showResetInstructions() {
        // Create a simple dialog with instructions
        android.app.AlertDialog.Builder builder = new android.app.AlertDialog.Builder(this);
        builder.setTitle("Check Your Email")
                .setMessage("We've sent a password reset link to your email address.\n\n" +
                        "• Check your inbox and spam folder\n" +
                        "• Click the link in the email to reset your password\n" +
                        "• The link will expire in 1 hour\n" +
                        "• If you don't see the email, wait a few minutes and check again\n\n" +
                        "If you still don't receive the email, please contact support.")
                .setPositiveButton("OK", null)
                .setNegativeButton("Back to Login", (dialog, which) -> {
                    Intent intent = new Intent(ForgotPasswordActivity.this, MainActivity.class);
                    intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
                    startActivity(intent);
                    finish();
                })
                .show();
    }

    // Temporary method for debugging - remove in production
    private void showDebugInfo(String email) {
        Log.d(TAG, "=== DEBUG INFO ===");
        Log.d(TAG, "Email: " + email);
        Log.d(TAG, "Firebase Auth: " + (mAuth != null ? "Initialized" : "Not initialized"));
        Log.d(TAG, "Current User: " + (mAuth.getCurrentUser() != null ? mAuth.getCurrentUser().getEmail() : "None"));
        Log.d(TAG, "==================");
    }
} 