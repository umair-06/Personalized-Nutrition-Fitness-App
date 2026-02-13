package com.example.nutritionandfitnessgoals;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import android.app.ProgressDialog;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.auth.AuthResult;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

public class RegisterationActivity extends AppCompatActivity {
    TextView btnalreadyacc;
    private EditText inputemail, inputusername, inputpassword, inputphone;
    private FirebaseAuth mAuth;
    private ProgressDialog mloadingBar;
    Button btnreg;
    private DatabaseReference databaseReference;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_registeration);

        btnalreadyacc = findViewById(R.id.alreadyacc);
        btnreg = findViewById(R.id.btnregister);
        inputemail = findViewById(R.id.inputemail);
        inputusername = findViewById(R.id.inputusername);
        inputpassword = findViewById(R.id.inputpassword);
        inputphone = findViewById(R.id.inputphone);

        mAuth = FirebaseAuth.getInstance();
        databaseReference = FirebaseDatabase.getInstance().getReference("users");
        mloadingBar = new ProgressDialog(RegisterationActivity.this);

        btnalreadyacc.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                startActivity(new Intent(RegisterationActivity.this, LoginActivity.class));
            }
        });

        btnreg.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                registerUser();
            }
        });
    }

    private void registerUser() {
        String username = inputusername.getText().toString();
        String password = inputpassword.getText().toString();
        String email = inputemail.getText().toString();
        String phoneNumber = inputphone.getText().toString();

        if (validateCredentials(username, email, phoneNumber, password)) {
            mloadingBar.setTitle("Registration");
            mloadingBar.setMessage("Wait, checking credentials!");
            mloadingBar.setCanceledOnTouchOutside(false);
            mloadingBar.show();

            mAuth.createUserWithEmailAndPassword(email, password).addOnCompleteListener(new OnCompleteListener<AuthResult>() {
                @Override
                public void onComplete(@NonNull Task<AuthResult> task) {
                    mloadingBar.dismiss();
                    if (task.isSuccessful()) {
                        FirebaseUser user = mAuth.getCurrentUser();
                        if (user != null) {
                            saveUserDataToFirebase(user.getUid(), username, email, phoneNumber, password);
                            Toast.makeText(RegisterationActivity.this, "Registered Successfully!", Toast.LENGTH_SHORT).show();
                            startActivity(new Intent(RegisterationActivity.this, LoginActivity.class));
                            finish();
                        }
                    } else {
                        Toast.makeText(RegisterationActivity.this, "Registration failed! " + task.getException().getMessage(), Toast.LENGTH_SHORT).show();
                    }
                }
            });
        }
    }

    private void saveUserDataToFirebase(String userId, String username, String email, String phoneNumber, String password) {
        DatabaseReference userRef = databaseReference.child(userId);
        userRef.child("username").setValue(username);
        userRef.child("email").setValue(email);
        userRef.child("phoneNumber").setValue(phoneNumber);
        userRef.child("password").setValue(password);
    }

    private boolean validateCredentials(String username, String email, String phoneNumber, String password) {
        if (username.isEmpty() || username.length() < 5) {
            showError(inputusername, "Your username is Invalid!");
            return false;
        } else if (email.isEmpty() || !email.contains("@")) {
            showError(inputemail, "Email is not valid!");
            return false;
        } else if (phoneNumber.isEmpty() || phoneNumber.length() < 11 || !phoneNumber.matches("^[+]?[0-9]{10,13}$")) {
            showError(inputphone, "Enter the right phone number");
            return false;
        } else if (password.isEmpty() || password.length() < 6 || !password.matches(".*[a-zA-Z].*")) {
            showError(inputpassword, "Password must be 6 characters and contain at least one letter!");
            return false;
        }
        return true;
    }

    private void showError(EditText input, String s) {
        input.setError(s);
        input.requestFocus();
    }
}
