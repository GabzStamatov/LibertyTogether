package com.example.libertytogether;

import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;
import android.util.Patterns;
import com.google.firebase.auth.FirebaseAuth;
import android.content.Intent;

import android.os.Bundle;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class LoginActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_login);

        // Initialise Firebase Authentication
        FirebaseAuth auth = FirebaseAuth.getInstance();

        // Connect input fields
        EditText emailInput = findViewById(R.id.editEmail);
        EditText passwordInput = findViewById(R.id.editPassword);

        // Connect buttons
        Button loginButton = findViewById(R.id.btnLogin);
        Button registerButton = findViewById(R.id.btnRegister);

        // Login button listener
        loginButton.setOnClickListener(v -> {

            // Retrieve user input
            String email = emailInput.getText().toString().trim();
            String password = passwordInput.getText().toString();

            // Check if fields are empty
            if (email.isEmpty() || password.isEmpty()) {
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

            // Authenticate user with Firebase
            auth.signInWithEmailAndPassword(email, password)
                    .addOnCompleteListener(task -> {

                        if (task.isSuccessful()) {
                            Toast.makeText(this, "Login successful",
                                    Toast.LENGTH_SHORT).show();
                        } else {
                            Toast.makeText(this, "Invalid email or password",
                                    Toast.LENGTH_SHORT).show();
                        }

                    });
        });

        // Register button listener
        registerButton.setOnClickListener(v -> {

            // Open the registration activity
            Intent intent = new Intent(LoginActivity.this, RegisterActivity.class);
            startActivity(intent);

        });









        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
    }
}