package com.example.aiquizapp;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException;
import com.google.firebase.auth.FirebaseAuthInvalidUserException;
import com.google.firebase.auth.FirebaseUser;
import com.example.aiquizapp.util.PreferenceManager;

public class LoginActivity extends AppCompatActivity {

    private TextInputEditText etEmail, etPassword;
    private MaterialButton btnSignIn;
    private FirebaseAuth mAuth;
    private PreferenceManager preferenceManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        
        mAuth = FirebaseAuth.getInstance();
        preferenceManager = new PreferenceManager(this);
        
        // Check if user is already signed in
        FirebaseUser currentUser = mAuth.getCurrentUser();
        if (currentUser != null) {
            syncUserNameToPreferences(currentUser);
            navigateToMain();
            return;
        }

        setContentView(R.layout.activity_login);

        etEmail = findViewById(R.id.etEmail);
        etPassword = findViewById(R.id.etPassword);
        btnSignIn = findViewById(R.id.btnSignIn);
        MaterialButton btnGoogle = findViewById(R.id.btnGoogle);

        if (btnSignIn != null) {
            btnSignIn.setOnClickListener(v -> loginUser());
        }

        if (btnGoogle != null) {
            btnGoogle.setOnClickListener(v -> {
                Toast.makeText(this, "Google Sign-In coming soon!", Toast.LENGTH_SHORT).show();
            });
        }

        TextView tvSignUp = findViewById(R.id.tvSignUp);
        if (tvSignUp != null) {
            tvSignUp.setOnClickListener(v -> {
                Intent intent = new Intent(LoginActivity.this, SignUpActivity.class);
                startActivity(intent);
            });
        }

        TextView tvForgotPassword = findViewById(R.id.tvForgotPassword);
        if (tvForgotPassword != null) {
            tvForgotPassword.setOnClickListener(v -> {
                Intent intent = new Intent(LoginActivity.this, ForgotPasswordActivity.class);
                startActivity(intent);
            });
        }
    }

    private void loginUser() {
        String email = etEmail.getText().toString().trim();
        String password = etPassword.getText().toString().trim();

        if (TextUtils.isEmpty(email)) {
            etEmail.setError("Email is required");
            etEmail.requestFocus();
            return;
        }

        if (TextUtils.isEmpty(password)) {
            etPassword.setError("Password is required");
            etPassword.requestFocus();
            return;
        }

        btnSignIn.setEnabled(false);
        btnSignIn.setText("Signing in...");

        mAuth.signInWithEmailAndPassword(email, password)
            .addOnCompleteListener(this, task -> {
                if (task.isSuccessful()) {
                    FirebaseUser user = mAuth.getCurrentUser();
                    if (user != null) {
                        syncUserNameToPreferences(user);
                    }
                    navigateToMain();
                } else {
                    btnSignIn.setEnabled(true);
                    btnSignIn.setText("Sign In");
                    String message = "Sign in failed. Please try again.";
                    Exception error = task.getException();
                    if (error instanceof FirebaseAuthInvalidUserException) {
                        message = "No account found with this email. Please sign up first.";
                    } else if (error instanceof FirebaseAuthInvalidCredentialsException) {
                        message = "Incorrect email or password.";
                    } else if (error != null && error.getMessage() != null
                            && error.getMessage().toLowerCase().contains("network")) {
                        message = "Network error. Check your internet connection and try again.";
                    }
                    Toast.makeText(LoginActivity.this, message, Toast.LENGTH_LONG).show();
                }
            });
    }

    private void navigateToMain() {
        Intent intent = new Intent(LoginActivity.this, MainActivity.class);
        startActivity(intent);
        finish();
    }

    private void syncUserNameToPreferences(FirebaseUser user) {
        if (user == null) return;

        String name = user.getDisplayName();
        if (!TextUtils.isEmpty(name)) {
            preferenceManager.setUserName(name.trim());
            return;
        }

        String email = user.getEmail();
        if (!TextUtils.isEmpty(email) && email.contains("@")) {
            String emailPrefix = email.substring(0, email.indexOf('@')).trim();
            if (!emailPrefix.isEmpty()) {
                String normalized = Character.toUpperCase(emailPrefix.charAt(0))
                        + emailPrefix.substring(1);
                preferenceManager.setUserName(normalized);
            }
        }
    }
}
