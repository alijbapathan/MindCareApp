package com.mindcare.moodtracker;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth; // Firebase Auth

public class RegisterActivity extends AppCompatActivity {

    private EditText etRegEmail, etRegPassword;
    private Button btnRegister;
    private TextView tvBackToSignIn;

    private FirebaseAuth mAuth;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);

        mAuth = FirebaseAuth.getInstance();

        // Initialize UI components
        etRegEmail = findViewById(R.id.etRegEmail);
        etRegPassword = findViewById(R.id.etRegPassword);
        btnRegister = findViewById(R.id.btnRegister);
        tvBackToSignIn = findViewById(R.id.tvBackToSignIn);

        // Set up click listeners
        btnRegister.setOnClickListener(v -> attemptRegistration());
        tvBackToSignIn.setOnClickListener(v -> navigateToSignIn());
    }

    private void attemptRegistration() {
        String email = etRegEmail.getText().toString().trim();
        String password = etRegPassword.getText().toString();

        if (email.isEmpty() || password.isEmpty() || password.length() < 6) {
            Toast.makeText(this, "Enter valid email and password (min 6 chars).", Toast.LENGTH_LONG).show();
            return;
        }

        // Firebase Registration Logic
        mAuth.createUserWithEmailAndPassword(email, password)
                .addOnCompleteListener(this, task -> {
                    if (task.isSuccessful()) {
                        // Registration success
                        Toast.makeText(RegisterActivity.this, "Registration Successful! Please Sign In.", Toast.LENGTH_LONG).show();
                        navigateToSignIn();
                    } else {
                        // Registration failed (e.g., email already in use, poor network)
                        Toast.makeText(RegisterActivity.this, "Registration Failed: " + task.getException().getMessage(), Toast.LENGTH_LONG).show();
                    }
                });
    }

    private void navigateToSignIn() {
        Intent intent = new Intent(RegisterActivity.this, SignInActivity.class);
        startActivity(intent);
        finish();
    }
}