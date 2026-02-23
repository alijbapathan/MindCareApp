package com.mindcare.moodtracker;
import android.animation.ObjectAnimator;



import android.animation.ValueAnimator;



import android.media.MediaPlayer;



import android.os.Bundle;



import android.os.CountDownTimer;



import android.view.View;



import android.view.animation.LinearInterpolator;



import android.widget.Button;



import android.widget.TextView;







import androidx.appcompat.app.AppCompatActivity;







import com.mindcare.moodtracker.R;







import java.util.Random;







/**



 * RelaxationActivity - Provides relaxation tools for stress relief



 * Features:



 * - Daily motivational quotes



 * - Relaxing background music player



 * - Breathing exercise with timer and animation



 * - Visual breathing guidance



 */



public class RelaxationActivity extends AppCompatActivity {







// UI Components



    private TextView tvDailyQuote;



    private Button btnPlayMusic, btnStopMusic;



    private Button btnStartBreathing, btnStopBreathing;



    private TextView tvBreathingInstruction, tvBreathingTimer;



    private View breathingCircle;







// Media and Animation



    private MediaPlayer mediaPlayer;



    private CountDownTimer breathingTimer;



    private ObjectAnimator breathingAnimator;



    private boolean isMusicPlaying = false;



    private boolean isBreathingActive = false;







// Breathing exercise constants



    private static final int BREATHING_CYCLE_DURATION = 8000; // 8 seconds total



    private static final int INHALE_DURATION = 4000; // 4 seconds inhale



    private static final int EXHALE_DURATION = 4000; // 4 seconds exhale







// Motivational quotes array



    private final String[] motivationalQuotes = {



            "Take time to make your soul happy. 🌸",



            "Breathe in peace, breathe out stress. ✨",



            "You are stronger than you think. 💪",



            "This too shall pass. Everything is temporary. 🌈",



            "Be kind to yourself. You're doing great. 🌺",



            "Focus on progress, not perfection. 🌟",



            "Your mental health matters. Take care of yourself. 💚",



            "Every deep breath is a step towards calmness. 🍃",



            "You deserve peace and happiness. 🦋",



            "Small steps every day lead to big changes. 🌱",



            "It's okay to rest. You don't have to be productive all the time. 🌙",



            "You are enough, just as you are. 💎"



    };







    @Override



    protected void onCreate(Bundle savedInstanceState) {



        super.onCreate(savedInstanceState);



        setContentView(R.layout.activity_relaxation);







// Initialize UI components



        initializeViews();







// Set up click listeners



        setupClickListeners();







// Display random quote



        displayRandomQuote();



    }







    /**



     * Initialize all UI components



     */



    private void initializeViews() {



        tvDailyQuote = findViewById(R.id.tvDailyQuote);



        btnPlayMusic = findViewById(R.id.btnPlayMusic);



        btnStopMusic = findViewById(R.id.btnStopMusic);



        btnStartBreathing = findViewById(R.id.btnStartBreathing);



        btnStopBreathing = findViewById(R.id.btnStopBreathing);



        tvBreathingInstruction = findViewById(R.id.tvBreathingInstruction);



        tvBreathingTimer = findViewById(R.id.tvBreathingTimer);



        breathingCircle = findViewById(R.id.breathingCircle);



    }







    /**



     * Set up click listeners for all buttons



     */



    private void setupClickListeners() {



// Music controls



        btnPlayMusic.setOnClickListener(v -> playRelaxingMusic());



        btnStopMusic.setOnClickListener(v -> stopRelaxingMusic());







// Breathing exercise controls



        btnStartBreathing.setOnClickListener(v -> startBreathingExercise());



        btnStopBreathing.setOnClickListener(v -> stopBreathingExercise());



    }







    /**



     * Display a random motivational quote



     */



    private void displayRandomQuote() {



        Random random = new Random();



        int quoteIndex = random.nextInt(motivationalQuotes.length);



        tvDailyQuote.setText(motivationalQuotes[quoteIndex]);



    }







    /**



     * Play relaxing background music



     */



    private void playRelaxingMusic() {



        try {



            if (mediaPlayer == null) {



// Note: In a real app, you would place relax_music.mp3 in res/raw/



// For this example, we'll use a system notification sound as fallback



                mediaPlayer = MediaPlayer.create(this, R.raw.relax_music);







                if (mediaPlayer == null) {



// Fallback if music file not found



                    showMusicNotAvailable();



                    return;



                }







                mediaPlayer.setLooping(true);



                mediaPlayer.setOnCompletionListener(mp -> {



                    isMusicPlaying = false;



                    updateMusicControls();



                });



            }







            mediaPlayer.start();



            isMusicPlaying = true;



            updateMusicControls();







        } catch (Exception e) {



            showMusicNotAvailable();



        }



    }







    /**



     * Stop relaxing background music



     */



    private void stopRelaxingMusic() {



        if (mediaPlayer != null && isMusicPlaying) {



            mediaPlayer.pause();



            isMusicPlaying = false;



            updateMusicControls();



        }



    }







    /**



     * Show message when music is not available



     */



