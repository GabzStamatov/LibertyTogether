package com.example.libertytogether.activities;

import android.os.Bundle;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import android.content.Intent;
import android.widget.Button;

import com.example.libertytogether.R;
import com.google.firebase.auth.FirebaseAuth;

public class AdminActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_admin);

        // Initialise Firebase Authentication
        FirebaseAuth auth = FirebaseAuth.getInstance();

        // Connect logout button
        Button logoutButton = findViewById(R.id.btnLogout);

        Button addEventButton = findViewById(R.id.btnAddEvent);

        // Logout button listener
        logoutButton.setOnClickListener(v -> {

            // Sign out from Firebase
            auth.signOut();

            // Return to login screen
            Intent intent = new Intent(AdminActivity.this, LoginActivity.class);
            startActivity(intent);
            finish();

        });

        // Open event creation activity
        addEventButton.setOnClickListener(v -> {
            Intent intent = new Intent(
                    AdminActivity.this,
                    AddEventActivity.class
            );
            startActivity(intent);
        });





        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
    }
}