package com.example.nutritionandfitnessgoals;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.os.Bundle;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;
import java.util.List;

public class NutritionalIntakeActivity extends AppCompatActivity {

    private RecyclerView recyclerView;
    private NutritionAdapter adapter;
    private List<DailyIntake> dailyIntakeList = new ArrayList<>();
    private DatabaseReference userDailyIntakeRef;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_nutritional_intake);

        // Initialize Firebase Database reference
        FirebaseUser currentUser = FirebaseAuth.getInstance().getCurrentUser();
        if (currentUser != null) {
            String userId = currentUser.getUid();
            userDailyIntakeRef = FirebaseDatabase.getInstance().getReference().child("users").child(userId).child("daily_intake");
        }

        recyclerView = findViewById(R.id.recyclerView);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        adapter = new NutritionAdapter(dailyIntakeList);
        recyclerView.setAdapter(adapter);

        userDailyIntakeRef.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot dataSnapshot) {
                dailyIntakeList.clear();
                for (DataSnapshot daySnapshot : dataSnapshot.getChildren()) {
                    String weekDay = daySnapshot.getKey(); // Get the weekday (key) from Firebase
                    if (daySnapshot.child("calories").getValue() != null &&
                            daySnapshot.child("carbohydrates").getValue() != null &&
                            daySnapshot.child("proteins").getValue() != null &&
                            daySnapshot.child("fats").getValue() != null) {
                        int calories = daySnapshot.child("calories").getValue(Integer.class);
                        int carbohydrates = daySnapshot.child("carbohydrates").getValue(Integer.class);
                        int proteins = daySnapshot.child("proteins").getValue(Integer.class);
                        int fats = daySnapshot.child("fats").getValue(Integer.class);

                        // Create a new DailyIntake object with retrieved data
                        DailyIntake dailyIntake = new DailyIntake();
                        dailyIntake.setWeekdays(weekDay);
                        dailyIntake.setCalories(calories);
                        dailyIntake.setCarbohydrates(carbohydrates);
                        dailyIntake.setProteins(proteins);
                        dailyIntake.setFats(fats);

                        dailyIntakeList.add(dailyIntake);
                    }
                }
                adapter.notifyDataSetChanged();
            }

            @Override
            public void onCancelled(@NonNull DatabaseError databaseError) {
                // Handle error
            }
        });
    }


}