package com.example.nutritionandfitnessgoals;

import android.Manifest;
import android.content.pm.PackageManager;
import android.os.Bundle;
import android.util.Log;
import android.widget.Button;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;

import com.google.android.gms.auth.api.signin.GoogleSignIn;
import com.google.android.gms.auth.api.signin.GoogleSignInAccount;
import com.google.android.gms.fitness.Fitness;
import com.google.android.gms.fitness.FitnessOptions;
import com.google.android.gms.fitness.data.*;
import com.google.android.gms.fitness.request.DataReadRequest;
import com.google.android.gms.fitness.result.DataReadResponse;

import java.util.concurrent.TimeUnit;

public class GoogleFitActivity extends AppCompatActivity {

    private static final int GOOGLE_FIT_PERMISSIONS_REQUEST_CODE = 1001;
    private static final int REQUEST_PERMISSION = 1;
    private static final String TAG = "GoogleFitActivity";

    private TextView stepsTextView, caloriesTextView, distanceTextView, durationTextView;
    private Button syncButton;
    private ProgressBar progressBar;

    private final FitnessOptions fitnessOptions = FitnessOptions.builder()
            .addDataType(DataType.TYPE_STEP_COUNT_DELTA, FitnessOptions.ACCESS_READ)
            .addDataType(DataType.AGGREGATE_STEP_COUNT_DELTA, FitnessOptions.ACCESS_READ)
            .addDataType(DataType.TYPE_CALORIES_EXPENDED, FitnessOptions.ACCESS_READ)
            .addDataType(DataType.AGGREGATE_CALORIES_EXPENDED, FitnessOptions.ACCESS_READ)
            .addDataType(DataType.TYPE_DISTANCE_DELTA, FitnessOptions.ACCESS_READ)
            .addDataType(DataType.AGGREGATE_DISTANCE_DELTA, FitnessOptions.ACCESS_READ)
            .addDataType(DataType.TYPE_MOVE_MINUTES, FitnessOptions.ACCESS_READ)
            .addDataType(DataType.AGGREGATE_MOVE_MINUTES, FitnessOptions.ACCESS_READ)
            .build();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_google_fit);

        stepsTextView = findViewById(R.id.stepsTextView);
        caloriesTextView = findViewById(R.id.caloriesTextView);
        distanceTextView = findViewById(R.id.distanceTextView);
        durationTextView = findViewById(R.id.durationTextView);
        syncButton = findViewById(R.id.syncButton);
        progressBar = findViewById(R.id.progressBar);

        syncButton.setOnClickListener(v -> readGoogleFitData());

        if (!GoogleSignIn.hasPermissions(GoogleSignIn.getLastSignedInAccount(this), fitnessOptions)) {
            GoogleSignIn.requestPermissions(
                    this,
                    GOOGLE_FIT_PERMISSIONS_REQUEST_CODE,
                    GoogleSignIn.getLastSignedInAccount(this),
                    fitnessOptions
            );
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (GoogleSignIn.hasPermissions(GoogleSignIn.getLastSignedInAccount(this), fitnessOptions)) {
            syncButton.setEnabled(true);
        } else {
            GoogleSignIn.requestPermissions(
                    this,
                    GOOGLE_FIT_PERMISSIONS_REQUEST_CODE,
                    GoogleSignIn.getLastSignedInAccount(this),
                    fitnessOptions
            );
        }
    }

    private void readGoogleFitData() {
        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACTIVITY_RECOGNITION) != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this, new String[]{Manifest.permission.ACTIVITY_RECOGNITION}, REQUEST_PERMISSION);
            return;
        }

        progressBar.setVisibility(ProgressBar.VISIBLE);

        GoogleSignInAccount account = GoogleSignIn.getAccountForExtension(this, fitnessOptions);

        long endTime = System.currentTimeMillis();
        long startTime = endTime - TimeUnit.HOURS.toMillis(48);  // Last 48 hours

        // Steps
        DataReadRequest stepsRequest = new DataReadRequest.Builder()
                .aggregate(DataType.TYPE_STEP_COUNT_DELTA, DataType.AGGREGATE_STEP_COUNT_DELTA)
                .bucketByTime(48, TimeUnit.HOURS)
                .setTimeRange(startTime, endTime, TimeUnit.MILLISECONDS)
                .build();

        Fitness.getHistoryClient(this, account)
                .readData(stepsRequest)
                .addOnSuccessListener(response -> {
                    int totalSteps = extractIntValue(response);
                    stepsTextView.setText("Steps: " + totalSteps);

                    if (totalSteps >= 10000) {
                        Toast.makeText(this, "🎉 10,000 steps badge unlocked!", Toast.LENGTH_SHORT).show();
                    }
                })
                .addOnFailureListener(e -> {
                    Log.e(TAG, "Error reading steps", e);
                    Toast.makeText(this, "Failed to read steps", Toast.LENGTH_SHORT).show();
                });

        // Calories
        DataReadRequest caloriesRequest = new DataReadRequest.Builder()
                .aggregate(DataType.TYPE_CALORIES_EXPENDED, DataType.AGGREGATE_CALORIES_EXPENDED)
                .bucketByTime(48, TimeUnit.HOURS)
                .setTimeRange(startTime, endTime, TimeUnit.MILLISECONDS)
                .build();

        Fitness.getHistoryClient(this, account)
                .readData(caloriesRequest)
                .addOnSuccessListener(response -> {
                    float calories = extractFloatValue(response);
                    caloriesTextView.setText("Calories: " + String.format("%.2f", calories));
                })
                .addOnFailureListener(e -> {
                    Log.e(TAG, "Error reading calories", e);
                    Toast.makeText(this, "Failed to read calories", Toast.LENGTH_SHORT).show();
                });

        // Distance
        DataReadRequest distanceRequest = new DataReadRequest.Builder()
                .aggregate(DataType.TYPE_DISTANCE_DELTA, DataType.AGGREGATE_DISTANCE_DELTA)
                .bucketByTime(48, TimeUnit.HOURS)
                .setTimeRange(startTime, endTime, TimeUnit.MILLISECONDS)
                .build();

        Fitness.getHistoryClient(this, account)
                .readData(distanceRequest)
                .addOnSuccessListener(response -> {
                    float distance = extractFloatValue(response);
                    distanceTextView.setText("Distance: " + String.format("%.2f m", distance));
                })
                .addOnFailureListener(e -> {
                    Log.e(TAG, "Error reading distance", e);
                    Toast.makeText(this, "Failed to read distance", Toast.LENGTH_SHORT).show();
                });

        // Move Duration
        DataReadRequest durationRequest = new DataReadRequest.Builder()
                .aggregate(DataType.TYPE_MOVE_MINUTES, DataType.AGGREGATE_MOVE_MINUTES)
                .bucketByTime(48, TimeUnit.HOURS)
                .setTimeRange(startTime, endTime, TimeUnit.MILLISECONDS)
                .build();

        Fitness.getHistoryClient(this, account)
                .readData(durationRequest)
                .addOnSuccessListener(response -> {
                    float minutes = extractFloatValue(response);
                    durationTextView.setText("Exercise Duration: " + (int) minutes + " min");
                    progressBar.setVisibility(ProgressBar.GONE);
                })
                .addOnFailureListener(e -> {
                    Log.e(TAG, "Error reading duration", e);
                    Toast.makeText(this, "Failed to read duration", Toast.LENGTH_SHORT).show();
                    progressBar.setVisibility(ProgressBar.GONE);
                });
    }

    private int extractIntValue(DataReadResponse response) {
        int value = 0;
        for (Bucket bucket : response.getBuckets()) {
            for (DataSet dataSet : bucket.getDataSets()) {
                for (DataPoint dp : dataSet.getDataPoints()) {
                    for (Field field : dp.getDataType().getFields()) {
                        value += dp.getValue(field).asInt();
                    }
                }
            }
        }
        return value;
    }

    private float extractFloatValue(DataReadResponse response) {
        float value = 0f;
        for (Bucket bucket : response.getBuckets()) {
            for (DataSet dataSet : bucket.getDataSets()) {
                for (DataPoint dp : dataSet.getDataPoints()) {
                    for (Field field : dp.getDataType().getFields()) {
                        Value fieldValue = dp.getValue(field);
                        if (fieldValue.getFormat() == Field.FORMAT_FLOAT) {
                            value += fieldValue.asFloat();
                        } else if (fieldValue.getFormat() == Field.FORMAT_INT32) {
                            value += fieldValue.asInt();
                        }
                    }
                }
            }
        }
        return value;
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        if (requestCode == REQUEST_PERMISSION && grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
            readGoogleFitData();
        }
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, android.content.Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == GOOGLE_FIT_PERMISSIONS_REQUEST_CODE) {
            readGoogleFitData();
        }
    }
}
