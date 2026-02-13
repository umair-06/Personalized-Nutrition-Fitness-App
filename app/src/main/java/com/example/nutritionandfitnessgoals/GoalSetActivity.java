package com.example.nutritionandfitnessgoals;

import android.os.Bundle;
import android.view.View;
import android.widget.*;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.*;

public class GoalSetActivity extends AppCompatActivity {

    private EditText editTextCalories, editTextCarbs, editTextProteins, editTextFats;
    private CheckBox checkBoxVegetarian, checkBoxGlutenFree;
    private Button buttonSaveGoals;
    private Spinner spinnerFitnessGoal;
    private String selectedFitnessGoal = "Weight Loss"; // Default

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_goal_set_acitivity);

        editTextCalories = findViewById(R.id.editTextCalories);
        editTextCarbs = findViewById(R.id.editTextCarbs);
        editTextProteins = findViewById(R.id.editTextProteins);
        editTextFats = findViewById(R.id.editTextFats);
        checkBoxVegetarian = findViewById(R.id.checkBoxVegetarian);
        checkBoxGlutenFree = findViewById(R.id.checkBoxGlutenFree);
        buttonSaveGoals = findViewById(R.id.buttonSaveGoals);
        spinnerFitnessGoal = findViewById(R.id.spinnerFitnessGoal);

        spinnerFitnessGoal.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                selectedFitnessGoal = parent.getItemAtPosition(position).toString();
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
                selectedFitnessGoal = "Weight Loss";
            }
        });

        buttonSaveGoals.setOnClickListener(v -> saveDietaryGoals());

        retrieveAndSetDietaryGoals();
    }

    private void retrieveAndSetDietaryGoals() {
        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
        if (user != null) {
            String uid = user.getUid();
            DatabaseReference ref = FirebaseDatabase.getInstance()
                    .getReference("users")
                    .child(uid)
                    .child("MyGoals");

            ref.addValueEventListener(new ValueEventListener() {
                @Override
                public void onDataChange(@NonNull DataSnapshot snapshot) {
                    clearEditTextFields();

                    for (DataSnapshot goalSnap : snapshot.getChildren()) {
                        UserDietryGoals goal = goalSnap.getValue(UserDietryGoals.class);
                        if (goal != null) {
                            editTextCalories.setText(goal.getCalories());
                            editTextCarbs.setText(goal.getCarbs());
                            editTextProteins.setText(goal.getProteins());
                            editTextFats.setText(goal.getFats());
                            checkBoxVegetarian.setChecked(goal.isVegetarian());
                            checkBoxGlutenFree.setChecked(goal.isGlutenFree());

                            selectedFitnessGoal = goal.getFitnessGoal();
                            ArrayAdapter<CharSequence> adapter = ArrayAdapter.createFromResource(
                                    GoalSetActivity.this,
                                    R.array.fitness_goals,
                                    android.R.layout.simple_spinner_item
                            );
                            adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
                            spinnerFitnessGoal.setAdapter(adapter);

                            int spinnerPosition = adapter.getPosition(selectedFitnessGoal);
                            spinnerFitnessGoal.setSelection(spinnerPosition);
                        }
                    }
                }

                @Override
                public void onCancelled(@NonNull DatabaseError error) {
                    Toast.makeText(GoalSetActivity.this, "Error: " + error.getMessage(), Toast.LENGTH_SHORT).show();
                }
            });
        }
    }

    private void clearEditTextFields() {
        editTextCalories.setText("");
        editTextCarbs.setText("");
        editTextProteins.setText("");
        editTextFats.setText("");
    }

    private void saveDietaryGoals() {
        String calories = editTextCalories.getText().toString().trim();
        String carbs = editTextCarbs.getText().toString().trim();
        String proteins = editTextProteins.getText().toString().trim();
        String fats = editTextFats.getText().toString().trim();
        boolean vegetarian = checkBoxVegetarian.isChecked();
        boolean glutenFree = checkBoxGlutenFree.isChecked();

        if (calories.isEmpty() || carbs.isEmpty() || proteins.isEmpty() || fats.isEmpty()) {
            Toast.makeText(this, "Please fill in all fields.", Toast.LENGTH_SHORT).show();
            return;
        }

        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
        if (user != null) {
            String uid = user.getUid();
            String key = FirebaseDatabase.getInstance().getReference().push().getKey();

            UserDietryGoals goal = new UserDietryGoals(
                    calories, carbs, proteins, fats, vegetarian, glutenFree, selectedFitnessGoal
            );

            DatabaseReference ref = FirebaseDatabase.getInstance().getReference("users")
                    .child(uid)
                    .child("MyGoals")
                    .child(key);

            ref.setValue(goal).addOnCompleteListener(task -> {
                if (task.isSuccessful()) {
                    Toast.makeText(this, "Goals saved successfully!", Toast.LENGTH_SHORT).show();
                    showSuggestedGoalsDialog(
                            Integer.parseInt(calories),
                            Integer.parseInt(carbs),
                            Integer.parseInt(proteins),
                            Integer.parseInt(fats)
                    );
                } else {
                    Toast.makeText(this, "Failed to save goals.", Toast.LENGTH_SHORT).show();
                }
            });
        }
    }

    private void showSuggestedGoalsDialog(int cal, int carb, int protein, int fat) {
        String routine;

        switch (selectedFitnessGoal) {
            case "Weight Loss":
                routine = "- Cardio (30 min daily)\n- HIIT (3x/week)\n- Yoga or Pilates (2x/week)";
                break;
            case "Muscle Gain":
                routine = "- Strength Training (5x/week)\n- Protein-Rich Diet\n- Rest Days (2/week)";
                break;
            case "Endurance":
                routine = "- Cardio (45 min, 4x/week)\n- Circuit Training\n- Flexibility Workouts";
                break;
            default:
                routine = "- General Fitness Plan";
        }

        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Goals Saved Successfully!");
        builder.setMessage("Selected Fitness Goal: " + selectedFitnessGoal +
                "\n\nNutrition Goals:\n- Calories: " + cal +
                "\n- Carbs: " + carb +
                "\n- Proteins: " + protein +
                "\n- Fats: " + fat +
                "\n\nSuggested Routine:\n" + routine);
        builder.setPositiveButton("OK", null);
        builder.show();
    }
}
