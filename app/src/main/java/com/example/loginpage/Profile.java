package com.example.loginpage;

import android.Manifest;
import android.app.Activity;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.net.Uri;
import android.os.Bundle;
import android.provider.MediaStore;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.OnFailureListener;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.auth.AuthCredential;
import com.google.firebase.auth.EmailAuthProvider;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.storage.FirebaseStorage;
import com.google.firebase.storage.StorageReference;
import com.google.firebase.storage.UploadTask;
import com.bumptech.glide.Glide;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.List;

public class Profile extends AppCompatActivity {

    private static final int REQUEST_IMAGE_CAPTURE = 1;
    private static final int REQUEST_IMAGE_PICK = 2;
    private static final int PERMISSION_REQUEST_CODE = 100;

    private FirebaseAuth mAuth;
    private FirebaseStorage storage;
    private StorageReference storageRef;
    
    private TextView userEmailText;
    private TextView usernameDisplayText;
    private EditText usernameEditText;
    private Button saveUsernameButton;
    private Button logoutButton;
    private Button editProfileButton;
    private Button backButton;
    private Button changePasswordButton;
    private ImageView profileImageView;
    private Button changePhotoButton;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_profile);

        // Initialize Firebase Auth and Storage
        mAuth = FirebaseAuth.getInstance();
        storage = FirebaseStorage.getInstance();
        storageRef = storage.getReference();

        // Initialize views
        userEmailText = findViewById(R.id.userEmailText);
        usernameDisplayText = findViewById(R.id.usernameDisplayText);
        usernameEditText = findViewById(R.id.usernameEditText);
        saveUsernameButton = findViewById(R.id.saveUsernameButton);
        logoutButton = findViewById(R.id.logoutButton);
        editProfileButton = findViewById(R.id.editProfileButton);
        backButton = findViewById(R.id.backButton);
        changePasswordButton = findViewById(R.id.changePasswordButton);
        profileImageView = findViewById(R.id.profileImageView);
        changePhotoButton = findViewById(R.id.changePhotoButton);

        // Load profile image from internal storage if it exists
        loadProfileImage();

        // Display user information
        displayUserInfo();

        // Back button click listener
        if (backButton != null) {
            backButton.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    finish(); // Go back to previous activity
                }
            });
        }

        // Logout button click listener
        if (logoutButton != null) {
            logoutButton.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    logoutUser();
                }
            });
        }

        // Edit Profile button click listener
        if (editProfileButton != null) {
            editProfileButton.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    Toast.makeText(Profile.this, "Edit Profile functionality coming soon!", Toast.LENGTH_SHORT).show();
                    // Add more edit profile functionality here
                }
            });
        }

        // Change Password button click listener
        if (changePasswordButton != null) {
            changePasswordButton.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    showChangePasswordDialog();
                }
            });
        }

        // Change Photo button click listener
        if (changePhotoButton != null) {
            changePhotoButton.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    showPhotoOptionsDialog();
                }
            });
        }

        // Save Username button click listener
        if (saveUsernameButton != null) {
            saveUsernameButton.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    if (usernameEditText != null) {
                        String newUsername = usernameEditText.getText().toString().trim();
                        if (!newUsername.isEmpty()) {
                            if (newUsername.length() >= 3) {
                                saveUsername(newUsername);
                                if (usernameDisplayText != null) {
                                    usernameDisplayText.setText(newUsername);
                                }
                                Toast.makeText(Profile.this, "Username updated successfully!", Toast.LENGTH_SHORT).show();
                            } else {
                                Toast.makeText(Profile.this, "Username must be at least 3 characters", Toast.LENGTH_SHORT).show();
                            }
                        } else {
                            Toast.makeText(Profile.this, "Please enter a username", Toast.LENGTH_SHORT).show();
                        }
                    }
                }
            });
        }

        // Profile image click listener
        if (profileImageView != null) {
            profileImageView.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    showPhotoOptionsDialog();
                }
            });
        }

        // Booking History button click listener
        Button bookingHistoryButton = findViewById(R.id.bookingHistoryButton);
        if (bookingHistoryButton != null) {
            bookingHistoryButton.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    startActivity(new Intent(Profile.this, BookingHistoryActivity.class));
                }
            });
        }
    }

    private void showPhotoOptionsDialog() {
        String[] options = {"Take Photo", "Choose from Gallery", "Cancel"};
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Change Profile Photo");
        builder.setItems(options, (dialog, which) -> {
            switch (which) {
                case 0: // Take Photo
                    if (checkCameraPermission()) {
                        takePhoto();
                    } else {
                        requestCameraPermission();
                    }
                    break;
                case 1: // Choose from Gallery
                    if (checkStoragePermission()) {
                        pickImageFromGallery();
                    } else {
                        requestStoragePermission();
                    }
                    break;
                case 2: // Cancel
                    dialog.dismiss();
                    break;
            }
        });
        builder.show();
    }

    private boolean checkCameraPermission() {
        return ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED;
    }

    private boolean checkStoragePermission() {
        return ContextCompat.checkSelfPermission(this, Manifest.permission.READ_EXTERNAL_STORAGE) == PackageManager.PERMISSION_GRANTED;
    }

    private void requestCameraPermission() {
        ActivityCompat.requestPermissions(this, new String[]{Manifest.permission.CAMERA}, PERMISSION_REQUEST_CODE);
    }

    private void requestStoragePermission() {
        ActivityCompat.requestPermissions(this, new String[]{Manifest.permission.READ_EXTERNAL_STORAGE}, PERMISSION_REQUEST_CODE);
    }

    private void takePhoto() {
        Intent takePictureIntent = new Intent(MediaStore.ACTION_IMAGE_CAPTURE);
        if (takePictureIntent.resolveActivity(getPackageManager()) != null) {
            startActivityForResult(takePictureIntent, REQUEST_IMAGE_CAPTURE);
        }
    }

    private void pickImageFromGallery() {
        Intent intent = new Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI);
        startActivityForResult(intent, REQUEST_IMAGE_PICK);
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == PERMISSION_REQUEST_CODE) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                Toast.makeText(this, "Permission granted", Toast.LENGTH_SHORT).show();
            } else {
                Toast.makeText(this, "Permission denied", Toast.LENGTH_SHORT).show();
            }
        }
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (resultCode == Activity.RESULT_OK) {
            if (requestCode == REQUEST_IMAGE_CAPTURE && data != null) {
                // Handle camera photo
                Bundle extras = data.getExtras();
                if (extras != null) {
                    Bitmap imageBitmap = (Bitmap) extras.get("data");
                    if (imageBitmap != null) {
                        uploadImageToFirebase(imageBitmap);
                    }
                }
            } else if (requestCode == REQUEST_IMAGE_PICK && data != null) {
                // Handle gallery photo
                Uri selectedImageUri = data.getData();
                if (selectedImageUri != null) {
                    try {
                        Bitmap bitmap = MediaStore.Images.Media.getBitmap(getContentResolver(), selectedImageUri);
                        uploadImageToFirebase(bitmap);
                    } catch (IOException e) {
                        Toast.makeText(this, "Error loading image", Toast.LENGTH_SHORT).show();
                    }
                }
            }
        }
    }

    private void uploadImageToFirebase(Bitmap bitmap) {
        FirebaseUser user = mAuth.getCurrentUser();
        if (user == null) {
            Toast.makeText(this, "User not logged in", Toast.LENGTH_SHORT).show();
            return;
        }

        // Show loading message
        Toast.makeText(this, "Processing image...", Toast.LENGTH_SHORT).show();

        try {
            // Convert bitmap to byte array
            ByteArrayOutputStream baos = new ByteArrayOutputStream();
            bitmap.compress(Bitmap.CompressFormat.JPEG, 80, baos);
            byte[] data = baos.toByteArray();

            // Create storage reference with a unique filename
            String fileName = "profile_photos/" + user.getUid() + ".jpg";
            StorageReference imageRef = storageRef.child(fileName);

            // Upload image with metadata
            UploadTask uploadTask = imageRef.putBytes(data);
            uploadTask.addOnSuccessListener(new OnSuccessListener<UploadTask.TaskSnapshot>() {
                @Override
                public void onSuccess(UploadTask.TaskSnapshot taskSnapshot) {
                    // Get download URL
                    imageRef.getDownloadUrl().addOnSuccessListener(new OnSuccessListener<Uri>() {
                        @Override
                        public void onSuccess(Uri downloadUri) {
                            // Save download URL to SharedPreferences
                            saveProfilePhotoUrl(downloadUri.toString());
                            // Update profile image immediately from URL
                            Glide.with(Profile.this).load(downloadUri.toString()).into(profileImageView);
                            Toast.makeText(Profile.this, "Profile photo updated successfully!", Toast.LENGTH_LONG).show();
                        }
                    }).addOnFailureListener(new OnFailureListener() {
                        @Override
                        public void onFailure(@NonNull Exception e) {
                            Toast.makeText(Profile.this, "Failed to get download URL: " + e.getMessage(), Toast.LENGTH_LONG).show();
                        }
                    });
                }
            }).addOnFailureListener(new OnFailureListener() {
                @Override
                public void onFailure(@NonNull Exception e) {
                    String errorMessage = "Failed to upload image";
                    if (e.getMessage() != null) {
                        if (e.getMessage().contains("404")) {
                            errorMessage = "Firebase Storage not configured. Please enable Storage in Firebase Console.";
                        } else if (e.getMessage().contains("permission")) {
                            errorMessage = "Permission denied. Please check Firebase Storage rules.";
                        } else {
                            errorMessage = "Upload failed: " + e.getMessage();
                        }
                    }
                    Toast.makeText(Profile.this, errorMessage, Toast.LENGTH_LONG).show();
                }
            });
        } catch (Exception e) {
            Toast.makeText(this, "Error processing image: " + e.getMessage(), Toast.LENGTH_LONG).show();
        }
    }

    private void saveProfilePhotoUrl(String url) {
        android.content.SharedPreferences prefs = getSharedPreferences("UserPrefs", MODE_PRIVATE);
        android.content.SharedPreferences.Editor editor = prefs.edit();
        editor.putString("profile_photo_url", url);
        editor.apply();
    }

    private String getProfilePhotoUrl() {
        android.content.SharedPreferences prefs = getSharedPreferences("UserPrefs", MODE_PRIVATE);
        return prefs.getString("profile_photo_url", "");
    }

    // Method to load image from internal storage or Firebase Storage
    private void loadProfileImage() {
        try {
            String url = getProfilePhotoUrl();
            if (!url.isEmpty()) {
                // Load from Firebase Storage using Glide
                Glide.with(this).load(url).into(profileImageView);
            } else {
                FirebaseUser user = mAuth.getCurrentUser();
                if (user == null) return;
                String userId = user.getUid();
                java.io.File file = new java.io.File(getFilesDir(), "profile_photo_" + userId + ".jpg");
                if (file.exists()) {
                    Bitmap bitmap = android.graphics.BitmapFactory.decodeFile(file.getAbsolutePath());
                    profileImageView.setImageBitmap(bitmap);
                }
            }
        } catch (Exception e) {
            // Optionally handle error
        }
    }

    private void showChangePasswordDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        View dialogView = getLayoutInflater().inflate(R.layout.dialog_change_password, null);
        builder.setView(dialogView);

        final EditText currentPasswordInput = dialogView.findViewById(R.id.currentPasswordInput);
        final EditText newPasswordInput = dialogView.findViewById(R.id.newPasswordInput);
        final EditText confirmPasswordInput = dialogView.findViewById(R.id.confirmPasswordInput);

        builder.setTitle("Change Password")
                .setPositiveButton("Change", null) // We'll set the listener later
                .setNegativeButton("Cancel", (dialog, which) -> dialog.dismiss());

        AlertDialog dialog = builder.create();
        dialog.show();

        // Override the positive button to prevent dialog from closing on validation error
        dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String currentPassword = currentPasswordInput.getText().toString().trim();
                String newPassword = newPasswordInput.getText().toString().trim();
                String confirmPassword = confirmPasswordInput.getText().toString().trim();

                // Validate inputs
                if (TextUtils.isEmpty(currentPassword)) {
                    currentPasswordInput.setError("Current password is required");
                    return;
                }

                if (TextUtils.isEmpty(newPassword)) {
                    newPasswordInput.setError("New password is required");
                    return;
                }

                if (newPassword.length() < 6) {
                    newPasswordInput.setError("Password must be at least 6 characters");
                    return;
                }

                if (!newPassword.equals(confirmPassword)) {
                    confirmPasswordInput.setError("Passwords do not match");
                    return;
                }

                // If validation passes, change the password
                changePassword(currentPassword, newPassword, dialog);
            }
        });
    }

    private void changePassword(String currentPassword, String newPassword, AlertDialog dialog) {
        FirebaseUser user = mAuth.getCurrentUser();
        if (user != null && user.getEmail() != null) {
            // Show loading message
            Toast.makeText(this, "Changing password...", Toast.LENGTH_SHORT).show();

            // Re-authenticate user before changing password
            AuthCredential credential = EmailAuthProvider.getCredential(user.getEmail(), currentPassword);
            user.reauthenticate(credential)
                    .addOnCompleteListener(new OnCompleteListener<Void>() {
                        @Override
                        public void onComplete(Task<Void> task) {
                            if (task.isSuccessful()) {
                                // Re-authentication successful, now change password
                                user.updatePassword(newPassword)
                                        .addOnCompleteListener(new OnCompleteListener<Void>() {
                                            @Override
                                            public void onComplete(Task<Void> task) {
                                                if (task.isSuccessful()) {
                                                    Toast.makeText(Profile.this, "Password changed successfully!", Toast.LENGTH_LONG).show();
                                                    dialog.dismiss();
                                                } else {
                                                    String errorMessage = "Failed to change password.";
                                                    if (task.getException() != null) {
                                                        errorMessage = task.getException().getMessage();
                                                    }
                                                    Toast.makeText(Profile.this, errorMessage, Toast.LENGTH_LONG).show();
                                                }
                                            }
                                        });
                            } else {
                                Toast.makeText(Profile.this, "Current password is incorrect", Toast.LENGTH_LONG).show();
                            }
                        }
                    });
        } else {
            Toast.makeText(this, "User not found", Toast.LENGTH_SHORT).show();
        }
    }

    private void displayUserInfo() {
        FirebaseUser currentUser = mAuth.getCurrentUser();
        if (currentUser != null) {
            String email = currentUser.getEmail();
            if (userEmailText != null) {
                userEmailText.setText(email);
            }
            
            // Load and display username from SharedPreferences
            String savedUsername = getSavedUsername();
            if (!savedUsername.isEmpty()) {
                if (usernameDisplayText != null) {
                    usernameDisplayText.setText(savedUsername);
                }
                if (usernameEditText != null) {
                    usernameEditText.setText(savedUsername);
                }
            } else {
                // Set default username based on email
                String defaultUsername = email != null ? email.split("@")[0] : "User";
                if (usernameDisplayText != null) {
                    usernameDisplayText.setText(defaultUsername);
                }
                if (usernameEditText != null) {
                    usernameEditText.setText(defaultUsername);
                }
            }
        } else {
            // User not logged in, redirect to login
            Toast.makeText(this, "Please login first", Toast.LENGTH_SHORT).show();
            startActivity(new Intent(this, MainActivity.class));
            finish();
        }
    }

    private String getSavedUsername() {
        android.content.SharedPreferences prefs = getSharedPreferences("UserPrefs", MODE_PRIVATE);
        return prefs.getString("username", "");
    }

    private void saveUsername(String username) {
        android.content.SharedPreferences prefs = getSharedPreferences("UserPrefs", MODE_PRIVATE);
        android.content.SharedPreferences.Editor editor = prefs.edit();
        editor.putString("username", username);
        editor.apply();
    }

    private void logoutUser() {
        mAuth.signOut();
        Intent intent = new Intent(Profile.this, MainActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }
}