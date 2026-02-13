package com.example.nutritionandfitnessgoals;

import com.google.gson.Gson;

public class userplan {
    public static void main(String[] args) {
        // Create an object to serialize
        userplan obj = new userplan();

        // Serialize the object to JSON string
        Gson gson = new Gson();
        String json = gson.toJson(obj);
        System.out.println(json); // Output: {}

        // Deserialize the JSON string back to object
        userplan newObj = gson.fromJson(json, userplan.class);
    }
}
