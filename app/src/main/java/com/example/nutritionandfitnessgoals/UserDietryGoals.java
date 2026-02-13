package com.example.nutritionandfitnessgoals;

public class UserDietryGoals {

    private String calories;
    private String carbs;
    private String proteins;
    private String fats;
    private boolean vegetarian;
    private boolean glutenFree;
    private String fitnessGoal;

    // Default constructor required for Firebase
    public UserDietryGoals() {
    }

    // Constructor
    public UserDietryGoals(String calories, String carbs, String proteins, String fats,
                           boolean vegetarian, boolean glutenFree, String fitnessGoal) {
        this.calories = calories;
        this.carbs = carbs;
        this.proteins = proteins;
        this.fats = fats;
        this.vegetarian = vegetarian;
        this.glutenFree = glutenFree;
        this.fitnessGoal = fitnessGoal;
    }

    public void setFitnessGoal(String fitnessGoal) {
        this.fitnessGoal = fitnessGoal;
    }

    // Getter
    public String getFitnessGoal() {
        return fitnessGoal;
    }


    // Getters and setters for existing fields
    public String getCalories() {
        return calories;
    }

    public void setCalories(String calories) {
        this.calories = calories;
    }

    public String getCarbs() {
        return carbs;
    }

    public void setCarbs(String carbs) {
        this.carbs = carbs;
    }

    public String getProteins() {
        return proteins;
    }

    public void setProteins(String proteins) {
        this.proteins = proteins;
    }

    public String getFats() {
        return fats;
    }

    public void setFats(String fats) {
        this.fats = fats;
    }

    public boolean isVegetarian() {
        return vegetarian;
    }

    public void setVegetarian(boolean vegetarian) {
        this.vegetarian = vegetarian;
    }

    public boolean isGlutenFree() {
        return glutenFree;
    }

    public void setGlutenFree(boolean glutenFree) {
        this.glutenFree = glutenFree;
    }
}
