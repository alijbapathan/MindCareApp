package com.mindcare.moodtracker;

import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;
import android.content.Context;

// Define the entities (tables) and the database version
@Database(entities = {MoodEntity.class}, version = 1, exportSchema = false)
public abstract class AppDatabase extends RoomDatabase {

    public abstract MoodDao moodDao();

    private static volatile AppDatabase INSTANCE;

    // Singleton pattern to ensure only one database connection exists at a time
    public static AppDatabase getDatabase(final Context context) {
        if (INSTANCE == null) {
            synchronized (AppDatabase.class) {
                if (INSTANCE == null) {
                    INSTANCE = Room.databaseBuilder(context.getApplicationContext(),
                                    AppDatabase.class, "mindcare_database") // Database name
                            // Allowing main thread queries for simplicity (good for micro-projects)
                            .allowMainThreadQueries()
                            .fallbackToDestructiveMigration() // Simple migration strategy
                            .build();
                }
            }
        }
        return INSTANCE;
    }
}