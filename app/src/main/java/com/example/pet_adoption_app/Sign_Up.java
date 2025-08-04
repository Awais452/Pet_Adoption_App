package com.example.pet_adoption_app;

import androidx.appcompat.app.AppCompatActivity;

import android.os.Bundle;

import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.FirebaseDatabase;
import java.util.HashMap;

import android.content.Intent;
import android.os.Bundle;
import android.util.Patterns;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException;
import com.google.firebase.auth.FirebaseAuthUserCollisionException;
import com.google.firebase.auth.FirebaseAuthWeakPasswordException;
import com.google.firebase.database.FirebaseDatabase;
import java.util.HashMap;

public class Sign_Up extends AppCompatActivity {

    private FirebaseAuth mAuth;
    private EditText etName, etEmail, etPassword;
    private Button btnSignUp;
    private ProgressBar progressBar;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_sign_up);

        mAuth = FirebaseAuth.getInstance();
        etName = findViewById(R.id.et_signup_name);
        etEmail = findViewById(R.id.et_signup_email);
        etPassword = findViewById(R.id.et_signup_password);
        btnSignUp = findViewById(R.id.btn_signup);
        // Add a ProgressBar to your activity_signup.xml for visual feedback
        // progressBar = findViewById(R.id.signup_progress_bar);

        btnSignUp.setOnClickListener(v -> registerUser());
    }

    private void registerUser() {
        String name = etName.getText().toString().trim();
        String email = etEmail.getText().toString().trim();
        String password = etPassword.getText().toString().trim();

        // --- Input Validation ---
        if (name.isEmpty()) {
            etName.setError("Full name is required");
            etName.requestFocus();
            return;
        }
        if (email.isEmpty()) {
            etEmail.setError("Email is required");
            etEmail.requestFocus();
            return;
        }
        if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            etEmail.setError("Please provide a valid email");
            etEmail.requestFocus();
            return;
        }
        if (password.isEmpty()) {
            etPassword.setError("Password is required");
            etPassword.requestFocus();
            return;
        }
        if (password.length() < 6) {
            etPassword.setError("Password must be at least 6 characters");
            etPassword.requestFocus();
            return;
        }

        // Show progress bar, disable button
        // progressBar.setVisibility(View.VISIBLE);
        btnSignUp.setEnabled(false);

        mAuth.createUserWithEmailAndPassword(email, password)
                .addOnCompleteListener(this, task -> {
                    if (task.isSuccessful()) {
                        String userId = mAuth.getCurrentUser().getUid();

                        // Store additional user info in Realtime Database
                        HashMap<String, String> userInfo = new HashMap<>();
                        userInfo.put("name", name);
                        userInfo.put("email", email);
                        userInfo.put("role", "user"); // Default role
                        userInfo.put("status", "active"); // For banning feature

                        FirebaseDatabase.getInstance().getReference("Users").child(userId)
                                .setValue(userInfo)
                                .addOnCompleteListener(dbTask -> {
                                    // progressBar.setVisibility(View.GONE);
                                    btnSignUp.setEnabled(true);
                                    if (dbTask.isSuccessful()) {
                                        Toast.makeText(Sign_Up.this, "Sign up successful! Please log in.", Toast.LENGTH_LONG).show();
                                        // Navigate to Login Screen
                                        Intent intent = new Intent(Sign_Up.this, LoginActivity.class);
                                        // Clear the back stack so the user cannot navigate back to the sign-up screen
                                        intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
                                        startActivity(intent);
                                        finish(); // Finish SignUpActivity
                                    } else {
                                        Toast.makeText(Sign_Up.this, "Failed to save user data.", Toast.LENGTH_LONG).show();
                                    }
                                });
                    } else {
                        // --- Detailed Exception Handling ---
                        try {
                            throw task.getException();
                        } catch (FirebaseAuthWeakPasswordException e) {
                            etPassword.setError("Your password is too weak.");
                            etPassword.requestFocus();
                        } catch (FirebaseAuthInvalidCredentialsException e) {
                            etEmail.setError("Your email is invalid or already in use.");
                            etEmail.requestFocus();
                        } catch (FirebaseAuthUserCollisionException e) {
                            etEmail.setError("This email is already registered. Please log in.");
                            etEmail.requestFocus();
                        } catch (Exception e) {
                            Toast.makeText(Sign_Up.this, "Authentication failed: " + e.getMessage(), Toast.LENGTH_LONG).show();
                        }
                        // progressBar.setVisibility(View.GONE);
                        btnSignUp.setEnabled(true);
                    }
                });
    }
}