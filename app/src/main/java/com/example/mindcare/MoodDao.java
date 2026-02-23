package com.mindcare.moodtracker;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;

import java.util.List;

@Dao
public interface MoodDao {

    // Method to insert a new mood entry into the database
    @Insert
    void insert(com.mindcare.moodtracker.MoodEntity mood);

    // Query to fetch ALL mood entries, ordered by ID (latest entry first)
    @Query("SELECT * FROM mood_table ORDER BY id DESC")
    List<com.mindcare.moodtracker.MoodEntity> getAllMoods();

    // Query to get the total count of entries
    @Query("SELECT COUNT(id) FROM mood_table")
    int getMoodCount();

    // Query to get the last N entries (e.g., last 7 days)
    @Query("SELECT * FROM mood_table ORDER BY id DESC LIMIT :limitCount")
    List<com.mindcare.moodtracker.MoodEntity> getLastMoods(int limitCount);
}