package com.example.nutritionandfitnessgoals;

import android.annotation.SuppressLint;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;

import androidx.appcompat.app.AppCompatActivity;

public class MainActivity extends AppCompatActivity {
    private Button btnshare, btngoal, btnmeal, btnprofile, btnmealplan, btnrecipe, btnmyprogress, btnweight, btnGogglefit, btndata ;

    @SuppressLint({"CutPasteId", "MissingInflatedId"})
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        btngoal = findViewById(R.id.btngoal);
        btnmeal = findViewById(R.id.btnmeal);
        btnprofile = findViewById(R.id.btnprofile);
        btnmealplan = findViewById(R.id.btnmealplan);
        btnrecipe = findViewById(R.id.btnallrecipies);
        btnmyprogress = findViewById(R.id.btnprogress);
        btnweight = findViewById(R.id.btnweight);
        btnGogglefit = findViewById(R.id.btnGooglefit);
        btndata = findViewById(R.id.btnGetData);
        btnshare = findViewById(R.id.btnshare);


       // edit your profile
        btnprofile.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                startActivity(new Intent(MainActivity.this, ProfileActivity.class));
            }
        });
        // set your goals
        btngoal.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                startActivity(new Intent(MainActivity.this, GoalSetActivity.class));
            }
        });
      // recipes available
        btnrecipe.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                startActivity(new Intent(MainActivity.this, RecipeActivity.class));
            }
        });
        // for meal creation
        btnmeal.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                startActivity(new Intent(MainActivity.this, MealCreationActivity.class));
            }
        });
          // for nutritional monitoring
        btnmyprogress.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                startActivity(new Intent(MainActivity.this, MealLogging.class));
            }
        });
       // Daily/weekly meal plans schedule
        btnmealplan.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                startActivity(new Intent(MainActivity.this, MealPlanActivity.class));
            }
        });
        // weight tracking
        btnweight.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                startActivity(new Intent(MainActivity.this, TrackingUserWeightActivity.class));
            }
        });
        btnGogglefit.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                startActivity(new Intent(MainActivity.this, GoogleFitActivity.class));
            }
        });
        btndata.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                startActivity(new Intent(MainActivity.this, GetNutritionalData.class));
            }
        });
        btnshare.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                startActivity(new Intent(MainActivity.this, ShareAchievementActivity.class));
            }
        });
    }

}
