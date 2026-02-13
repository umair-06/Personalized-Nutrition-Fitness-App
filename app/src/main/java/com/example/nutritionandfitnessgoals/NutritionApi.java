package com.example.nutritionandfitnessgoals;

import okhttp3.RequestBody;
import retrofit2.Call;
import retrofit2.http.*;

public interface NutritionApi {
    @POST("v2/natural/nutrients")
    @Headers({
            "x-app-id: 291148be",
            "x-app-key: de14b0b261f7b1c5966369d0fd9d2b12"
    })
    Call<NutritionResponse> getNutrition(@Body QueryRequest queryRequest);
}
