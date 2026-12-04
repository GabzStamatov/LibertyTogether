package com.example.libertytogether.activities;

import android.os.Bundle;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.libertytogether.R;

import android.widget.EditText;
import android.widget.Button;
import android.widget.CheckBox;

public class AddEventActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_add_event);
        // Connect form inputs
        EditText titleInput = findViewById(R.id.editTitle);
        EditText descriptionInput = findViewById(R.id.editDescription);
        EditText categoryInput = findViewById(R.id.editCategory);
        EditText organisationInput = findViewById(R.id.editOrganisation);
        EditText startInput = findViewById(R.id.editStart);
        EditText endInput = findViewById(R.id.editEnd);
        EditText venueInput = findViewById(R.id.editVenue);
        EditText addressInput = findViewById(R.id.editAddress);
        EditText latitudeInput = findViewById(R.id.editLatitude);
        EditText longitudeInput = findViewById(R.id.editLongitude);
        EditText capacityInput = findViewById(R.id.editCapacity);
        CheckBox freeInput = findViewById(R.id.checkFree);

        // Connect buttons
        Button saveButton = findViewById(R.id.btnSaveEvent);
        Button backButton = findViewById(R.id.btnBack);

        // Return to administrator dashboard
        backButton.setOnClickListener(v -> finish());


        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
    }
}