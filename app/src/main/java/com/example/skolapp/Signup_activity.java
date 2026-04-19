package com.example.skolapp;

import android.annotation.SuppressLint;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;

public class Signup_activity extends AppCompatActivity {

    private FirebaseAuth mAuth;

    @SuppressLint("MissingInflatedId")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_signup);

        mAuth = FirebaseAuth.getInstance();

        findViewById(R.id.btn_sign).setOnClickListener(v -> {
            EditText emailField     = findViewById(R.id.TxtEmail);
            EditText passwordField  = findViewById(R.id.TxtPassword2);
            EditText passwordField2 = findViewById(R.id.re_PasswordTxt);

            String email           = emailField.getText().toString().trim();
            String password        = passwordField.getText().toString().trim();
            String confirmPassword = passwordField2.getText().toString().trim();

            // ── Validation ────────────────────────────────────────
            if (!android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
                emailField.setError("Enter a valid email");
                return;
            }
            if (password.length() < 8) {
                passwordField.setError("Password must be at least 8 characters");
                return;
            }
            if (!password.equals(confirmPassword)) {
                passwordField2.setError("Passwords do not match");
                return;
            }

            // ── Create account in Firebase Auth ───────────────────
            mAuth.createUserWithEmailAndPassword(email, password)
                    .addOnSuccessListener(result -> {
                        Toast.makeText(this,
                                "Account created successfully!",
                                Toast.LENGTH_SHORT).show();
                        startActivity(new Intent(this, MainActivity.class));
                        finish();
                    })
                    .addOnFailureListener(e ->
                            Toast.makeText(this,
                                    "Signup failed: " + e.getMessage(),
                                    Toast.LENGTH_LONG).show()
                    );
        });

        findViewById(R.id.signupTxt2).setOnClickListener(v ->
                startActivity(new Intent(this, Login_activity.class))
        );
    }
}