package com.example.nutritionandfitnessgoals;
public class UserProgress {
    private String weight;
    private String calories;
    private String performance;
    private String date;

    public UserProgress() {
    }

    public UserProgress(String weight, String calories, String performance, String date) {
        this.weight = weight;
        this.calories = calories;
        this.performance = performance;
        this.date = date;
    }

    public String getWeight() { return weight; }
    public String getCalories() { return calories; }
    public String getPerformance() { return performance; }
    public String getDate() { return date; }
}
