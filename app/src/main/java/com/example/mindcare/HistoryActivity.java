package com.mindcare.moodtracker;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;

import com.mindcare.moodtracker.R;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class HistoryActivity extends AppCompatActivity {

    // NEW: Database Instance
    private AppDatabase db;

    // UI Components
    private LinearLayout layoutHistoryList;
    private CardView cardNoHistory, cardMoodStats;
    private TextView tvMoodStats;

    // Mood data
    private final Map<String, String> moodEmojis = new HashMap<>();
    private final Map<String, String> moodLabels = new HashMap<>();
    private final Map<String, Integer> moodColors = new HashMap<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_history);

        // Initialize Database
        db = AppDatabase.getDatabase(this);

        // FIX: Method call is now supported
        initializeMoodMappings();
        initializeViews();
        loadMoodHistory();
    }

    /**
     * Initialize mood data mappings (THE MISSING METHOD IS BACK!)
     */
    private void initializeMoodMappings() {
        // Emoji mappings
        moodEmojis.put("very_happy", "😃");
        moodEmojis.put("happy", "🙂");
        moodEmojis.put("neutral", "😐");
        moodEmojis.put("sad", "😟");
        moodEmojis.put("very_sad", "😭");

        // Label mappings
        moodLabels.put("very_happy", "Very Happy");
        moodLabels.put("happy", "Happy");
        moodLabels.put("neutral", "Neutral");
        moodLabels.put("sad", "Sad");
        moodLabels.put("very_sad", "Very Sad");

        // Color mappings
        // NOTE: These color resources (e.g., R.color.mood_happy) must exist in your colors.xml
        moodColors.put("very_happy", R.color.mood_happy);
        moodColors.put("happy", R.color.mood_good);
        moodColors.put("neutral", R.color.mood_neutral);
        moodColors.put("sad", R.color.mood_sad);
        moodColors.put("very_sad", R.color.mood_very_sad);
    }

    private void initializeViews() {
        layoutHistoryList = findViewById(R.id.layoutHistoryList);
        cardNoHistory = findViewById(R.id.cardNoHistory);
        cardMoodStats = findViewById(R.id.cardMoodStats);
        tvMoodStats = findViewById(R.id.tvMoodStats);
    }

    /**
     * Load mood history from Room Database
     */
    private void loadMoodHistory() {
        // Fetch all moods directly from the DAO
        List<MoodEntity> allMoods = db.moodDao().getAllMoods();
        int moodCount = allMoods.size();

        if (moodCount == 0) {
            showNoHistory();
            return;
        }

        displayMoodEntries(allMoods);
        showMoodStatisticsFromDatabase(allMoods, moodCount);
    }

    /**
     * Display mood entries in the UI
     */
    private void displayMoodEntries(List<MoodEntity> moodEntries) {
        cardNoHistory.setVisibility(View.GONE);
        layoutHistoryList.removeAllViews();

        for (MoodEntity entry : moodEntries) {
            View moodEntryView = createMoodEntryView(entry);
            layoutHistoryList.addView(moodEntryView);
        }
    }

    /**
     * Create a view for a single mood entry using MoodEntity
     */
    private View createMoodEntryView(MoodEntity entry) {
        LayoutInflater inflater = LayoutInflater.from(this);
        View entryView = inflater.inflate(R.layout.item_mood_entry, layoutHistoryList, false);

        TextView tvMoodEmoji = entryView.findViewById(R.id.tvMoodEmoji);
        TextView tvMoodLabel = entryView.findViewById(R.id.tvMoodLabel);
        TextView tvMoodDate = entryView.findViewById(R.id.tvMoodDate);
        View colorIndicator = entryView.findViewById(R.id.colorIndicator);
        TextView tvMoodNoteSnippet = entryView.findViewById(R.id.tvMoodNoteSnippet);
        TextView tvMoodTriggers = entryView.findViewById(R.id.tvMoodTriggers);

        // Access data using MoodEntity fields/methods
        String emoji = moodEmojis.get(entry.getMoodType());
        String label = moodLabels.get(entry.getMoodType());
        Integer colorRes = moodColors.get(entry.getMoodType());

        tvMoodEmoji.setText(emoji != null ? emoji : "😐");
        tvMoodLabel.setText(label != null ? label : "Unknown");
        tvMoodDate.setText(formatDate(entry.getDate()));

        if (colorRes != null) {
            colorIndicator.setBackgroundColor(getColor(colorRes));
        }

        if (!entry.getNote().isEmpty()) {
            tvMoodNoteSnippet.setText("Note: " + entry.getNote());
            tvMoodNoteSnippet.setVisibility(View.VISIBLE);
        } else {
            tvMoodNoteSnippet.setVisibility(View.GONE);
        }

        if (!entry.getTriggers().isEmpty()) {
            String formattedTriggers = "#" + entry.getTriggers().replace(",", " #");
            tvMoodTriggers.setText(formattedTriggers);
            tvMoodTriggers.setVisibility(View.VISIBLE);
        } else {
            tvMoodTriggers.setVisibility(View.GONE);
        }

        return entryView;
    }

    private String formatDate(String dateString) {
        try {
            SimpleDateFormat inputFormat = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
            SimpleDateFormat outputFormat = new SimpleDateFormat("MMM dd, yyyy", Locale.getDefault());
            Date date = inputFormat.parse(dateString);
            return date != null ? outputFormat.format(date) : dateString;
        } catch (ParseException e) {
            return dateString;
        }
    }

    /**
     * Show mood statistics by iterating MoodEntity list
     */
    private void showMoodStatisticsFromDatabase(List<MoodEntity> allMoods, int totalCount) {
        Map<String, Integer> moodCounts = new HashMap<>();

        for (MoodEntity entry : allMoods) {
            String mood = entry.getMoodType();
            if (!mood.isEmpty()) {
                moodCounts.put(mood, moodCounts.getOrDefault(mood, 0) + 1);
            }
        }

        StringBuilder statsText = new StringBuilder();
        statsText.append("Total entries: ").append(totalCount).append("\n\n");

        String mostCommonMood = "";
        int maxCount = 0;
        for (Map.Entry<String, Integer> entry : moodCounts.entrySet()) {
            if (entry.getValue() > maxCount) {
                maxCount = entry.getValue();
                mostCommonMood = entry.getKey();
            }
        }

        if (!mostCommonMood.isEmpty()) {
            String emoji = moodEmojis.get(mostCommonMood);
            String label = moodLabels.get(mostCommonMood);
            statsText.append("Most common mood: ")
                    .append(emoji).append(" ")
                    .append(label).append(" (")
                    .append(maxCount).append(" times)");
        }

        tvMoodStats.setText(statsText.toString());
        cardMoodStats.setVisibility(View.VISIBLE);
    }

    private void showNoHistory() {
        cardNoHistory.setVisibility(View.VISIBLE);
        cardMoodStats.setVisibility(View.GONE);
    }
}