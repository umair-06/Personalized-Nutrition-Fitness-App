package com.example.nutritionandfitnessgoals;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

public class MealLogging extends AppCompatActivity {

    private EditText editTextCalories;
    private EditText editTextCarbohydrates;
    private EditText editTextProteins;
    private EditText editTextFats;
    private EditText editTextWeekDay;
    private DatabaseReference userDailyIntakeRef;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_meal_entry);

        Button btnShowWeeklySummary = findViewById(R.id.btnWeeklysummary);
        btnShowWeeklySummary.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                calculateWeeklySummary();
            }
        });

        // Initialize Firebase Database reference
        FirebaseUser currentUser = FirebaseAuth.getInstance().getCurrentUser();
        if (currentUser != null) {
            String userId = currentUser.getUid();
            userDailyIntakeRef = FirebaseDatabase.getInstance().getReference().child("users").child(userId).child("daily_intake");
        }

        // Initialize views
        editTextCalories = findViewById(R.id.editTextCalories);
        editTextCarbohydrates = findViewById(R.id.editTextCarbohydrates);
        editTextProteins = findViewById(R.id.editTextProteins);
        editTextFats = findViewById(R.id.editTextFats);
        editTextWeekDay = findViewById(R.id.txtWeekDay);

        Button buttonLogMeal = findViewById(R.id.buttonLogMeal);
        buttonLogMeal.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                logMeal();
            }
        });

        Button btnDisplay = findViewById(R.id.btnshowsumary);
        btnDisplay.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                startActivity(new Intent(MealLogging.this, NutritionalIntakeActivity.class));
            }
        });
    }

    private void logMeal() {
        // Get input values
        int calories = Integer.parseInt(editTextCalories.getText().toString());
        int carbohydrates = Integer.parseInt(editTextCarbohydrates.getText().toString());
        int proteins = Integer.parseInt(editTextProteins.getText().toString());
        int fats = Integer.parseInt(editTextFats.getText().toString());
        String selectedWeekDay = editTextWeekDay.getText().toString();

        // Save meal data to Firebase Realtime Database
        DatabaseReference dailyIntakeRef = userDailyIntakeRef.child(selectedWeekDay); // Reference to the selected weekday

        // Create a new DailyIntake object to save the meal data
        DailyIntake meal = new DailyIntake();
        meal.setCalories(calories);
        meal.setCarbohydrates(carbohydrates);
        meal.setProteins(proteins);
        meal.setFats(fats);

        // Save the DailyIntake object to Firebase
        dailyIntakeRef.setValue(meal);

        // Notify the user that the meal has been logged
        Toast.makeText(MealLogging.this, "Meal logged successfully", Toast.LENGTH_SHORT).show();
    }

    private void calculateWeeklySummary() {
        DatabaseReference weeklySummaryRef = userDailyIntakeRef; // Assuming userDailyIntakeRef points to the weekly summary node in Firebase

        weeklySummaryRef.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot dataSnapshot) {
                int totalCalories = 0;
                int totalProteins = 0;
                int totalCarbs = 0;
                int totalFats = 0;

                for (DataSnapshot daySnapshot : dataSnapshot.getChildren()) {
                    DailyIntake dailyIntake = daySnapshot.getValue(DailyIntake.class);
                    if (dailyIntake != null) {
                        totalCalories += dailyIntake.getCalories();
                        totalProteins += dailyIntake.getProteins();
                        totalCarbs += dailyIntake.getCarbohydrates();
                        totalFats += dailyIntake.getFats();
                    }
                }

                // Show the dialog with the weekly summary
                showWeeklySummaryDialog(totalCalories, totalProteins, totalCarbs, totalFats);
            }

            private void showWeeklySummaryDialog(int totalCalories, int totalProteins, int totalCarbs, int totalFats) {
                AlertDialog.Builder builder = new AlertDialog.Builder(MealLogging.this);
                View dialogView = getLayoutInflater().inflate(R.layout.weekly_summary_dialogue, null);
                TextView textViewWeeklySummary = dialogView.findViewById(R.id.textViewWeeklySummary);

                // Display the weekly summary in the dialog
                String summaryText = "Weekly Summary:\n\nTotal Calories: " + totalCalories +
                        "\nTotal Proteins: " + totalProteins +
                        "\nTotal Carbs: " + totalCarbs +
                        "\nTotal Fats: " + totalFats;
                textViewWeeklySummary.setText(summaryText);

                builder.setView(dialogView);
                builder.setPositiveButton("OK", null); // Optional button

                AlertDialog dialog = builder.create();
                dialog.show();
            }

            @Override
            public void onCancelled(@NonNull DatabaseError databaseError) {
                // Handle error
            }
        });
    }
}
