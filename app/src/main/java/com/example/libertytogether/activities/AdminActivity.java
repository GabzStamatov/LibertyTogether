package com.example.libertytogether.activities;

import android.os.Bundle;
import android.content.Intent;
import android.widget.Button;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.libertytogether.R;
import com.google.firebase.auth.FirebaseAuth;

public class AdminActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_admin);

        ViewCompat.setOnApplyWindowInsetsListener(
                findViewById(R.id.main), (v, insets) -> {

                    Insets systemBars = insets.getInsets(
                            WindowInsetsCompat.Type.systemBars());

                    v.setPadding(systemBars.left, systemBars.top,
                            systemBars.right, systemBars.bottom);

                    return insets;
                });

        // Initialise Firebase Authentication
        FirebaseAuth auth = FirebaseAuth.getInstance();

        // Connect dashboard buttons
        Button logoutButton = findViewById(R.id.btnLogout);
        Button addEventButton = findViewById(R.id.btnAddEvent);
        Button createSurveyButton = findViewById(R.id.btnCreateSurvey);
        Button viewFeedbackButton = findViewById(R.id.btnViewFeedback);

        // Open event creation activity
        addEventButton.setOnClickListener(v -> {
            Intent intent = new Intent(
                    AdminActivity.this, AddEventActivity.class
            );
            startActivity(intent);
        });

        // Open survey creation activity
        createSurveyButton.setOnClickListener(v -> {
            Intent intent = new Intent(
                    AdminActivity.this, CreateSurveyActivity.class
            );
            startActivity(intent);
        });

        // Open event feedback activity
        viewFeedbackButton.setOnClickListener(v -> {
            Intent intent = new Intent(
                    AdminActivity.this, ViewFeedbackActivity.class
            );
            startActivity(intent);
        });

        // Logout button listener
        logoutButton.setOnClickListener(v -> {

            auth.signOut();

            Intent intent = new Intent(
                    AdminActivity.this, LoginActivity.class
            );

            startActivity(intent);
            finish();
        });
    }
}