package com.example.nutritionandfitnessgoals;

import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.Log;
import android.view.View;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.OnFailureListener;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.Query;
import com.google.firebase.firestore.QueryDocumentSnapshot;
import com.google.firebase.firestore.QuerySnapshot;

import java.util.ArrayList;
import java.util.List;

public class RecipeActivity extends AppCompatActivity {

    private EditText editTextSearch;
    private RecyclerView recyclerViewRecipes;
    private RecipeAdapter recipeAdapter;
    private List<Recipe> allRecipes;
    private ProgressBar progressBar;
    private FirebaseFirestore firestore;

    private static final String TAG = "RecipeActivity";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_recipe);

        firestore = FirebaseFirestore.getInstance();

        editTextSearch = findViewById(R.id.editTextSearch);
        recyclerViewRecipes = findViewById(R.id.recyclerViewRecipes);
        progressBar = findViewById(R.id.progressBar);

        allRecipes = new ArrayList<>();
        recipeAdapter = new RecipeAdapter(this, allRecipes, null);
        recyclerViewRecipes.setLayoutManager(new LinearLayoutManager(this));
        recyclerViewRecipes.setAdapter(recipeAdapter);

        Log.d(TAG, "Loading recipes from Firestore...");
        loadAllRecipes();

        editTextSearch.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                String query = s.toString().trim(); // Get the entered text from the search bar and remove leading/trailing spaces
                String cuisine = "";
                String mealType = "";

                // Check if the entered text contains any predefined cuisine or meal type keywords
                if (query.equalsIgnoreCase("Indian") || query.equalsIgnoreCase("American") || query.equalsIgnoreCase("Italian" )) {
                    cuisine = query;
                } else if (query.equalsIgnoreCase("breakfast") || query.equalsIgnoreCase("lunch") || query.equalsIgnoreCase("dinner")) {
                    mealType = query;
                }

                filterRecipes(cuisine, mealType);
            }

            @Override
            public void afterTextChanged(Editable s) {
            }
        });
    }
        private void loadAllRecipes() {
        progressBar.setVisibility(View.VISIBLE);
        firestore.collection("recipes")
                .get()
                .addOnCompleteListener(new OnCompleteListener<QuerySnapshot>() {
                    @Override
                    public void onComplete(@NonNull Task<QuerySnapshot> task) {
                        progressBar.setVisibility(View.GONE);
                        if (task.isSuccessful()) {
                            allRecipes.clear();
                            for (QueryDocumentSnapshot document : task.getResult()) {
                                Recipe recipe = document.toObject(Recipe.class);
                                allRecipes.add(recipe);
                            }
                            recipeAdapter.setRecipes(allRecipes);
                            Log.d(TAG, "Recipes loaded successfully");
                        } else {
                            Toast.makeText(RecipeActivity.this, "Failed to load recipes", Toast.LENGTH_SHORT).show();
                            Log.e(TAG, "Failed to load recipes", task.getException());
                        }
                    }
                });
    }

    private void filterRecipes(String cuisine, String mealType) {
        List<Recipe> filteredRecipes = new ArrayList<>();

        Query recipeQuery = FirebaseFirestore.getInstance().collection("recipes");

        if (!cuisine.isEmpty()) {
            recipeQuery = recipeQuery.whereEqualTo("cuisine", cuisine);
        }

        if (!mealType.isEmpty()) {
            recipeQuery = recipeQuery.whereEqualTo("mealType", mealType);
        }

        recipeQuery.get().addOnSuccessListener(new OnSuccessListener<QuerySnapshot>() {
            @Override
            public void onSuccess(QuerySnapshot queryDocumentSnapshots) {
                filteredRecipes.clear(); // Clear the previous filtered list
                for (QueryDocumentSnapshot documentSnapshot : queryDocumentSnapshots) {
                    Recipe recipe = documentSnapshot.toObject(Recipe.class);
                    filteredRecipes.add(recipe);
                }
                recipeAdapter.setRecipes(filteredRecipes);
            }
        }).addOnFailureListener(new OnFailureListener() {
            @Override
            public void onFailure(@NonNull Exception e) {
                Log.e(TAG, "Error fetching recipes", e);
            }
        });
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        Log.d(TAG, "RecipeActivity destroyed");
    }
}
