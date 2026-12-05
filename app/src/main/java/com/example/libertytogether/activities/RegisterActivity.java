package com.example.libertytogether.activities;

import android.widget.EditText;
import android.widget.Button;
import android.widget.Toast;
import android.util.Patterns;

import com.example.libertytogether.R;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.DatabaseReference;
import java.util.HashMap;

import android.os.Bundle;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class RegisterActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_register);

        // Initialise Firebase Authentication
        FirebaseAuth auth = FirebaseAuth.getInstance();

        // Connect to Firebase Realtime Database
        FirebaseDatabase database = FirebaseDatabase.getInstance(
                "https://libertytogether-49659-default-rtdb.europe-west1.firebasedatabase.app");

        // Reference the Users node
        DatabaseReference usersRef = database.getReference("Users");

        // Connect input fields
        EditText nameInput = findViewById(R.id.editName);
        EditText emailInput = findViewById(R.id.editEmail);
        EditText passwordInput = findViewById(R.id.editPassword);
        EditText confirmPasswordInput = findViewById(R.id.editConfirmPassword);

        // Connect buttons
        Button registerButton = findViewById(R.id.btnRegister);
        Button backToLoginButton = findViewById(R.id.btnBackToLogin);

        // Return to login screen
        backToLoginButton.setOnClickListener(v -> {
            finish();
        });

        // Register button listener
        registerButton.setOnClickListener(v -> {

            // Retrieve user input
            String name = nameInput.getText().toString().trim();
            String email = emailInput.getText().toString().trim();
            String password = passwordInput.getText().toString();
            String confirmPassword = confirmPasswordInput.getText().toString();

            // Check for empty fields
            if (name.isEmpty() || email.isEmpty() ||
                    password.isEmpty() || confirmPassword.isEmpty()) {
                Toast.makeText(this, "Please fill in all fields",
                        Toast.LENGTH_SHORT).show();
                return;
            }

            // Validate email format
            if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
                Toast.makeText(this, "Invalid email address",
                        Toast.LENGTH_SHORT).show();
                return;
            }

            // Check password length
            if (password.length() < 6) {
                Toast.makeText(this, "Password must contain at least 6 characters",
                        Toast.LENGTH_SHORT).show();
                return;
            }

            // Check if passwords match
            if (!password.equals(confirmPassword)) {
                Toast.makeText(this, "Passwords do not match",
                        Toast.LENGTH_SHORT).show();
                return;
            }

            // Create a new Firebase account
            auth.createUserWithEmailAndPassword(email, password)
                    .addOnCompleteListener(task -> {

                        if (task.isSuccessful() && auth.getCurrentUser() != null) {

                            // Retrieve the newly created user's unique ID
                            String uid = auth.getCurrentUser().getUid();

                            // Create the user profile
                            HashMap<String, String> user = new HashMap<>();

                            user.put("name", name);
                            user.put("email", email);
                            user.put("role", "user");

                            // Save user profile to Realtime Database
                            usersRef.child(uid).setValue(user)
                                    .addOnCompleteListener(databaseTask -> {

                                        if (databaseTask.isSuccessful()) {
                                            Toast.makeText(this, "Registration successful",
                                                    Toast.LENGTH_SHORT).show();

                                            // Sign out and return to login
                                            auth.signOut();
                                            finish();

                                        } else {
                                            Toast.makeText(this, "Failed to save user profile",
                                                    Toast.LENGTH_SHORT).show();
                                        }

                                    });

                        } else {
                            Toast.makeText(this, "Registration failed",
                                    Toast.LENGTH_SHORT).show();
                        }

                    });
        });


        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
    }
}