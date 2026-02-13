package com.example.nutritionandfitnessgoals;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.cardview.widget.CardView;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;

public class RecipeAdapter extends RecyclerView.Adapter<RecipeAdapter.RecipeViewHolder> {

    private Context context;
    private List<Recipe> recipes;
    private List<Recipe> filteredRecipes; // List to hold filtered recipes
    private OnRecipeClickListener onRecipeClickListener;

    public RecipeAdapter(Context context, List<Recipe> recipes, OnRecipeClickListener onRecipeClickListener) {
        this.context = context;
        this.recipes = recipes;
        this.filteredRecipes = new ArrayList<>(recipes); // Initialize filteredRecipes with the same data as recipes
        this.onRecipeClickListener = onRecipeClickListener;
    }

    public void setRecipes(List<Recipe> recipes) {
        this.recipes = recipes;
        this.filteredRecipes = new ArrayList<>(recipes); // Initialize filteredRecipes with the same data as recipes
        notifyDataSetChanged();
    }

    public void filterRecipes(String query, String cuisine, String mealType) {
        filteredRecipes.clear(); // Clear the current filtered list

        for (Recipe recipe : recipes) {
            // Check if the recipe's cuisine matches the selected cuisine (if any)
            // and meal type matches the selected meal type (if any)
            if ((cuisine.isEmpty() || recipe.getCuisine().equalsIgnoreCase(cuisine)) &&
                    (mealType.isEmpty() || recipe.getMealType().equalsIgnoreCase(mealType)) &&
                    recipe.getName().toLowerCase().contains(query.toLowerCase())) {
                filteredRecipes.add(recipe); // Add the recipe to the filtered list
            }
        }

        notifyDataSetChanged(); // Refresh the RecyclerView with the filtered data
    }

    @NonNull
    @Override
    public RecipeViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_recipe, parent, false);
        return new RecipeViewHolder(view, onRecipeClickListener);
    }


    @Override
    public void onBindViewHolder(@NonNull RecipeViewHolder holder, int position) {
        Recipe recipe = filteredRecipes.get(position); // Get recipe from filteredRecipes
        holder.bind(recipe);
        holder.cardView.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // Toggle visibility of the details layout
                if (holder.layoutDetails.getVisibility() == View.VISIBLE) {
                    holder.layoutDetails.setVisibility(View.GONE);
                } else {
                    holder.layoutDetails.setVisibility(View.VISIBLE);
                }
            }
        });
    }

    @Override
    public int getItemCount() {
        return filteredRecipes.size(); // Return the size of filteredRecipes
    }

    public static class RecipeViewHolder extends RecyclerView.ViewHolder implements View.OnClickListener {
        private CardView cardView;
        private LinearLayout layoutDetails;
        private TextView textViewRecipeName;
        private TextView textViewMealType;
        private TextView textViewCuisine;
        private TextView textViewCalories;
        private TextView textViewCarbs;
        private TextView textViewProteins;
        private TextView textViewFats;
        private TextView textViewIngredients;
        private TextView PreparationSteps;
        private TextView cookingTime;

        private OnRecipeClickListener onRecipeClickListener;

        public RecipeViewHolder(@NonNull View itemView, OnRecipeClickListener onRecipeClickListener) {
            super(itemView);
            textViewRecipeName = itemView.findViewById(R.id.textViewRecipeName);
            textViewMealType = itemView.findViewById(R.id.textViewMealType);
            textViewCuisine = itemView.findViewById(R.id.textViewCuisine);
            textViewCalories = itemView.findViewById(R.id.textViewCalories);
            textViewCarbs = itemView.findViewById(R.id.textViewCarbs);
            textViewProteins = itemView.findViewById(R.id.textViewProteins);
            textViewFats = itemView.findViewById(R.id.textViewFats);
            textViewIngredients = itemView.findViewById(R.id.textViewIngredients);
            PreparationSteps = itemView.findViewById(R.id.txtPreparationSteps);
            cookingTime = itemView.findViewById(R.id.txtcookingTime);
            this.onRecipeClickListener = onRecipeClickListener;
            cardView = itemView.findViewById(R.id.cardView);
            layoutDetails = itemView.findViewById(R.id.layoutDetails);

            // Set OnClickListener on the item view
            itemView.setOnClickListener(this);
        }

        public void bind(Recipe recipe) {
            textViewRecipeName.setText(recipe.getName());
            textViewMealType.setText("Meal type: " + recipe.getMealType());
            textViewCuisine.setText("Cuisine: " + recipe.getCuisine());
            textViewCalories.setText("Calories: " + recipe.getCalories());
            textViewCarbs.setText("Carbs: " + recipe.getCarbs());
            textViewProteins.setText("Proteins: " + recipe.getProteins());
            textViewFats.setText("Fats: " + recipe.getFats());
            textViewIngredients.setText("Ingredients: " + recipe.getIngredients());
            cookingTime.setText("CookingTime: " + recipe.getCookingTime());
            PreparationSteps.setText("Preparing Meal steps: " + recipe.getPreparationSteps());

        }

        @Override
        public void onClick(View v) {
            // Check if listener is set and notify it of item click
            if (onRecipeClickListener != null) {
                int position = getAdapterPosition();
                if (position != RecyclerView.NO_POSITION) {
                    onRecipeClickListener.onRecipeClick(position);
                }
            }
        }
    }

    public interface OnRecipeClickListener {
        void onRecipeClick(int position);
    }
}
