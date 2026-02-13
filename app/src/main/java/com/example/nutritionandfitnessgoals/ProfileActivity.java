package com.example.nutritionandfitnessgoals;

import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

public class ProfileActivity extends AppCompatActivity {

    private EditText editTextName, editTextAge, editTextHeight, editTextWeight, dietryrestr;
    private Spinner spinnerGender, spinnerActivitylevel;
    private CheckBox checkBoxKeepPrivate;
    private DatabaseReference userRef;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_profile);

        // Initialize views
        editTextName = findViewById(R.id.editTextName);
        editTextAge = findViewById(R.id.editTextAge);
        editTextHeight = findViewById(R.id.editTextHeight);
        editTextWeight = findViewById(R.id.editTextWeight);
        spinnerGender = findViewById(R.id.spinnerGender);
        spinnerActivitylevel = findViewById(R.id.spinnerlevel);
        checkBoxKeepPrivate = findViewById(R.id.checkBoxKeepPrivate);
        dietryrestr = findViewById(R.id.dietrestriction);

        // Initialize Firebase
        FirebaseUser currentUser = FirebaseAuth.getInstance().getCurrentUser();
        if (currentUser != null) {
            userRef = FirebaseDatabase.getInstance().getReference("users").child(currentUser.getUid()).child("UserProfile");
        }

        // Load profile data
        loadProfileData();

        // Save button click listener
        Button saveButton = findViewById(R.id.saveButton);
        saveButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                saveProfileData();
            }
        });
    }

    private void loadProfileData() {
        if (userRef != null) {
            userRef.get().addOnSuccessListener(snapshot -> {
                if (snapshot.exists()) {
                    UserProfileModel user = snapshot.getValue(UserProfileModel.class);
                    if (user != null) {
                        editTextName.setText(user.getFullname());
                        editTextAge.setText(user.getUserage());
                        editTextHeight.setText(user.getUserheight());
                        editTextWeight.setText(user.getUserweight());
                        dietryrestr.setText(user.getDietryrestriction());
                        spinnerGender.setSelection(user.getUsergender());
                        spinnerActivitylevel.setSelection(user.getActivityLevel());
                        checkBoxKeepPrivate.setChecked(user.isPrivateAll());
                    }
                }
            }).addOnFailureListener(e -> {
                Toast.makeText(ProfileActivity.this, "Failed to load profile data", Toast.LENGTH_SHORT).show();
            });
        }
    }

    private void saveProfileData() {
        if (userRef != null) {
            String name = editTextName.getText().toString();
            String age = editTextAge.getText().toString();
            String height = editTextHeight.getText().toString();
            String weight = editTextWeight.getText().toString();
            String restriction = dietryrestr.getText().toString();
            int gender = spinnerGender.getSelectedItemPosition();
            int activityLevel = spinnerActivitylevel.getSelectedItemPosition();
            boolean isPrivate = checkBoxKeepPrivate.isChecked();

            UserProfileModel user = new UserProfileModel(name,  age,  height,  weight, restriction, gender, activityLevel,  isPrivate);
            userRef.setValue(user)
                    .addOnSuccessListener(aVoid -> {
                        Toast.makeText(ProfileActivity.this, "Profile Updated", Toast.LENGTH_SHORT).show();
                    })
                    .addOnFailureListener(e -> {
                        Toast.makeText(ProfileActivity.this, "Failed to update profile: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                        Log.e("ProfileActivity", "Error updating profile", e);
                    });
        }
    }
}
