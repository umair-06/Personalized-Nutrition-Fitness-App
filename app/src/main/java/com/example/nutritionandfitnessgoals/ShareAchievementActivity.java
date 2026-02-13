package com.example.nutritionandfitnessgoals;

import android.content.Intent;
import android.os.Bundle;
import android.widget.*;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.*;

public class ShareAchievementActivity extends AppCompatActivity {

    private TextView latestDataView;
    private EditText shareMessageEditText;
    private Button shareButton;

    private DatabaseReference progressRef;
    private FirebaseAuth mAuth;
    private String latestMessage = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_share_achievement);

        latestDataView = findViewById(R.id.latest_data_text);
        shareMessageEditText = findViewById(R.id.share_message_input);
        shareButton = findViewById(R.id.share_button);

        mAuth = FirebaseAuth.getInstance();
        FirebaseUser currentUser = mAuth.getCurrentUser();
        String userId = currentUser != null ? currentUser.getUid() : null;

        if (userId != null) {
            progressRef = FirebaseDatabase.getInstance().getReference()
                    .child("users").child(userId).child("progressTracking");

            fetchLatestProgress();
        }

        shareButton.setOnClickListener(v -> {
            String messageToShare = shareMessageEditText.getText().toString().trim();
            if (messageToShare.isEmpty()) {
                messageToShare = latestMessage;
            }

            if (!messageToShare.isEmpty()) {
                Intent shareIntent = new Intent(Intent.ACTION_SEND);
                shareIntent.setType("text/plain");
                shareIntent.putExtra(Intent.EXTRA_TEXT, messageToShare + " #FitnessGoals");
                startActivity(Intent.createChooser(shareIntent, "Share via"));
            } else {
                Toast.makeText(this, "No message to share", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void fetchLatestProgress() {
        progressRef.orderByChild("timestamp").limitToLast(1)
                .addListenerForSingleValueEvent(new ValueEventListener() {
                    @Override
                    public void onDataChange(@NonNull DataSnapshot snapshot) {
                        for (DataSnapshot child : snapshot.getChildren()) {
                            String date = child.child("date").getValue(String.class);
                            String weight = child.child("weight").getValue(String.class);
                            String calories = child.child("calories").getValue(String.class);
                            String performance = child.child("performance").getValue(String.class);

                            latestMessage = "🏋️ Fitness Progress on " + date + ":\n" +
                                    "• Weight: " + weight + " kg\n" +
                                    "• Calories Burned: " + calories + " kcal\n" +
                                    "• Performance Score: " + performance;

                            latestDataView.setText(latestMessage);
                            shareMessageEditText.setText(latestMessage);
                        }
                    }

                    @Override
                    public void onCancelled(@NonNull DatabaseError error) {
                        Toast.makeText(ShareAchievementActivity.this, "Failed to load progress", Toast.LENGTH_SHORT).show();
                    }
                });
    }
}
