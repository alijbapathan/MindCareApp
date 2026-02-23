package com.mindcare.moodtracker;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

// Defines the database table named "mood_table"
@Entity(tableName = "mood_table")
public class MoodEntity {

    // Auto-generated ID serves as the Primary Key for each entry
    @PrimaryKey(autoGenerate = true)
    public int id;

    // Data fields corresponding to your existing SharedPreferences keys
    public String moodType;     // e.g., "very_happy"
    public String date;         // e.g., "2025-10-05"
    public String note;         // Journal Note
    public String triggers;     // Comma-separated list of triggers

    // Constructor to create a new entry before saving
    public MoodEntity(String moodType, String date, String note, String triggers) {
        this.moodType = moodType;
        this.date = date;
        this.note = note;
        this.triggers = triggers;
    }

    // Getter methods (required for Room to function properly, especially if using Kotlin)
    public int getId() { return id; }
    public String getMoodType() { return moodType; }
    public String getDate() { return date; }
    public String getNote() { return note; }
    public String getTriggers() { return triggers; }

    // NOTE: You will need to remove your old, simple MoodEntry inner class from HistoryActivity.java later.
}