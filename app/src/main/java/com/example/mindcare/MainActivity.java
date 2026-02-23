package com.mindcare.moodtracker;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.mindcare.moodtracker.R;
import com.google.firebase.auth.FirebaseAuth; // NEW

public class MainActivity extends AppCompatActivity {

    // UI Components
    private Button btnTrackMood;
    private Button btnStressQuiz;
    private Button btnRelaxation;
    private Button btnHistory;
    private Button btnLiveMoodAnalysis;
    private Button btnLogout; // NEW

    // Firebase Instance
    private FirebaseAuth mAuth; // NEW

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // Initialize Firebase
        mAuth = FirebaseAuth.getInstance(); // NEW

        initializeViews();
        setupClickListeners();
    }

    private void initializeViews() {
        btnTrackMood = findViewById(R.id.btnTrackMood);
        btnStressQuiz = findViewById(R.id.btnStressQuiz);
        btnRelaxation = findViewById(R.id.btnRelaxation);
        btnHistory = findViewById(R.id.btnHistory);
        btnLiveMoodAnalysis = findViewById(R.id.btnLiveMoodAnalysis);
        btnLogout = findViewById(R.id.btnLogout); // NEW
    }

    private void setupClickListeners() {
        // Navigation (Existing Logic)
        btnTrackMood.setOnClickListener(v -> navigateTo(MoodActivity.class));
        btnStressQuiz.setOnClickListener(v -> navigateTo(QuizActivity.class));
        btnRelaxation.setOnClickListener(v -> navigateTo(RelaxationActivity.class));
        btnHistory.setOnClickListener(v -> navigateTo(HistoryActivity.class));
        btnLiveMoodAnalysis.setOnClickListener(v -> navigateTo(AnalysisActivity.class));

        // NEW: Logout Click Listener
        btnLogout.setOnClickListener(v -> performLogout());
    }

    // Helper method for navigation
    private void navigateTo(Class<?> targetActivity) {
        Intent intent = new Intent(MainActivity.this, targetActivity);
        startActivity(intent);
    }

    /**
     * Performs Firebase sign-out and redirects to the SignIn screen.
     */
    private void performLogout() {
        if (mAuth != null) {
            mAuth.signOut(); // CRITICAL: Ends the active Firebase session
            Toast.makeText(this, "Logged out successfully!", Toast.LENGTH_SHORT).show();

            // Redirect user back to the SignIn screen
            Intent intent = new Intent(MainActivity.this, SignInActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK); // Clear back stack
            startActivity(intent);
            finish();
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
    }
}