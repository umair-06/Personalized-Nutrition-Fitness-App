package com.example.nutritionandfitnessgoals;
import java.util.List;
import com.google.gson.annotations.SerializedName;
import java.util.List;

public class NutritionResponse {

    @SerializedName("foods")
    private List<Food> foods;

    public List<Food> getFoods() {
        return foods;
    }

    public static class Food {
        @SerializedName("food_name")
        private String food_name;

        @SerializedName("nf_calories")
        private float nf_calories;

        @SerializedName("nf_total_fat")
        private float nf_total_fat;

        @SerializedName("nf_protein")
        private float nf_protein;

        public String getFood_name() {
            return food_name;
        }

        public float getNf_calories() {
            return nf_calories;
        }

        public float getNf_total_fat() {
            return nf_total_fat;
        }

        public float getNf_protein() {
            return nf_protein;
        }
    }
}
