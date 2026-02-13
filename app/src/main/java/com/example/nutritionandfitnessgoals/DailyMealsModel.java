package com.example.nutritionandfitnessgoals;

import android.os.Parcel;
import android.os.Parcelable;

public class DailyMealsModel implements Parcelable {

    private String day;
    private String breakfast;
    private String breakfastTime;
    private String lunch;
    private String lunchTime;
    private String dinner;
    private String dinnerTime;
    private String snacks;
    private String waterIntake;

    public DailyMealsModel(String day, String breakfast, String breakfastTime, String lunch, String lunchTime, String dinner, String dinnerTime, String snacks, String waterIntake) {
        this.day = day;
        this.breakfast = breakfast;
        this.breakfastTime = breakfastTime;
        this.lunch = lunch;
        this.lunchTime = lunchTime;
        this.dinner = dinner;
        this.dinnerTime = dinnerTime;
        this.snacks = snacks;
        this.waterIntake = waterIntake;
    }

    // Parcelable constructor
    protected DailyMealsModel(Parcel in) {
        day = in.readString();
        breakfast = in.readString();
        breakfastTime = in.readString();
        lunch = in.readString();
        lunchTime = in.readString();
        dinner = in.readString();
        dinnerTime = in.readString();
        snacks = in.readString();
        waterIntake = in.readString();
    }

    public static final Creator<DailyMealsModel> CREATOR = new Creator<DailyMealsModel>() {
        @Override
        public DailyMealsModel createFromParcel(Parcel in) {
            return new DailyMealsModel(in);
        }

        @Override
        public DailyMealsModel[] newArray(int size) {
            return new DailyMealsModel[size];
        }
    };

    @Override
    public void writeToParcel(Parcel dest, int flags) {
        dest.writeString(day);
        dest.writeString(breakfast);
        dest.writeString(breakfastTime);
        dest.writeString(lunch);
        dest.writeString(lunchTime);
        dest.writeString(dinner);
        dest.writeString(dinnerTime);
        dest.writeString(snacks);
        dest.writeString(waterIntake);
    }

    @Override
    public int describeContents() {
        return 0;
    }

    // Getters and setters
    public String getDay() { return day; }
    public void setDay(String day) { this.day = day; }

    public String getBreakfast() { return breakfast; }
    public void setBreakfast(String breakfast) { this.breakfast = breakfast; }

    public String getBreakfastTime() { return breakfastTime; }
    public void setBreakfastTime(String breakfastTime) { this.breakfastTime = breakfastTime; }

    public String getLunch() { return lunch; }
    public void setLunch(String lunch) { this.lunch = lunch; }

    public String getLunchTime() { return lunchTime; }
    public void setLunchTime(String lunchTime) { this.lunchTime = lunchTime; }

    public String getDinner() { return dinner; }
    public void setDinner(String dinner) { this.dinner = dinner; }

    public String getDinnerTime() { return dinnerTime; }
    public void setDinnerTime(String dinnerTime) { this.dinnerTime = dinnerTime; }

    public String getSnacks() { return snacks; }
    public void setSnacks(String snacks) { this.snacks = snacks; }

    public String getWaterIntake() { return waterIntake; }
    public void setWaterIntake(String waterIntake) { this.waterIntake = waterIntake; }
}
