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
import android.widget.Toast;

import com.example.libertytogether.models.Event;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.DatabaseReference;

import java.util.ArrayList;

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

        // Connect to Firebase events
        FirebaseDatabase database = FirebaseDatabase.getInstance(
                "https://libertytogether-49659-default-rtdb.europe-west1.firebasedatabase.app"
        );

        DatabaseReference eventsRef = database.getReference("Events");

        // Connect buttons
        Button saveButton = findViewById(R.id.btnSaveEvent);
        Button backButton = findViewById(R.id.btnBack);

        // Return to administrator dashboard
        backButton.setOnClickListener(v -> finish());

        // Retrieve and validate event information
        saveButton.setOnClickListener(v -> {

            String title = titleInput.getText().toString().trim();
            String description = descriptionInput.getText().toString().trim();
            String category = categoryInput.getText().toString().trim();
            String organisation = organisationInput.getText().toString().trim();
            String start = startInput.getText().toString().trim();
            String end = endInput.getText().toString().trim();
            String venue = venueInput.getText().toString().trim();
            String address = addressInput.getText().toString().trim();
            String latitude = latitudeInput.getText().toString().trim();
            String longitude = longitudeInput.getText().toString().trim();
            String capacity = capacityInput.getText().toString().trim();

            boolean isFree = freeInput.isChecked();

            // Check for empty fields
            if (title.isEmpty() || description.isEmpty() ||
                    category.isEmpty() || organisation.isEmpty() ||
                    start.isEmpty() || end.isEmpty() ||
                    venue.isEmpty() || address.isEmpty() ||
                    latitude.isEmpty() || longitude.isEmpty() ||
                    capacity.isEmpty()) {
                Toast.makeText(this, "Please complete all fields",
                        Toast.LENGTH_SHORT).show();
                return;
            }

            // Validate numerical inputs
            try {
                double lat = Double.parseDouble(latitude);
                double lng = Double.parseDouble(longitude);
                int eventCapacity = Integer.parseInt(capacity);

                if (lat < -90 || lat > 90 ||
                        lng < -180 || lng > 180 ||
                        eventCapacity <= 0) {

                    Toast.makeText(this, "Invalid coordinates or capacity",
                            Toast.LENGTH_SHORT).show();
                    return;
                }

            } catch (NumberFormatException e) {
                Toast.makeText(this, "Invalid numerical input",
                        Toast.LENGTH_SHORT).show();
                return;
            }

            // Generate a unique event key
            DatabaseReference newEventRef = eventsRef.push();

            // Create event
            Event event = new Event();

            event.event_id = newEventRef.getKey();
            event.title = title;
            event.description = description;
            event.category = category;
            event.capacity = Integer.parseInt(capacity);
            event.is_free = isFree;

            // Event organisation
            event.partner_organization = new Event.PartnerOrganization();
            event.partner_organization.name = organisation;

            // Event date and time
            event.datetime = new Event.DateTime();
            event.datetime.start = start;
            event.datetime.end = end;
            event.datetime.recurrence = "none";

            // Event location
            event.location = new Event.Location();
            event.location.venue_name = venue;
            event.location.address = address;

            // Event coordinates
            event.location.coordinates = new Event.Coordinates();
            event.location.coordinates.lat = Double.parseDouble(latitude);
            event.location.coordinates.lng = Double.parseDouble(longitude);

            event.accessibility = new ArrayList<>();

            saveButton.setEnabled(false);

            // Save event to Firebase
            newEventRef.setValue(event).addOnCompleteListener(task -> {

                saveButton.setEnabled(true);

                if (task.isSuccessful()) {
                    Toast.makeText(this, "Event saved successfully",
                            Toast.LENGTH_SHORT).show();
                    // Clear form after successful submission
                    titleInput.setText("");
                    descriptionInput.setText("");
                    categoryInput.setText("");
                    organisationInput.setText("");
                    startInput.setText("");
                    endInput.setText("");
                    venueInput.setText("");
                    addressInput.setText("");
                    latitudeInput.setText("");
                    longitudeInput.setText("");
                    capacityInput.setText("");
                    freeInput.setChecked(false);
                } else {
                    Toast.makeText(this, "Failed to save event",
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