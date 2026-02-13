package com.example.nutritionandfitnessgoals;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.*;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import com.google.gson.Gson;
import com.google.common.reflect.TypeToken;
import java.lang.reflect.Type;
import java.util.*;

public class MealPlanActivity extends AppCompatActivity {

    private LinearLayout mealPlanLayout;
    private List<DailyMealsModel> mealPlans;
    private static final String PREFS_NAME = "MealPlanPrefs";
    private static final String KEY_MEAL_PLANS = "mealPlans";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_meal_plan);

        mealPlanLayout = findViewById(R.id.mealPlanLayout);
        mealPlans = new ArrayList<>();

        loadMealPlansFromSharedPreferences(); // Load meal plans from SharedPreferences

        showTodayMealPlanDialog(); // Show today's meal plan in dialog

        Spinner hydrationSpinner = findViewById(R.id.hydrationSpinner);
        ArrayAdapter<CharSequence> adapter = ArrayAdapter.createFromResource(this,
                R.array.hydration_options, android.R.layout.simple_spinner_item);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        hydrationSpinner.setAdapter(adapter);

        Button addMealButton = findViewById(R.id.addMealButton);
        addMealButton.setOnClickListener(v -> addMealInputs());

        Button displayPlanButton = findViewById(R.id.displayPlanButton);
        displayPlanButton.setOnClickListener(v -> displayMealPlan());
    }

    private void addMealInputs() {
        EditText dayEditText = findViewById(R.id.dayEditText);
        EditText breakfastEditText = findViewById(R.id.breakfastEditText);
        EditText lunchEditText = findViewById(R.id.lunchEditText);
        EditText dinnerEditText = findViewById(R.id.dinnerEditText);
        EditText snacksEditText = findViewById(R.id.snacksEditText);

        TimePicker breakfastTimePicker = findViewById(R.id.breakfastTimePicker);
        TimePicker lunchTimePicker = findViewById(R.id.lunchTimePicker);
        TimePicker dinnerTimePicker = findViewById(R.id.dinnerTimePicker);

        Spinner hydrationSpinner = findViewById(R.id.hydrationSpinner);
        String hydrationLevel = hydrationSpinner.getSelectedItem().toString();

        String breakfastTime = breakfastTimePicker.getCurrentHour() + ":" + breakfastTimePicker.getCurrentMinute();
        String lunchTime = lunchTimePicker.getCurrentHour() + ":" + lunchTimePicker.getCurrentMinute();
        String dinnerTime = dinnerTimePicker.getCurrentHour() + ":" + dinnerTimePicker.getCurrentMinute();

        DailyMealsModel mealPlan = new DailyMealsModel(
                dayEditText.getText().toString(),
                breakfastEditText.getText().toString(), breakfastTime,
                lunchEditText.getText().toString(), lunchTime,
                dinnerEditText.getText().toString(), dinnerTime,
                snacksEditText.getText().toString(), hydrationLevel);

        mealPlans.add(mealPlan);
        saveMealPlansToSharedPreferences();

        dayEditText.setText("");
        breakfastEditText.setText("");
        lunchEditText.setText("");
        dinnerEditText.setText("");
        snacksEditText.setText("");
    }

    private void displayMealPlan() {
        Intent intent = new Intent(MealPlanActivity.this, MealPlanCustomActivity.class);
        startActivity(intent);
    }

    private void saveMealPlansToSharedPreferences() {
        SharedPreferences sharedPreferences = getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        SharedPreferences.Editor editor = sharedPreferences.edit();
        Gson gson = new Gson();
        String json = gson.toJson(mealPlans);
        editor.putString(KEY_MEAL_PLANS, json);
        editor.apply();
    }

    private void loadMealPlansFromSharedPreferences() {
        SharedPreferences sharedPreferences = getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        Gson gson = new Gson();
        String json = sharedPreferences.getString(KEY_MEAL_PLANS, null);
        Type type = new TypeToken<ArrayList<DailyMealsModel>>() {}.getType();
        mealPlans = gson.fromJson(json, type);

        if (mealPlans == null) {
            mealPlans = new ArrayList<>();
        }
    }

    private void showTodayMealPlanDialog() {
        String today = getDayOfWeek(Calendar.getInstance().get(Calendar.DAY_OF_WEEK));

        for (DailyMealsModel meal : mealPlans) {
            if (meal.getDay().equalsIgnoreCase(today)) {
                StringBuilder message = new StringBuilder();
                message.append("Breakfast: ").append(meal.getBreakfast()).append(" at ").append(meal.getBreakfastTime()).append("\n");
                message.append("Lunch: ").append(meal.getLunch()).append(" at ").append(meal.getLunchTime()).append("\n");
                message.append("Dinner: ").append(meal.getDinner()).append(" at ").append(meal.getDinnerTime()).append("\n");
                message.append("Snacks: ").append(meal.getSnacks()).append("\n");
                message.append("Hydration Level: ").append(meal.getWaterIntake());

                new AlertDialog.Builder(this)
                        .setTitle("Today's Meal Plan (" + today + ")")
                        .setMessage(message.toString())
                        .setPositiveButton("OK", null)
                        .show();
                break;
            }
        }
    }

    private String getDayOfWeek(int dayOfWeek) {
        switch (dayOfWeek) {
            case Calendar.SUNDAY: return "Sunday";
            case Calendar.MONDAY: return "Monday";
            case Calendar.TUESDAY: return "Tuesday";
            case Calendar.WEDNESDAY: return "Wednesday";
            case Calendar.THURSDAY: return "Thursday";
            case Calendar.FRIDAY: return "Friday";
            case Calendar.SATURDAY: return "Saturday";
            default: return "";
        }
    }
}
