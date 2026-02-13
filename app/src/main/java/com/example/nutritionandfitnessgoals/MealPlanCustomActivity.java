package com.example.nutritionandfitnessgoals;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.google.common.reflect.TypeToken;
import com.google.gson.Gson;
import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.List;

public class MealPlanCustomActivity extends AppCompatActivity {

    private static final String PREFS_NAME = "MealPlanPrefs";
    private static final String KEY_MEAL_PLANS = "mealPlans";

    private List<DailyMealsModel> mealPlans;
    private MealPlanAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_custom_meal_plan);

        RecyclerView recyclerView = findViewById(R.id.recyclerView);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        // Retrieve saved meal plans from SharedPreferences
        mealPlans = retrieveMealPlansFromSharedPreferences();

        adapter = new MealPlanAdapter(this, mealPlans);
        recyclerView.setAdapter(adapter);
    }

    // Save meal plans to SharedPreferences
    private void saveMealPlansToSharedPreferences() {
        SharedPreferences sharedPreferences = getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        SharedPreferences.Editor editor = sharedPreferences.edit();
        Gson gson = new Gson();
        String json = gson.toJson(mealPlans); // Convert meal plans list to JSON string
        editor.putString(KEY_MEAL_PLANS, json); // Store JSON string in SharedPreferences
        editor.apply();
    }

    // Retrieve meal plans from SharedPreferences
    private List<DailyMealsModel> retrieveMealPlansFromSharedPreferences() {
        SharedPreferences sharedPreferences = getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        Gson gson = new Gson();
        String json = sharedPreferences.getString(KEY_MEAL_PLANS, null); // Retrieve JSON string from SharedPreferences
        Type type = new TypeToken<ArrayList<DailyMealsModel>>() {}.getType();
        return gson.fromJson(json, type); // Convert JSON string back to List<DailyMealPlan>
    }

    // Override onPause to save meal plans when the activity is paused
    @Override
    protected void onPause() {
        super.onPause();
        saveMealPlansToSharedPreferences();
    }
}

