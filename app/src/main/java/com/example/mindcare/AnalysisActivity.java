package com.mindcare.moodtracker;

// Removed: import android.content.SharedPreferences; // No longer needed for saving

import android.Manifest;
import android.content.pm.PackageManager;
import android.os.Bundle;
import android.util.Size;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.camera.core.CameraSelector;
import androidx.camera.core.ImageAnalysis;
import androidx.camera.core.Preview;
import androidx.camera.lifecycle.ProcessCameraProvider;
import androidx.camera.view.PreviewView;
import androidx.cardview.widget.CardView;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

import com.google.common.util.concurrent.ListenableFuture;
import com.google.mlkit.vision.common.InputImage;
import com.google.mlkit.vision.face.Face;
import com.google.mlkit.vision.face.FaceDetection;
import com.google.mlkit.vision.face.FaceDetector;
import com.google.mlkit.vision.face.FaceDetectorOptions;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class AnalysisActivity extends AppCompatActivity {

    private PreviewView viewFinder;
    private TextView tvPredictedMood;
    private Button btnCaptureMood;
    private CardView cardSavePrompt;
    private Button btnSaveYes, btnSaveNo;

    private ExecutorService cameraExecutor;
    private AppDatabase db; // NEW: Database Instance
    private static final int REQUEST_CAMERA_PERMISSION = 1001;

    // Removed: SharedPreferences Constants

    private String currentPredictedMoodType = "neutral";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_analysis);

        // NEW: Initialize Database
        db = AppDatabase.getDatabase(this);

        viewFinder = findViewById(R.id.viewFinder);
        tvPredictedMood = findViewById(R.id.tvPredictedMood);
        btnCaptureMood = findViewById(R.id.btnCaptureMood);
        cardSavePrompt = findViewById(R.id.cardResult);
        btnSaveYes = findViewById(R.id.btnResultYes);
        btnSaveNo = findViewById(R.id.btnResultNo);

        cameraExecutor = Executors.newSingleThreadExecutor();
        setupClickListeners();

        if (ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA)
                == PackageManager.PERMISSION_GRANTED) {
            bindCameraUseCases();
        } else {
            ActivityCompat.requestPermissions(this,
                    new String[]{Manifest.permission.CAMERA}, REQUEST_CAMERA_PERMISSION);
        }
    }

    private void setupClickListeners() {
        btnCaptureMood.setOnClickListener(v -> {
            if (currentPredictedMoodType.isEmpty() || currentPredictedMoodType.equals("neutral")) {
                Toast.makeText(this, "Please face the camera with a clear expression.", Toast.LENGTH_SHORT).show();
                return;
            }

            TextView promptText = cardSavePrompt.findViewById(R.id.tvSavePrompt);
            promptText.setText("Save your predicted mood as " + mapMoodToLabel(currentPredictedMoodType) + "?");

            btnCaptureMood.setVisibility(View.GONE);
            cardSavePrompt.setVisibility(View.VISIBLE);
            tvPredictedMood.setVisibility(View.GONE);
        });

        btnSaveYes.setOnClickListener(v -> savePredictedMood());
        btnSaveNo.setOnClickListener(v -> finish());
    }

    private void bindCameraUseCases() {
        ListenableFuture<ProcessCameraProvider> cameraProviderFuture =
                ProcessCameraProvider.getInstance(this);

        // ... (rest of the bindCameraUseCases method is the same) ...
        cameraProviderFuture.addListener(() -> {
            try {
                ProcessCameraProvider cameraProvider = cameraProviderFuture.get();
                CameraSelector cameraSelector = CameraSelector.DEFAULT_FRONT_CAMERA;

                Preview preview = new Preview.Builder().build();
                preview.setSurfaceProvider(viewFinder.getSurfaceProvider());

                ImageAnalysis imageAnalysis = new ImageAnalysis.Builder()
                        .setTargetResolution(new Size(480, 360))
                        .setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST)
                        .build();

                FaceDetectorOptions options =
                        new FaceDetectorOptions.Builder()
                                .setPerformanceMode(FaceDetectorOptions.PERFORMANCE_MODE_FAST)
                                .setClassificationMode(FaceDetectorOptions.CLASSIFICATION_MODE_ALL)
                                .build();

                FaceDetector detector = FaceDetection.getClient(options);

                imageAnalysis.setAnalyzer(cameraExecutor, imageProxy -> {
                    @androidx.camera.core.ExperimentalGetImage
                    android.media.Image mediaImage = imageProxy.getImage();

                    if (mediaImage != null) {
                        InputImage image = InputImage.fromMediaImage(mediaImage, imageProxy.getImageInfo().getRotationDegrees());

                        detector.process(image)
                                .addOnSuccessListener(this::processFaces)
                                .addOnCompleteListener(task -> imageProxy.close());
                    } else {
                        imageProxy.close();
                    }
                });

                cameraProvider.unbindAll();
                cameraProvider.bindToLifecycle(this, cameraSelector, preview, imageAnalysis);

            } catch (ExecutionException | InterruptedException e) {
                Toast.makeText(this, "Camera setup failed.", Toast.LENGTH_SHORT).show();
            }
        }, ContextCompat.getMainExecutor(this));
    }

    private void processFaces(List<Face> faces) {
        if (faces.isEmpty()) {
            currentPredictedMoodType = "neutral";
            runOnUiThread(() -> tvPredictedMood.setText("Live Mood: No Face Detected"));
            return;
        }

        Face face = faces.get(0);
        Float smileProb = face.getSmilingProbability();
        String moodType;

        if (smileProb != null) {
            // Mapping probability to your 5 moods
            if (smileProb > 0.8) {
                moodType = "very_happy";
            } else if (smileProb > 0.4) {
                moodType = "happy";
            } else if (smileProb > 0.1) {
                moodType = "neutral";
            } else {
                moodType = "sad";
            }
        } else {
            moodType = "neutral";
        }

        currentPredictedMoodType = moodType;
        runOnUiThread(() -> {
            if(cardSavePrompt.getVisibility() != View.VISIBLE) {
                tvPredictedMood.setText("Live Mood: " + mapMoodToLabel(currentPredictedMoodType));
            }
        });
    }

    private String mapMoodToLabel(String moodType) {
        switch (moodType) {
            case "very_happy": return "😃 Very Happy";
            case "happy": return "🙂 Happy";
            case "neutral": return "😐 Neutral";
            case "sad": return "😟 Sad";
            case "very_sad": return "😭 Very Sad";
            default: return "😐 Unknown";
        }
    }

    /**
     * SAVING LOGIC REWRITTEN: Now saves data to Room Database.
     */
    private void savePredictedMood() {
        if (currentPredictedMoodType.isEmpty() || currentPredictedMoodType.equals("neutral")) {
            Toast.makeText(this, "Please express a mood for better tracking.", Toast.LENGTH_SHORT).show();
            return;
        }

        // 1. Prepare data
        String currentDate = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(new Date());
        String note = "Captured via Live Face Analysis.";
        String triggersString = "face_analysis";

        // 2. Create the Entity object
        // This requires MoodEntity, AppDatabase, and MoodDao to be correctly set up.
        MoodEntity newEntry = new MoodEntity(
                currentPredictedMoodType,
                currentDate,
                note,
                triggersString
        );

        // 3. Save to database using DAO
        db.moodDao().insert(newEntry);

        Toast.makeText(this, mapMoodToLabel(currentPredictedMoodType) + " saved to history!", Toast.LENGTH_LONG).show();
        finish();
    }


    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == REQUEST_CAMERA_PERMISSION) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                bindCameraUseCases();
            } else {
                Toast.makeText(this, "Camera permission required to use this feature.", Toast.LENGTH_SHORT).show();
                finish();
            }
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        cameraExecutor.shutdown();
    }
}