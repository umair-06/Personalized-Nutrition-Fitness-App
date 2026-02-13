package com.example.nutritionandfitnessgoals;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import com.google.firebase.firestore.CollectionReference;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.ArrayList;
import java.util.List;
// sELECT RECIPES AND GET TOTAL NUTRITIONS VALUES
public class MealCreationActivity extends AppCompatActivity {

    private List<Recipe> selectedRecipes;

    private Button btnSelectRecipes;
    private Button btnCalculateNutrition;
    private TextView tvSelectedRecipes;

    private FirebaseFirestore db;
    private CollectionReference recipesRef;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_meal_creation);

        selectedRecipes = new ArrayList<>();

        btnSelectRecipes = findViewById(R.id.btnSelectRecipes);
        btnCalculateNutrition = findViewById(R.id.btnCalculateNutrition);
        tvSelectedRecipes = findViewById(R.id.tvSelectedRecipes);

        db = FirebaseFirestore.getInstance();
        recipesRef = db.collection("recipes");

        btnSelectRecipes.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                openRecipeSelectionDialog();
            }
        });

        btnCalculateNutrition.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                calculateTotalNutrition();
            }
        });
    }

    private void openRecipeSelectionDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Select Recipes");

        fetchRecipesFromFirestore(builder);
    }

    private void fetchRecipesFromFirestore(final AlertDialog.Builder builder) {
        showLoading(true);
        recipesRef.get().addOnSuccessListener(queryDocumentSnapshots -> {
            List<Recipe> recipes = new ArrayList<>();
            for (DocumentSnapshot document : queryDocumentSnapshots) {
                Recipe recipe = document.toObject(Recipe.class);
                recipes.add(recipe);
            }
            showLoading(false);
            showRecipeSelectionDialog(builder, recipes);
        }).addOnFailureListener(e -> {
            showLoading(false);
            showError("Failed to fetch recipes from Firestore: " + e.getMessage());
        });
    }

    private void showRecipeSelectionDialog(AlertDialog.Builder builder, List<Recipe> recipes) {
        CharSequence[] recipeNames = new CharSequence[recipes.size()];
        for (int i = 0; i < recipes.size(); i++) {
            recipeNames[i] = recipes.get(i).getName();
        }

        builder.setSingleChoiceItems(recipeNames, -1, (dialog, which) -> {
            Recipe selectedRecipe = recipes.get(which);
            selectedRecipes.add(selectedRecipe);
            updateSelectedRecipesTextView();
            dialog.dismiss();
        });

        builder.setNegativeButton("Cancel", (dialog, which) -> dialog.dismiss());

        builder.show();
    }

    private void updateSelectedRecipesTextView() {
        StringBuilder stringBuilder = new StringBuilder();
        for (Recipe recipe : selectedRecipes) {
            stringBuilder.append(recipe.getName()).append("\n");
        }
        tvSelectedRecipes.setText(stringBuilder.toString());
    }

    private void calculateTotalNutrition() {
        int totalCalories = 0;
        int totalCarbs = 0;
        int totalProteins = 0;
        int totalFats = 0;

        for (Recipe recipe : selectedRecipes) {
            totalCalories += recipe.getCalories();
            totalCarbs += recipe.getCarbs();
            totalProteins += recipe.getProteins();
            totalFats += recipe.getFats();
        }

        Toast.makeText(MealCreationActivity.this,
                "Total Nutrition: Calories - " + totalCalories +
                        ", Carbs - " + totalCarbs +
                        ", Proteins - " + totalProteins +
                        ", Fats - " + totalFats,
                Toast.LENGTH_SHORT).show();
    }

    private void showLoading(boolean show) {
        // Implement loading indicator if needed
    }

    private void showError(String errorMessage) {
        Toast.makeText(this, errorMessage, Toast.LENGTH_SHORT).show();
    }
}
