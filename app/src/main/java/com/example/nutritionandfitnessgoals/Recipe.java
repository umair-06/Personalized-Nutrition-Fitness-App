package com.example.nutritionandfitnessgoals;
import android.os.Parcel;
import android.os.Parcelable;

import androidx.annotation.NonNull;

import com.google.firebase.firestore.PropertyName;

public class Recipe implements Parcelable {
    @PropertyName("name")
    private String name;

    @PropertyName("calories")
    private int calories;

    @PropertyName("carbs")
    private int carbs;

    @PropertyName("proteins")
    private int proteins;

    @PropertyName("fats")
    private int fats;

    @PropertyName("ingredients")
    private String ingredients;

    @PropertyName("preparationSteps")
    private String preparationSteps;

    @PropertyName("cookingTime")
    private int cookingTime;
    @PropertyName("meal type")
    private String mealType;
    @PropertyName("cuisine")
    private String cuisine;

    public String getMealType() {
        return mealType;
    }

    public void setMealType(String mealType) {
        this.mealType = mealType;
    }

    public String getCuisine() {
        return cuisine;
    }

    public void setCuisine(String cuisine) {
        this.cuisine = cuisine;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public int getCalories() {
        return calories;
    }

    public void setCalories(int calories) {
        this.calories = calories;
    }

    public int getCarbs() {
        return carbs;
    }

    public void setCarbs(int carbs) {
        this.carbs = carbs;
    }

    public int getProteins() {
        return proteins;
    }

    public void setProteins(int proteins) {
        this.proteins = proteins;
    }

    public int getFats() {
        return fats;
    }

    public void setFats(int fats) {
        this.fats = fats;
    }

    public String getIngredients() {
        return ingredients;
    }

    public void setIngredients(String ingredients) {
        this.ingredients = ingredients;
    }

    public String getPreparationSteps() {
        return preparationSteps;
    }

    public void setPreparationSteps(String preparationSteps) {
        this.preparationSteps = preparationSteps;
    }

    public int getCookingTime() {
        return cookingTime;
    }

    public void setCookingTime(int cookingTime) {
        this.cookingTime = cookingTime;
    }

    protected Recipe(Parcel in) {
        name = in.readString();
        calories = in.readInt();
        carbs = in.readInt();
        proteins = in.readInt();
        fats = in.readInt();
        ingredients = in.readString();
        mealType = in.readString();
        cuisine = in.readString();
        ingredients = in.readString();
        preparationSteps = in.readString();
        cookingTime = in.readInt();
    }

    public static final Creator<Recipe> CREATOR = new Creator<Recipe>() {
        @Override
        public Recipe createFromParcel(Parcel in) {
            return new Recipe(in);
        }

        @Override
        public Recipe[] newArray(int size) {
            return new Recipe[size];
        }
    };


    public Recipe() {
    }

    public Recipe(String name, int calories, int carbs, int proteins, int fats, String ingredients, String preparationSteps, String mealType, String cuisine, int cookingTime) {
        this.name = name;
        this.calories = calories;
        this.carbs = carbs;
        this.proteins = proteins;
        this.fats = fats;
        this.ingredients = ingredients;
        this.preparationSteps = preparationSteps;
        this.mealType = mealType;
        this.cuisine = cuisine;
        this.cookingTime = cookingTime;

    }

    @Override
    public int describeContents() {
        return 0;
    }

    @Override
    public void writeToParcel(@NonNull Parcel dest, int flags) {
        dest.writeString(name);
        dest.writeInt(calories);
        dest.writeInt(carbs);
        dest.writeInt(proteins);
        dest.writeInt(fats);
        dest.writeString(ingredients);
        dest.writeString(preparationSteps);
        dest.writeInt(cookingTime);
        dest.writeString(mealType);
        dest.writeString(cuisine);
    }
}

