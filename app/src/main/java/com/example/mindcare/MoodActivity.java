package com.mindcare.moodtracker;

// Removed: import android.content.SharedPreferences;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.mindcare.moodtracker.R;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class MoodActivity extends AppCompatActivity {

    // Removed: SharedPreferences constants

    // NEW: Database Instance (CRITICAL for Room integration)
    private AppDatabase db;

    // UI Components
    private Button btnVeryHappy, btnHappy, btnNeutral, btnSad, btnVerySad;
    private Button btnSaveMood;
    private TextView tvSelectedMood, tvCurrentDate;
    private EditText etMoodNote;
    private Button btnTriggerWork, btnTriggerFamily, btnTriggerSleep, btnTriggerExercise;

    // Current selected mood
    private String selectedMood = "";
    private String selectedMoodEmoji = "";
    private List<String> selectedTriggers = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_mood);

        // NEW: Initialize Database (CRITICAL)
        db = AppDatabase.getDatabase(this);

        initializeViews();
        setupClickListeners();
        displayCurrentDate();
    }

    private void initializeViews() {
        btnVeryHappy = findViewById(R.id.btnVeryHappy);
        btnHappy = findViewById(R.id.btnHappy);
        btnNeutral = findViewById(R.id.btnNeutral);
        btnSad = findViewById(R.id.btnSad);
        btnVerySad = findViewById(R.id.btnVerySad);
        btnSaveMood = findViewById(R.id.btnSaveMood);
        tvSelectedMood = findViewById(R.id.tvSelectedMood);
        tvCurrentDate = findViewById(R.id.tvCurrentDate);

        etMoodNote = findViewById(R.id.etMoodNote);
        btnTriggerWork = findViewById(R.id.btnTriggerWork);
        btnTriggerFamily = findViewById(R.id.btnTriggerFamily);
        btnTriggerSleep = findViewById(R.id.btnTriggerSleep);
        btnTriggerExercise = findViewById(R.id.btnTriggerExercise);
    }

    private void setupClickListeners() {
        btnVeryHappy.setOnClickListener(v -> selectMood("very_happy", "😃", "Very Happy"));
        btnHappy.setOnClickListener(v -> selectMood("happy", "🙂", "Happy"));
        btnNeutral.setOnClickListener(v -> selectMood("neutral", "😐", "Neutral"));
        btnSad.setOnClickListener(v -> selectMood("sad", "😟", "Sad"));
        btnVerySad.setOnClickListener(v -> selectMood("very_sad", "😭", "Very Sad"));

        btnTriggerWork.setOnClickListener(v -> toggleTriggerSelection(btnTriggerWork));
        btnTriggerFamily.setOnClickListener(v -> toggleTriggerSelection(btnTriggerFamily));
        btnTriggerSleep.setOnClickListener(v -> toggleTriggerSelection(btnTriggerSleep));
        btnTriggerExercise.setOnClickListener(v -> toggleTriggerSelection(btnTriggerExercise));

        // CRITICAL UPDATE: Call the new database save method
        btnSaveMood.setOnClickListener(v -> saveMoodToDatabase());
    }

    private void toggleTriggerSelection(Button button) {
        String tag = (String) button.getTag();
        if (tag == null) return;

        if (button.isSelected()) {
            button.setSelected(false);
            selectedTriggers.remove(tag);
            button.setAlpha(1.0f);
        } else {
            button.setSelected(true);
            selectedTriggers.add(tag);
            button.setAlpha(0.5f);
        }
    }

    private void selectMood(String moodType, String emoji, String label) {
        resetMoodButtonSelections();
        selectedMood = moodType;
        selectedMoodEmoji = emoji;
        Button selectedButton = getMoodButton(moodType);
        if (selectedButton != null) {
            selectedButton.setSelected(true);
        }
        tvSelectedMood.setText("Selected: " + emoji + " " + label);
        tvSelectedMood.setVisibility(View.VISIBLE);
        btnSaveMood.setEnabled(true);
    }

    private void resetMoodButtonSelections() {
        btnVeryHappy.setSelected(false);
        btnHappy.setSelected(false);
        btnNeutral.setSelected(false);
        btnSad.setSelected(false);
        btnVerySad.setSelected(false);
    }

    private Button getMoodButton(String moodType) {
        switch (moodType) {
            case "very_happy": return btnVeryHappy;
            case "happy": return btnHappy;
            case "neutral": return btnNeutral;
            case "sad": return btnSad;
            case "very_sad": return btnVerySad;
            default: return null;
        }
    }

    private void displayCurrentDate() {
        SimpleDateFormat dateFormat = new SimpleDateFormat("EEEE, MMMM dd, yyyy", Locale.getDefault());
        String currentDate = dateFormat.format(new Date());
        tvCurrentDate.setText("Today: " + currentDate);
    }

    /**
     * Rewritten: Saves data to Room Database instead of SharedPreferences.
     */
    private void saveMoodToDatabase() {
        if (selectedMood.isEmpty()) {
            Toast.makeText(this, "Please select a mood first", Toast.LENGTH_SHORT).show();
            return;
        }

        // 1. Prepare data
        String currentDate = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(new Date());
        String note = etMoodNote.getText().toString().trim();
        String triggersString = String.join(",", selectedTriggers);

        // 2. Create the Entity object

        com.mindcare.moodtracker.MoodEntity newEntry = new MoodEntity(
                selectedMood,
                currentDate,
                note,
                triggersString
        );

        // 3. Save to database using DAO
        db.moodDao().insert(newEntry);

        Toast.makeText(this, "Mood Saved to Database!", Toast.LENGTH_SHORT).show();
        resetMoodSelection();
    }

    private void resetMoodSelection() {
        selectedMood = "";
        selectedMoodEmoji = "";
        resetMoodButtonSelections();
        tvSelectedMood.setVisibility(View.GONE);
        btnSaveMood.setEnabled(false);

        etMoodNote.setText("");
        selectedTriggers.clear();

        btnTriggerWork.setSelected(false);
        btnTriggerFamily.setSelected(false);
        btnTriggerSleep.setSelected(false);
        btnTriggerExercise.setSelected(false);

        btnTriggerWork.setAlpha(1.0f);
        btnTriggerFamily.setAlpha(1.0f);
        btnTriggerSleep.setAlpha(1.0f);
        btnTriggerExercise.setAlpha(1.0f);
    }
}