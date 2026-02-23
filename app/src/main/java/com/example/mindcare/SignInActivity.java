package com.mindcare.moodtracker;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;



import android.content.Intent;
// ... (other imports)

// CRITICAL FIX: Explicitly import the R class from the correct package
import com.mindcare.moodtracker.R;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;

public class SignInActivity extends AppCompatActivity {

    private EditText etEmail, etPassword;
    private Button btnSignIn;
    private TextView tvRegister;

    private FirebaseAuth mAuth;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_sign_in);

        // Initialize Firebase Auth
        mAuth = FirebaseAuth.getInstance();

        // Initialize UI components
        etEmail = findViewById(R.id.etEmail);
        etPassword = findViewById(R.id.etPassword);
        btnSignIn = findViewById(R.id.btnSignIn);
        tvRegister = findViewById(R.id.tvRegister);

        // Set up click listeners
        btnSignIn.setOnClickListener(v -> attemptSignIn());
        tvRegister.setOnClickListener(v -> navigateToRegister());
    }

    @Override
    protected void onStart() {
        super.onStart();
        // CRITICAL: Check if user is already signed in (session check)
        if (mAuth.getCurrentUser() != null) {
            Toast.makeText(this, "Session active. Welcome!", Toast.LENGTH_SHORT).show();
            navigateToMainApp();
        }
    }

    private void attemptSignIn() {
        String email = etEmail.getText().toString().trim();
        String password = etPassword.getText().toString();

        if (email.isEmpty() || password.isEmpty()) {
            Toast.makeText(this, "Please fill all fields.", Toast.LENGTH_SHORT).show();
            return;
        }

        // Firebase Login Logic
        mAuth.signInWithEmailAndPassword(email, password)
                .addOnCompleteListener(this, task -> {
                    if (task.isSuccessful()) {
                        Toast.makeText(SignInActivity.this, "Login Successful!", Toast.LENGTH_SHORT).show();
                        navigateToMainApp();
                    } else {
                        Toast.makeText(SignInActivity.this, "Authentication Failed. Check credentials.", Toast.LENGTH_LONG).show();
                    }
                });
    }

    private void navigateToRegister() {
        // Needs the RegisterActivity class
        Intent intent = new Intent(SignInActivity.this, RegisterActivity.class);
        startActivity(intent);
        finish();
    }

    private void navigateToMainApp() {
        // Directs to your existing functional app hub
        Intent intent = new Intent(SignInActivity.this, MainActivity.class);
        startActivity(intent);
        finish();
    }
}