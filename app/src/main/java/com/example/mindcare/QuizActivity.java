package com.mindcare.moodtracker;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.mindcare.moodtracker.R;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

/**
 * QuizActivity - Stress assessment with 5 Yes/No questions
 * Features:
 * - 5 stress-related questions
 * - Yes/No answers for each question
 * - Stress level calculation
 * - Personalized advice based on results
 * - Results storage in SharedPreferences
 */
public class QuizActivity extends AppCompatActivity {

    // SharedPreferences constants
    private static final String PREFS_NAME = "MoodTrackerPrefs";
    private static final String KEY_QUIZ_SCORE = "last_quiz_score";
    private static final String KEY_QUIZ_DATE = "last_quiz_date";

    // UI Components
    private Button btnQ1Yes, btnQ1No, btnQ2Yes, btnQ2No, btnQ3Yes, btnQ3No;
    private Button btnQ4Yes, btnQ4No, btnQ5Yes, btnQ5No;
    private Button btnGetResults, btnRetakeQuiz;
    private LinearLayout layoutQuizQuestions, layoutResults;
    private TextView tvStressLevel, tvAdvice;

    // Quiz state
    private int[] answers = new int[5]; // 0 = not answered, 1 = yes, -1 = no
    private int answeredQuestions = 0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_quiz);

        // Initialize UI components
        initializeViews();
        
        // Set up click listeners
        setupClickListeners();
        
        // Initialize quiz state
        initializeQuiz();
    }

    /**
     * Initialize all UI components
     */
    private void initializeViews() {
        // Question buttons
        btnQ1Yes = findViewById(R.id.btnQ1Yes);
        btnQ1No = findViewById(R.id.btnQ1No);
        btnQ2Yes = findViewById(R.id.btnQ2Yes);
        btnQ2No = findViewById(R.id.btnQ2No);
        btnQ3Yes = findViewById(R.id.btnQ3Yes);
        btnQ3No = findViewById(R.id.btnQ3No);
        btnQ4Yes = findViewById(R.id.btnQ4Yes);
        btnQ4No = findViewById(R.id.btnQ4No);
        btnQ5Yes = findViewById(R.id.btnQ5Yes);
        btnQ5No = findViewById(R.id.btnQ5No);

        // Control buttons
        btnGetResults = findViewById(R.id.btnGetResults);
        btnRetakeQuiz = findViewById(R.id.btnRetakeQuiz);

        // Layout containers
        layoutQuizQuestions = findViewById(R.id.layoutQuizQuestions);
        layoutResults = findViewById(R.id.layoutResults);

        // Result display
        tvStressLevel = findViewById(R.id.tvStressLevel);
        tvAdvice = findViewById(R.id.tvAdvice);
    }

    /**
     * Set up click listeners for all buttons
     */
    private void setupClickListeners() {
        // Question 1
        btnQ1Yes.setOnClickListener(v -> answerQuestion(0, 1, btnQ1Yes, btnQ1No));
        btnQ1No.setOnClickListener(v -> answerQuestion(0, -1, btnQ1No, btnQ1Yes));

        // Question 2
        btnQ2Yes.setOnClickListener(v -> answerQuestion(1, 1, btnQ2Yes, btnQ2No));
        btnQ2No.setOnClickListener(v -> answerQuestion(1, -1, btnQ2No, btnQ2Yes));

        // Question 3
        btnQ3Yes.setOnClickListener(v -> answerQuestion(2, 1, btnQ3Yes, btnQ3No));
        btnQ3No.setOnClickListener(v -> answerQuestion(2, -1, btnQ3No, btnQ3Yes));

        // Question 4
        btnQ4Yes.setOnClickListener(v -> answerQuestion(3, 1, btnQ4Yes, btnQ4No));
        btnQ4No.setOnClickListener(v -> answerQuestion(3, -1, btnQ4No, btnQ4Yes));

        // Question 5
        btnQ5Yes.setOnClickListener(v -> answerQuestion(4, 1, btnQ5Yes, btnQ5No));
        btnQ5No.setOnClickListener(v -> answerQuestion(4, -1, btnQ5No, btnQ5Yes));

        // Control buttons
        btnGetResults.setOnClickListener(v -> calculateAndShowResults());
        btnRetakeQuiz.setOnClickListener(v -> retakeQuiz());
    }

    /**
     * Initialize quiz state
     */
    private void initializeQuiz() {
        // Reset all answers
        for (int i = 0; i < answers.length; i++) {
            answers[i] = 0;
        }
        answeredQuestions = 0;
        
        // Show quiz questions, hide results
        layoutQuizQuestions.setVisibility(View.VISIBLE);
        layoutResults.setVisibility(View.GONE);
        btnGetResults.setEnabled(false);
    }

    /**
     * Handle answer selection for a question
     * @param questionIndex Index of the question (0-4)
     * @param answer Answer value (1 for yes, -1 for no)
     * @param selectedButton The button that was selected
     * @param otherButton The other button for this question
     */
    private void answerQuestion(int questionIndex, int answer, Button selectedButton, Button otherButton) {
        // Check if this question was previously unanswered
        boolean wasUnanswered = answers[questionIndex] == 0;

        // Update answer
        answers[questionIndex] = answer;

        // Update answered questions count
        if (wasUnanswered) {
            answeredQuestions++;
        }

        // Update button appearance
        selectedButton.setAlpha(1.0f);
        otherButton.setAlpha(0.5f);

        // Enable get results button if all questions answered
        if (answeredQuestions == 5) {
            btnGetResults.setEnabled(true);
        }
    }

    /**
     * Calculate stress level and show results
     */
    private void calculateAndShowResults() {
        // Calculate stress score (number of "yes" answers)
        int stressScore = 0;
        for (int answer : answers) {
            if (answer == 1) {
                stressScore++;
            }
        }

        // Save results to SharedPreferences
        saveQuizResults(stressScore);

        // Determine stress level and advice
        String stressLevel;
        String advice;
        int textColor;

        if (stressScore <= 1) {
            stressLevel = getString(R.string.stress_low);
            advice = getString(R.string.advice_low);
            textColor = getColor(R.color.success);
        } else if (stressScore <= 3) {
            stressLevel = getString(R.string.stress_moderate);
            advice = getString(R.string.advice_moderate);
            textColor = getColor(R.color.warning);
        } else {
            stressLevel = getString(R.string.stress_high);
            advice = getString(R.string.advice_high);
            textColor = getColor(R.color.error);
        }

        // Display results
        tvStressLevel.setText(stressLevel);
        tvStressLevel.setTextColor(textColor);
        tvAdvice.setText(advice);

        // Show results, hide quiz questions
        layoutQuizQuestions.setVisibility(View.GONE);
        layoutResults.setVisibility(View.VISIBLE);
    }

    /**
     * Save quiz results to SharedPreferences
     * @param score The stress score
     */
    private void saveQuizResults(int score) {
        SharedPreferences prefs = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
        SharedPreferences.Editor editor = prefs.edit();

        String currentDate = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(new Date());
        
        editor.putInt(KEY_QUIZ_SCORE, score);
        editor.putString(KEY_QUIZ_DATE, currentDate);
        editor.apply();
    }

    /**
     * Retake the quiz
     */
    private void retakeQuiz() {
        // Reset all button appearances
        resetButtonAppearances();
        
        // Reinitialize quiz
        initializeQuiz();
    }

    /**
     * Reset all button appearances to default state
     */
    private void resetButtonAppearances() {
        Button[] allButtons = {
            btnQ1Yes, btnQ1No, btnQ2Yes, btnQ2No, btnQ3Yes, btnQ3No,
            btnQ4Yes, btnQ4No, btnQ5Yes, btnQ5No
        };

        for (Button button : allButtons) {
            button.setAlpha(1.0f);
        }
    }
}