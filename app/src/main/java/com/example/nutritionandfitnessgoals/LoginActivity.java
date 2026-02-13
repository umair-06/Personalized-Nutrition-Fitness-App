package com.example.nutritionandfitnessgoals;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import android.annotation.SuppressLint;
import android.app.ProgressDialog;
import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.Log;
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

public class LoginActivity extends AppCompatActivity {
    private EditText emailedittext, enterpssw;
    TextView txtaccount, forgetpssw;
    private Button btnlogin;
    private FirebaseAuth mAuth;
    private ProgressDialog mloadingBar;

    @SuppressLint("MissingInflatedId")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        txtaccount = findViewById(R.id.textacc);
        emailedittext = findViewById(R.id.inputemail);
        enterpssw = findViewById(R.id.inputpassword);
        forgetpssw = findViewById(R.id.forgetpssw);
        btnlogin = findViewById(R.id.btnlogin);

        mAuth = FirebaseAuth.getInstance();
        mloadingBar = new ProgressDialog(LoginActivity.this);

        btnlogin.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                checkCredentials();
            }
        });

        txtaccount.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                startActivity(new Intent(LoginActivity.this, RegisterationActivity.class));
            }
        });

        forgetpssw.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                resetPassword();
            }
        });
    }

    private void checkCredentials() {
        String email = emailedittext.getText().toString();
        String password = enterpssw.getText().toString();

        if (TextUtils.isEmpty(email) || !email.contains("@")) {
            showError(emailedittext, "Email is not valid!");
            return;
        } else if (TextUtils.isEmpty(password) || password.length() < 6 || !password.matches(".*[a-zA-Z].*")) {
            showError(enterpssw, "Password must be 6 characters and contain at least one letter!");
            return;
        }

        mloadingBar.setTitle("Log In");
        mloadingBar.setMessage("Wait, checking credentials!");
        mloadingBar.setCanceledOnTouchOutside(false);
        mloadingBar.show();

        mAuth.signInWithEmailAndPassword(email, password).addOnCompleteListener(new OnCompleteListener<AuthResult>() {
            @Override
            public void onComplete(@NonNull Task<AuthResult> task) {
                mloadingBar.dismiss();
                if (task.isSuccessful()) {
                    FirebaseUser user = mAuth.getCurrentUser();
                    if (user != null && user.isEmailVerified()) {
                        Toast.makeText(LoginActivity.this, "Logged in successfully!", Toast.LENGTH_SHORT).show();
                        startActivity(new Intent(LoginActivity.this, MainActivity.class));
                        finish(); // Finish the LoginActivity
                    } else {
                        sendVerificationEmail();
                        Toast.makeText(LoginActivity.this, "Please verify your email address.", Toast.LENGTH_SHORT).show();
                    }
                } else {
                    Exception exception = task.getException();
                    if (exception != null) {
                        Log.e("LoginActivity", "signInWithEmailAndPassword:failure", exception);
                        Toast.makeText(LoginActivity.this, "Authentication failed: " + exception.getMessage(), Toast.LENGTH_SHORT).show();
                    } else {
                        Log.e("LoginActivity", "signInWithEmailAndPassword:failure: Unknown error");
                        Toast.makeText(LoginActivity.this, "Authentication failed: Unknown error", Toast.LENGTH_SHORT).show();
                    }
                }
            }
        });
    }

    private void sendVerificationEmail() {
        FirebaseUser user = mAuth.getCurrentUser();
        if (user != null) {
            user.sendEmailVerification().addOnCompleteListener(new OnCompleteListener<Void>() {
                @Override
                public void onComplete(@NonNull Task<Void> task) {
                    if (task.isSuccessful()) {
                        Toast.makeText(LoginActivity.this, "Verification email sent. Please check your email.", Toast.LENGTH_SHORT).show();
                    } else {
                        Toast.makeText(LoginActivity.this, "Failed to send verification email. " + task.getException(), Toast.LENGTH_SHORT).show();
                    }
                }
            });
        }
    }

    private void showError(EditText input, String s) {
        input.setError(s);
        input.requestFocus();
    }

    private void resetPassword() {
        String email = emailedittext.getText().toString().trim();

        if (TextUtils.isEmpty(email) || !android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            showError(emailedittext, "Enter a valid email address");
            return;
        }

        mloadingBar.setTitle("Reset Password");
        mloadingBar.setMessage("Please wait, sending reset email!");
        mloadingBar.setCanceledOnTouchOutside(false);
        mloadingBar.show();

        mAuth.sendPasswordResetEmail(email).addOnCompleteListener(new OnCompleteListener<Void>() {
            @Override
            public void onComplete(@NonNull Task<Void> task) {
                mloadingBar.dismiss();
                if (task.isSuccessful()) {
                    Toast.makeText(LoginActivity.this, "Reset email sent. Check your email!", Toast.LENGTH_SHORT).show();
                } else {
                    Toast.makeText(LoginActivity.this, "Failed to send reset email. " + task.getException(), Toast.LENGTH_SHORT).show();
                }
            }
        });
    }
}
