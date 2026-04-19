package com.example.skolapp;

import android.annotation.SuppressLint;
import android.content.Intent;
import android.os.Bundle;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;

public class Login_activity extends AppCompatActivity {

    private FirebaseAuth mAuth;

    @SuppressLint("MissingInflatedId")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        mAuth = FirebaseAuth.getInstance();

        // ── If already logged in skip login screen ────────────────
        FirebaseUser currentUser = mAuth.getCurrentUser();
        if (currentUser != null) {
            startActivity(new Intent(this, MainActivity.class));
            finish();
            return;
        }

        findViewById(R.id.login_btn).setOnClickListener(v -> {
            EditText emailField    = findViewById(R.id.TxtEmail);
            EditText passwordField = findViewById(R.id.TxtPassword);

            String email    = emailField.getText().toString().trim();
            String password = passwordField.getText().toString().trim();

            // ── Validation ────────────────────────────────────────
            if (email.isEmpty()) {
                emailField.setError("Email is required");
                return;
            }
            if (!android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
                emailField.setError("Enter a valid email");
                return;
            }
            if (password.isEmpty()) {
                passwordField.setError("Password is required");
                return;
            }
            if (password.length() < 8) {
                passwordField.setError("Password must be at least 8 characters");
                return;
            }

            // ── Sign in with Firebase Auth ────────────────────────
            mAuth.signInWithEmailAndPassword(email, password)
                    .addOnSuccessListener(result -> {
                        startActivity(new Intent(this, MainActivity.class));
                        finish();
                    })
                    .addOnFailureListener(e ->
                            passwordField.setError("Invalid email or password")
                    );
        });

        findViewById(R.id.signupTxt2).setOnClickListener(v ->
                startActivity(new Intent(this, Signup_activity.class))
        );
    }
}