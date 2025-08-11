package com.example.dorkar;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.RadioGroup;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;
import com.example.dorkar.models.User;
import java.util.HashMap;
import java.util.Map;

public class RegisterActivity extends AppCompatActivity {
    private FirebaseAuth mAuth;
    private FirebaseFirestore db;
    private TextInputEditText nameInput, emailInput, passwordInput, phoneInput;
    private TextInputEditText businessNameInput, businessDescriptionInput;
    private TextInputLayout businessNameLayout, businessDescriptionLayout;
    private RadioGroup userTypeGroup;
    private MaterialButton registerButton;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);

        // Initialize Firebase
        mAuth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();

        // Initialize views
        nameInput = findViewById(R.id.name_input);
        emailInput = findViewById(R.id.email_input);
        passwordInput = findViewById(R.id.password_input);
        phoneInput = findViewById(R.id.phone_input);
        businessNameInput = findViewById(R.id.business_name_input);
        businessDescriptionInput = findViewById(R.id.business_description_input);
        businessNameLayout = findViewById(R.id.business_name_layout);
        businessDescriptionLayout = findViewById(R.id.business_description_layout);
        userTypeGroup = findViewById(R.id.user_type_group);
        registerButton = findViewById(R.id.register_button);

        // Set up user type selection listener
        userTypeGroup.setOnCheckedChangeListener((group, checkedId) -> {
            boolean isProvider = checkedId == R.id.provider_radio;
            businessNameLayout.setVisibility(isProvider ? View.VISIBLE : View.GONE);
            businessDescriptionLayout.setVisibility(isProvider ? View.VISIBLE : View.GONE);
        });

        // Set click listeners
        registerButton.setOnClickListener(v -> registerUser());
        findViewById(R.id.login_link).setOnClickListener(v -> {
            startActivity(new Intent(RegisterActivity.this, LoginActivity.class));
            finish();
        });
    }

    private void registerUser() {
        String name = nameInput.getText().toString().trim();
        String email = emailInput.getText().toString().trim();
        String password = passwordInput.getText().toString().trim();
        String phone = phoneInput.getText().toString().trim();
        boolean isProvider = userTypeGroup.getCheckedRadioButtonId() == R.id.provider_radio;
        String userType = isProvider ? User.ROLE_PROVIDER : User.ROLE_CUSTOMER;

        // Validate input
        if (name.isEmpty() || email.isEmpty() || password.isEmpty() || phone.isEmpty()) {
            Toast.makeText(this, "Please fill all required fields", Toast.LENGTH_SHORT).show();
            return;
        }

        if (isProvider && (businessNameInput.getText().toString().trim().isEmpty() || 
            businessDescriptionInput.getText().toString().trim().isEmpty())) {
            Toast.makeText(this, "Please fill all business details", Toast.LENGTH_SHORT).show();
            return;
        }

        if (password.length() < 6) {
            Toast.makeText(this, "Password must be at least 6 characters", Toast.LENGTH_SHORT).show();
            return;
        }

        // Show loading state
        registerButton.setEnabled(false);
        registerButton.setText("Registering...");

        // Create user with Firebase Auth
        mAuth.createUserWithEmailAndPassword(email, password)
                .addOnCompleteListener(this, task -> {
                    if (task.isSuccessful()) {
                        // Registration success, save additional user data
                        String userId = mAuth.getCurrentUser().getUid();
                        saveUserData(userId, name, email, phone, userType, isProvider);
                    } else {
                        // Registration failed
                        Toast.makeText(RegisterActivity.this,
                            "Registration failed: " + task.getException().getMessage(),
                            Toast.LENGTH_SHORT).show();
                        registerButton.setEnabled(true);
                        registerButton.setText("Register");
                    }
                });
    }

    private void saveUserData(String userId, String name, String email, String phone, 
                            String userType, boolean isProvider) {
        User user = new User(userId, name, email, userType);
        user.setPhoneNumber(phone);

        if (isProvider) {
            user.setBusinessName(businessNameInput.getText().toString().trim());
            user.setBusinessDescription(businessDescriptionInput.getText().toString().trim());
            user.setAvailable(true);
        }

        db.collection("users").document(userId)
                .set(user)
                .addOnSuccessListener(aVoid -> {
                    // Data saved successfully
                    startActivity(new Intent(RegisterActivity.this, MainActivity.class));
                    finish();
                })
                .addOnFailureListener(e -> {
                    // Error saving data
                    Toast.makeText(RegisterActivity.this,
                        "Error saving user data: " + e.getMessage(),
                        Toast.LENGTH_SHORT).show();
                    registerButton.setEnabled(true);
                    registerButton.setText("Register");
                });
    }
} 