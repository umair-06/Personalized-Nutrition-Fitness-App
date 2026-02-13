package com.example.nutritionandfitnessgoals;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class MealPlanAdapter extends RecyclerView.Adapter<MealPlanAdapter.ViewHolder> {

    private Context context;
    private List<DailyMealsModel> mealPlans;

    public MealPlanAdapter(Context context, List<DailyMealsModel> mealPlans) {
        this.context = context;
        this.mealPlans = mealPlans;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_meal_plan, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        DailyMealsModel mealPlan = mealPlans.get(position);
        holder.dayTextView.setText("Day: " + mealPlan.getDay());
        holder.breakfastTextView.setText(mealPlan.getBreakfast());
        holder.lunchTextView.setText(mealPlan.getLunch());
        holder.dinnerTextView.setText(mealPlan.getDinner());
        holder.snacksTextView.setText(mealPlan.getSnacks());
    }

    @Override
    public int getItemCount() {
        return mealPlans.size();
    }

    public class ViewHolder extends RecyclerView.ViewHolder {
        TextView dayTextView, breakfastTextView, lunchTextView, dinnerTextView, snacksTextView;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            dayTextView = itemView.findViewById(R.id.dayTextView);
            breakfastTextView = itemView.findViewById(R.id.breakfastTextView);
            lunchTextView = itemView.findViewById(R.id.lunchTextView);
            dinnerTextView = itemView.findViewById(R.id.dinnerTextView);
            snacksTextView = itemView.findViewById(R.id.snacksTextView);
        }
    }
}
