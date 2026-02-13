package com.example.nutritionandfitnessgoals;

public class UserProfileModel {
    private String fullname;
    private String userage;
    private String userheight;
    private String userweight;
    private String dietryrestriction;
    private int activityLevel;
    private int usergender;
    private boolean privateAll;


    public String getDietryrestriction() {
        return dietryrestriction;
    }

    public void setDietryrestriction(String dietryrestriction) {
        this.dietryrestriction = dietryrestriction;
    }

    public int getActivityLevel() {
        return activityLevel;
    }

    public void setActivityLevel(int activityLevel) {
        this.activityLevel = activityLevel;
    }

    public String getFullname() {
        return fullname;
    }

    public void setFullname(String fullname) {
        this.fullname = fullname;
    }

    public String getUserage() {
        return userage;
    }

    public void setUserage(String userage) {
        this.userage = userage;
    }

    public String getUserheight() {
        return userheight;
    }

    public void setUserheight(String userheight) {
        this.userheight = userheight;
    }

    public String getUserweight() {
        return userweight;
    }

    public void setUserweight(String userweight) {
        this.userweight = userweight;
    }

    public int getUsergender() {
        return usergender;
    }

    public void setUsergender(int usergender) {
        this.usergender = usergender;
    }

    public boolean isPrivateAll() {
        return privateAll;
    }

    public void setPrivateAll(boolean privateAll) {
        this.privateAll = privateAll;
    }

    public UserProfileModel() {
        // Default constructor required for Firebase
    }

    public UserProfileModel(String fullName, String userAge, String userHeight, String userWeight, String userDietrestrictions, int userGender, int useractivitylevel, boolean isPrivate) {
        this.fullname = fullName;
        this.userage = userAge;
        this.userheight = userHeight;
        this.userweight = userWeight;
        this.dietryrestriction = userDietrestrictions;
        this.activityLevel = useractivitylevel;
        this.usergender = userGender;
        this.privateAll = isPrivate;
    }
}