    private void showMusicNotAvailable() {



        tvDailyQuote.setText("🎵 Relaxing music feature coming soon! For now, try the breathing exercise below. 🧘");



    }







    /**



     * Update music control button visibility



     */



    private void updateMusicControls() {



        if (isMusicPlaying) {



            btnPlayMusic.setVisibility(View.GONE);



            btnStopMusic.setVisibility(View.VISIBLE);



        } else {



            btnPlayMusic.setVisibility(View.VISIBLE);



            btnStopMusic.setVisibility(View.GONE);



        }



    }







    /**



     * Start breathing exercise with timer and animation



     */



    private void startBreathingExercise() {



        if (isBreathingActive) return;







        isBreathingActive = true;



        updateBreathingControls();







// Start breathing cycle



        startBreathingCycle();



    }







    /**



     * Stop breathing exercise



     */



    private void stopBreathingExercise() {



        isBreathingActive = false;







// Stop timer and animation



        if (breathingTimer != null) {



            breathingTimer.cancel();



        }



        if (breathingAnimator != null) {



            breathingAnimator.cancel();



        }







// Reset UI



        tvBreathingInstruction.setText(getString(R.string.breathing_prepare));



        tvBreathingTimer.setVisibility(View.GONE);



        updateBreathingControls();



    }







    /**



     * Start a complete breathing cycle



     */



    private void startBreathingCycle() {



        if (!isBreathingActive) return;







// Inhale phase



        tvBreathingInstruction.setText(getString(R.string.breathing_inhale));



        tvBreathingTimer.setVisibility(View.VISIBLE);







// Animate circle expanding (inhale)



        breathingAnimator = ObjectAnimator.ofFloat(breathingCircle, "scaleX", 1.0f, 1.5f);



        breathingAnimator.setDuration(INHALE_DURATION);



        breathingAnimator.setInterpolator(new LinearInterpolator());







        ObjectAnimator scaleY = ObjectAnimator.ofFloat(breathingCircle, "scaleY", 1.0f, 1.5f);



        scaleY.setDuration(INHALE_DURATION);



        scaleY.setInterpolator(new LinearInterpolator());







        breathingAnimator.start();



        scaleY.start();







// Inhale timer



        breathingTimer = new CountDownTimer(INHALE_DURATION, 1000) {



            @Override



            public void onTick(long millisUntilFinished) {



                int secondsLeft = (int) (millisUntilFinished / 1000) + 1;



                tvBreathingTimer.setText(String.valueOf(secondsLeft));



            }







            @Override



            public void onFinish() {



                if (isBreathingActive) {



                    startExhalePhase();



                }



            }



        }.start();



    }







    /**



     * Start exhale phase of breathing cycle



     */



    private void startExhalePhase() {



        if (!isBreathingActive) return;







// Exhale phase



        tvBreathingInstruction.setText(getString(R.string.breathing_exhale));







// Animate circle contracting (exhale)



        breathingAnimator = ObjectAnimator.ofFloat(breathingCircle, "scaleX", 1.5f, 1.0f);



        breathingAnimator.setDuration(EXHALE_DURATION);



        breathingAnimator.setInterpolator(new LinearInterpolator());







        ObjectAnimator scaleY = ObjectAnimator.ofFloat(breathingCircle, "scaleY", 1.5f, 1.0f);



        scaleY.setDuration(EXHALE_DURATION);



        scaleY.setInterpolator(new LinearInterpolator());







        breathingAnimator.start();



        scaleY.start();







// Exhale timer



        breathingTimer = new CountDownTimer(EXHALE_DURATION, 1000) {



            @Override



            public void onTick(long millisUntilFinished) {



                int secondsLeft = (int) (millisUntilFinished / 1000) + 1;



                tvBreathingTimer.setText(String.valueOf(secondsLeft));



            }







            @Override



            public void onFinish() {



                if (isBreathingActive) {



// Start next cycle



                    startBreathingCycle();



                }



            }



        }.start();



    }







    /**



     * Update breathing control button visibility



     */



    private void updateBreathingControls() {



        if (isBreathingActive) {



            btnStartBreathing.setVisibility(View.GONE);



            btnStopBreathing.setVisibility(View.VISIBLE);



        } else {



            btnStartBreathing.setVisibility(View.VISIBLE);



            btnStopBreathing.setVisibility(View.GONE);



        }



    }







    @Override



    protected void onPause() {



        super.onPause();



// Pause music when activity is paused



        if (isMusicPlaying && mediaPlayer != null) {



            mediaPlayer.pause();



        }



    }







    @Override



    protected void onResume() {



        super.onResume();



// Resume music if it was playing



        if (isMusicPlaying && mediaPlayer != null) {



            mediaPlayer.start();



        }



    }







    @Override



    protected void onDestroy() {



        super.onDestroy();



// Clean up resources



        if (mediaPlayer != null) {



            mediaPlayer.release();



            mediaPlayer = null;



        }



        if (breathingTimer != null) {



            breathingTimer.cancel();



        }



        if (breathingAnimator != null) {



            breathingAnimator.cancel();



        }



    }


}