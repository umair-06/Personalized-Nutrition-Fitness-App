package com.example.nutritionandfitnessgoals;

import android.os.Bundle;
import android.text.TextUtils;
import android.widget.*;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.*;
import com.jjoe64.graphview.GraphView;
import com.jjoe64.graphview.helper.DateAsXAxisLabelFormatter;
import com.jjoe64.graphview.series.DataPoint;
import com.jjoe64.graphview.series.LineGraphSeries;
import java.text.SimpleDateFormat;
import java.util.*;

public class TrackingUserWeightActivity extends AppCompatActivity {

    private GraphView weightGraph, caloriesGraph, performanceGraph;
    private EditText weightInput, caloriesInput, performanceInput;
    private Button saveButton;
    private TextView feedbackText;

    private DatabaseReference userDataRef;
    private FirebaseAuth mAuth;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_user_weight_tracking);

        weightGraph = findViewById(R.id.weight_graph);
        caloriesGraph = findViewById(R.id.calories_graph);
        performanceGraph = findViewById(R.id.performance_graph);

        weightInput = findViewById(R.id.edit_text_weight);
        caloriesInput = findViewById(R.id.edit_text_calories);
        performanceInput = findViewById(R.id.edit_text_performance);
        saveButton = findViewById(R.id.btn_add_progress);
        feedbackText = findViewById(R.id.text_feedback);

        mAuth = FirebaseAuth.getInstance();
        FirebaseUser currentUser = mAuth.getCurrentUser();
        String userId = currentUser != null ? currentUser.getUid() : null;

        if (userId != null) {
            userDataRef = FirebaseDatabase.getInstance().getReference().child("users").child(userId).child("progressTracking");
        }

        saveButton.setOnClickListener(v -> saveProgress());
        loadProgressData();
    }

    private void saveProgress() {
        String weight = weightInput.getText().toString().trim();
        String calories = caloriesInput.getText().toString().trim();
        String performance = performanceInput.getText().toString().trim();

        if (TextUtils.isEmpty(weight) || TextUtils.isEmpty(calories) || TextUtils.isEmpty(performance)) {
            Toast.makeText(this, "Please fill all fields", Toast.LENGTH_SHORT).show();
            return;
        }

        Date now = new Date();
        String currentDate = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(now);
        long timestamp = now.getTime();

        Map<String, Object> data = new HashMap<>();
        data.put("weight", weight);
        data.put("calories", calories);
        data.put("performance", performance);
        data.put("date", currentDate);
        data.put("timestamp", timestamp);

        userDataRef.push().setValue(data);
        Toast.makeText(this, "Progress saved", Toast.LENGTH_SHORT).show();

        weightInput.getText().clear();
        caloriesInput.getText().clear();
        performanceInput.getText().clear();
    }

    private void loadProgressData() {
        userDataRef.orderByChild("timestamp").addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                List<DataPoint> weightPoints = new ArrayList<>();
                List<DataPoint> caloriesPoints = new ArrayList<>();
                List<DataPoint> performancePoints = new ArrayList<>();

                List<Float> weightTrend = new ArrayList<>();
                List<Float> performanceTrend = new ArrayList<>();

                for (DataSnapshot child : snapshot.getChildren()) {
                    try {
                        Long timestamp = child.child("timestamp").getValue(Long.class);
                        float weight = Float.parseFloat(child.child("weight").getValue(String.class));
                        float calories = Float.parseFloat(child.child("calories").getValue(String.class));
                        float performance = Float.parseFloat(child.child("performance").getValue(String.class));

                        if (timestamp != null) {
                            weightPoints.add(new DataPoint(timestamp, weight));
                            caloriesPoints.add(new DataPoint(timestamp, calories));
                            performancePoints.add(new DataPoint(timestamp, performance));

                            weightTrend.add(weight);
                            performanceTrend.add(performance);
                        }
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                }

                plotGraph(weightGraph, weightPoints, "Weight (kg)");
                plotGraph(caloriesGraph, caloriesPoints, "Calories");
                plotGraph(performanceGraph, performancePoints, "Performance");

                showFeedback(weightTrend, performanceTrend);
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Toast.makeText(TrackingUserWeightActivity.this, "Failed to load data", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void showFeedback(List<Float> weightTrend, List<Float> performanceTrend) {
        StringBuilder feedback = new StringBuilder();

        if (weightTrend.size() >= 2) {
            float change = weightTrend.get(weightTrend.size() - 1) - weightTrend.get(0);
            if (change < -2) {
                feedback.append("Great job! You've lost weight. Keep it up!\n");
            } else if (change > 2) {
                feedback.append("Your weight has increased. Consider reviewing your diet and exercise.\n");
            } else {
                feedback.append("Your weight is stable. Stay consistent!\n");
            }
        }

        if (performanceTrend.size() >= 2) {
            float perfChange = performanceTrend.get(performanceTrend.size() - 1) - performanceTrend.get(0);
            if (perfChange > 2) {
                feedback.append("Your performance is improving. Awesome progress!\n");
            } else if (perfChange < -2) {
                feedback.append("Performance is dropping. Stay motivated and get enough rest.\n");
            } else {
                feedback.append("Performance is steady. Keep working on your goals.\n");
            }
        }

        feedbackText.setText(feedback.toString().trim());
    }

    private void plotGraph(GraphView graph, List<DataPoint> dataPoints, String title) {
        graph.removeAllSeries();
        if (dataPoints.isEmpty()) return;

        LineGraphSeries<DataPoint> series = new LineGraphSeries<>(dataPoints.toArray(new DataPoint[0]));
        series.setDrawDataPoints(true);
        series.setColor(getResources().getColor(android.R.color.holo_blue_dark));
        graph.addSeries(series);

        graph.setTitle(title);
        graph.getGridLabelRenderer().setLabelFormatter(new DateAsXAxisLabelFormatter(this));
        graph.getGridLabelRenderer().setNumHorizontalLabels(3);
        graph.getGridLabelRenderer().setHorizontalAxisTitle("Date");
        graph.getGridLabelRenderer().setVerticalAxisTitle(title);

        graph.getViewport().setMinX(dataPoints.get(0).getX());
        graph.getViewport().setMaxX(dataPoints.get(dataPoints.size() - 1).getX());
        graph.getViewport().setXAxisBoundsManual(true);
        graph.getViewport().setScrollable(true);
    }
}
