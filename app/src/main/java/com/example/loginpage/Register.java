package com.example.loginpage;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.auth.AuthResult;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;

public class Register extends AppCompatActivity {
    EditText Email, password, repassword, username;
    Button loginButton;
    FirebaseAuth mAuth;
    TextView login;
    UserDataManager userDataManager;

    @Override
    public void onStart() {
        super.onStart();
        // Check if user is signed in (non-null) and update UI accordingly.
        FirebaseUser currentUser = mAuth.getCurrentUser();
        if(currentUser != null){
            Intent intent=new Intent(getApplicationContext(),Homepage.class);
            startActivity(intent);
            finish();

        }
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);
        mAuth=FirebaseAuth.getInstance();
        userDataManager = new UserDataManager();

        // Link UI elements
        Email = findViewById(R.id.Email);
        password = findViewById(R.id.password);
        repassword = findViewById(R.id.repassword);
        username = findViewById(R.id.username);
        loginButton = findViewById(R.id.loginButton);
        login = findViewById(R.id.login);
        login.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent intent=new Intent(getApplicationContext(),MainActivity.class);
                startActivity(intent);
                finish();
            }
        });

        // Set onClickListener for the button
        loginButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                // Get text from EditText fields
                String emailText = Email.getText().toString().trim();
                String passwordText = password.getText().toString().trim();
                String repasswordText = repassword.getText().toString().trim();
                String usernameText = username.getText().toString().trim();

             if(TextUtils.isEmpty(usernameText)){
                 Toast.makeText(Register.this,"Enter Username",Toast.LENGTH_SHORT).show();
                 return;
             }
             if(TextUtils.isEmpty(emailText)){
                 Toast.makeText(Register.this,"Enter Email",Toast.LENGTH_SHORT).show();
                 return;
             }
             if(TextUtils.isEmpty(passwordText)){
                 Toast.makeText(Register.this,"Enter Password",Toast.LENGTH_SHORT).show();
                 return;
             }
             if(TextUtils.isEmpty(repasswordText)){
                 Toast.makeText(Register.this,"Confirm Password",Toast.LENGTH_SHORT).show();
                 return;
             }
             
             // Add password confirmation validation
             if(!passwordText.equals(repasswordText)){
                 Toast.makeText(Register.this,"Passwords do not match",Toast.LENGTH_SHORT).show();
                 return;
             }
             
             // Add password length validation
             if(passwordText.length() < 6){
                 Toast.makeText(Register.this,"Password must be at least 6 characters",Toast.LENGTH_SHORT).show();
                 return;
             }
             
             // Add username length validation
             if(usernameText.length() < 3){
                 Toast.makeText(Register.this,"Username must be at least 3 characters",Toast.LENGTH_SHORT).show();
                 return;
             }
             
             // Add username alphabet validation
             if(!usernameText.matches(".*[a-zA-Z].*")){
                 Toast.makeText(Register.this,"Username must contain atleast 5 alphabets",Toast.LENGTH_SHORT).show();
                 return;
             }
             
             // Show loading message
             Toast.makeText(Register.this,"Creating account...",Toast.LENGTH_SHORT).show();
             
                mAuth.createUserWithEmailAndPassword(emailText, passwordText)
                        .addOnCompleteListener( new OnCompleteListener<AuthResult>() {
                            @Override
                            public void onComplete(@NonNull Task<AuthResult> task) {
                                if (task.isSuccessful()) {
                                    // Save user data to Firestore
                                    FirebaseUser user = mAuth.getCurrentUser();
                                    if (user != null) {
                                        userDataManager.saveUserData(emailText, user.getUid());
                                    }
                                    
                                    // Save username to SharedPreferences
                                    saveUsername(usernameText);
                                    
                                    Toast.makeText(Register.this, "Account created successfully!",
                                            Toast.LENGTH_SHORT).show();
                                    Intent intent=new Intent(getApplicationContext(),MainActivity.class);
                                    startActivity(intent);
                                    finish();

                                } else {
                                    // If sign in fails, display a message to the user.
                                    String errorMessage = "Registration failed.";
                                    if (task.getException() != null) {
                                        errorMessage = task.getException().getMessage();
                                    }
                                    Toast.makeText(Register.this, errorMessage,
                                            Toast.LENGTH_LONG).show();
                                }
                            }
                        });

                // Proceed with registration logic here (e.g., save to database)
            }
        });
    }
    
    private void saveUsername(String username) {
        android.content.SharedPreferences prefs = getSharedPreferences("UserPrefs", MODE_PRIVATE);
        android.content.SharedPreferences.Editor editor = prefs.edit();
        editor.putString("username", username);
        editor.apply();
    }
}
