package com.example.nutritionandfitnessgoals;

import android.os.Bundle;
import android.util.Log;
import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;
import retrofit2.*;
import retrofit2.converter.gson.GsonConverterFactory;

public class GetNutritionalData extends AppCompatActivity {

    private EditText foodInput;
    private Button fetchButton;
    private TextView resultTextView;

    private static final String APP_ID = "291148be";
    private static final String APP_KEY = "de14b0b261f7b1c5966369d0fd9d2b12";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_get_nutritional_data);

        foodInput = findViewById(R.id.foodInput);
        fetchButton = findViewById(R.id.fetchButton);
        resultTextView = findViewById(R.id.resultTextView);

        // Set up button click listener
        fetchButton.setOnClickListener(v -> fetchNutritionInfo());
    }

    private void fetchNutritionInfo() {
        String item = foodInput.getText().toString().trim();

        // Validate input
        if (item.isEmpty()) {
            Toast.makeText(this, "Enter a food item", Toast.LENGTH_SHORT).show();
            return;
        }

        // Create request body with the query
        QueryRequest request = new QueryRequest(item);

        // Retrofit instance using RetrofitClient
        Retrofit retrofit = RetrofitClient.getInstance();

        // Create the API interface instance
        NutritionApi api = retrofit.create(NutritionApi.class);

        // Add headers for API authentication
        Call<NutritionResponse> call = api.getNutrition(request);

        // Enqueue the request and handle the response asynchronously
        call.enqueue(new Callback<NutritionResponse>() {
            @Override
            public void onResponse(Call<NutritionResponse> call, Response<NutritionResponse> response) {
                if (response.isSuccessful() && response.body() != null) {
                    // Log the successful response
                    Log.d("API_SUCCESS", "Response: " + response.body().toString());

                    // Check if foods are available in the response
                    if (!response.body().getFoods().isEmpty()) {
                        NutritionResponse.Food food = response.body().getFoods().get(0);
                        String output = "Name: " + food.getFood_name() +
                                "\nCalories: " + food.getNf_calories() +
                                "\nFat: " + food.getNf_total_fat() +
                                "\nProtein: " + food.getNf_protein();
                        resultTextView.setText(output);
                    } else {
                        resultTextView.setText("No data found.");
                    }
                } else {
                    // Handle error in response
                    try {
                        String errorBody = response.errorBody().string();
                        Log.e("API_ERROR_BODY", errorBody);
                        resultTextView.setText("API Error: " + errorBody);
                    } catch (Exception e) {
                        resultTextView.setText("API Error: " + response.message());
                        e.printStackTrace();
                    }
                }
            }

            @Override
            public void onFailure(Call<NutritionResponse> call, Throwable t) {
                resultTextView.setText("API Error: " + t.getMessage());
                Log.e("API", "Failed: " + t.getMessage());
            }
        });
    }
}
