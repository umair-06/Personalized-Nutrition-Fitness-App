package com.example.nutritionandfitnessgoals;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import java.util.List;

public class NutritionAdapter extends RecyclerView.Adapter<NutritionAdapter.ViewHolder> {
    private List<DailyIntake> dailyIntakeList; // Updated type

    public NutritionAdapter(List<DailyIntake> dailyIntakeList) { // Updated parameter type
        this.dailyIntakeList = dailyIntakeList;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_summary, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        DailyIntake dailyIntake = dailyIntakeList.get(position); // Updated type
        holder.weekdaytextview.setText("Day: " + dailyIntake.getWeekdays()); // Updated getter method
        holder.totalCaloriesTextView.setText("Total Calories: " + dailyIntake.getCalories()); // Updated getter method
        holder.totalProteinsTextView.setText("Total Proteins: " + dailyIntake.getProteins()); // Updated getter method
        holder.totalCarbsTextView.setText("Total Carbs: " + dailyIntake.getCarbohydrates()); // Updated getter method
        holder.totalFatsTextView.setText("Total Fats: " + dailyIntake.getFats()); // Updated getter method
    }

    @Override
    public int getItemCount() {
        return dailyIntakeList.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView weekdaytextview;
        TextView totalCaloriesTextView;
        TextView totalProteinsTextView;
        TextView totalCarbsTextView;
        TextView totalFatsTextView;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            weekdaytextview = itemView.findViewById(R.id.weekdayTextView); // Updated to match layout
            totalCaloriesTextView = itemView.findViewById(R.id.caloriesTextView);
            totalProteinsTextView = itemView.findViewById(R.id.proteinTextView);
            totalCarbsTextView = itemView.findViewById(R.id.carbsTextView);
            totalFatsTextView = itemView.findViewById(R.id.fatsTextView);
        }
    }
}
