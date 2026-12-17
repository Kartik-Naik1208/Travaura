package com.example.loginpage;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.DocumentReference;
import java.util.HashMap;
import java.util.Map;

public class UserDataManager {
    private FirebaseFirestore db;
    private FirebaseAuth mAuth;

    public UserDataManager() {
        db = FirebaseFirestore.getInstance();
        mAuth = FirebaseAuth.getInstance();
    }

    public void saveUserData(String email, String userId) {
        FirebaseUser currentUser = mAuth.getCurrentUser();
        if (currentUser != null) {
            DocumentReference userRef = db.collection("users").document(userId);
            
            Map<String, Object> user = new HashMap<>();
            user.put("email", email);
            user.put("userId", userId);
            user.put("createdAt", System.currentTimeMillis());
            user.put("lastLogin", System.currentTimeMillis());

            userRef.set(user)
                    .addOnSuccessListener(aVoid -> {
                        // User data saved successfully
                    })
                    .addOnFailureListener(e -> {
                        // Handle error
                    });
        }
    }

    public void updateLastLogin(String userId) {
        DocumentReference userRef = db.collection("users").document(userId);
        Map<String, Object> updates = new HashMap<>();
        updates.put("lastLogin", System.currentTimeMillis());

        userRef.update(updates)
                .addOnSuccessListener(aVoid -> {
                    // Last login updated successfully
                })
                .addOnFailureListener(e -> {
                    // Handle error
                });
    }
} 