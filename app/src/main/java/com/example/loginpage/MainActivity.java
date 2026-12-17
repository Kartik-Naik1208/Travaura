package com.example.loginpage;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.*;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
import com.google.android.material.button.MaterialButton;
import com.google.firebase.auth.AuthResult;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;

public class MainActivity extends AppCompatActivity {

    EditText Email, password;
    Button Login;
    CheckBox rememberMe;
    FirebaseAuth mAuth;
    TextView Regis, forgotPassword;
    UserDataManager userDataManager;

    @Override
    public void onStart() {
        super.onStart();
        mAuth = FirebaseAuth.getInstance(); // Make sure mAuth is initialized
        FirebaseUser currentUser = mAuth.getCurrentUser();
        if (currentUser != null) {
            startActivity(new Intent(getApplicationContext(), Homepage.class));
            finish();
        }
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        Email = findViewById(R.id.email);
        password = findViewById(R.id.password);
        Login = findViewById(R.id.loginButton);
        Regis = findViewById(R.id.regis);
        forgotPassword = findViewById(R.id.forgotPassword);
        mAuth = FirebaseAuth.getInstance();
        userDataManager = new UserDataManager();

        // Handle Register text click
        Regis.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
               Regis();
            }

            private void Regis() {
                startActivity(new Intent(MainActivity.this,Register.class));
            }
        });

        // Handle Forgot Password text click
        forgotPassword.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                startActivity(new Intent(MainActivity.this, ForgotPasswordActivity.class));
            }
        });

        // Handle Login button click
        Login.setOnClickListener(view -> {
            String emailText = Email.getText().toString().trim();
            String passwordText = password.getText().toString().trim();

            if (TextUtils.isEmpty(emailText)) {
                Toast.makeText(MainActivity.this, "Enter Email", Toast.LENGTH_SHORT).show();
                return;
            }

            if (TextUtils.isEmpty(passwordText)) {
                Toast.makeText(MainActivity.this, "Enter Password", Toast.LENGTH_SHORT).show();
                return;
            }

            // Show loading message
            Toast.makeText(MainActivity.this, "Logging in...", Toast.LENGTH_SHORT).show();

            mAuth.signInWithEmailAndPassword(emailText, passwordText)
                    .addOnCompleteListener(new OnCompleteListener<AuthResult>() {
                        @Override
                        public void onComplete(@NonNull Task<AuthResult> task) {
                            if (task.isSuccessful()) {
                                // Update last login time
                                FirebaseUser user = mAuth.getCurrentUser();
                                if (user != null) {
                                    userDataManager.updateLastLogin(user.getUid());
                                }
                                
                                Toast.makeText(MainActivity.this, "Login successful!", Toast.LENGTH_SHORT).show();
                                startActivity(new Intent(MainActivity.this, Homepage.class));
                                finish();
                            } else {
                                String errorMessage = "Login failed.";
                                if (task.getException() != null) {
                                    errorMessage = task.getException().getMessage();
                                }
                                Toast.makeText(MainActivity.this, errorMessage, Toast.LENGTH_LONG).show();
                            }
                        }
                    });
        });
    }

}