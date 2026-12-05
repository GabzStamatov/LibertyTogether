package com.example.libertytogether.activities;

import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.ArrayAdapter;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.libertytogether.R;
import com.example.libertytogether.models.Event;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.DataSnapshot;

import java.util.ArrayList;

public class CreateSurveyActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_survey_create);

        ViewCompat.setOnApplyWindowInsetsListener(
                findViewById(R.id.main), (v, insets) -> {

                    Insets systemBars = insets.getInsets(
                            WindowInsetsCompat.Type.systemBars());

                    v.setPadding(systemBars.left, systemBars.top,
                            systemBars.right, systemBars.bottom);

                    return insets;
                });

        // Connect survey form components
        Spinner eventSpinner = findViewById(R.id.spinnerEvents);
        EditText questionInput = findViewById(R.id.editQuestion);
        Button saveButton = findViewById(R.id.btnSaveSurvey);
        Button backButton = findViewById(R.id.btnBack);

        // Connect to Firebase
        FirebaseDatabase database = FirebaseDatabase.getInstance(
                "https://libertytogether-49659-default-rtdb.europe-west1.firebasedatabase.app"
        );

        DatabaseReference eventsRef = database.getReference("Events");
        DatabaseReference surveysRef = database.getReference("Surveys");

        // Store events and their titles
        ArrayList<Event> eventList = new ArrayList<>();
        ArrayList<String> eventTitles = new ArrayList<>();

        // Configure event dropdown
        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_item,
                eventTitles
        );

        adapter.setDropDownViewResource(
                android.R.layout.simple_spinner_dropdown_item
        );

        eventSpinner.setAdapter(adapter);

        // Retrieve community events
        eventsRef.get().addOnCompleteListener(task -> {

            if (task.isSuccessful()) {

                eventList.clear();
                eventTitles.clear();

                for (DataSnapshot snapshot :
                        task.getResult().getChildren()) {

                    Event event = snapshot.getValue(Event.class);

                    if (event != null && event.event_id != null) {
                        eventList.add(event);
                        eventTitles.add(event.title);
                    }
                }

                adapter.notifyDataSetChanged();

            } else {
                Toast.makeText(this, "Failed to load events",
                        Toast.LENGTH_SHORT).show();
            }
        });

        // Validate and save survey
        saveButton.setOnClickListener(v -> {

            int position = eventSpinner.getSelectedItemPosition();

            String question = questionInput.getText().toString().trim();

            if (position < 0 || position >= eventList.size()) {
                Toast.makeText(this, "Please select an event",
                        Toast.LENGTH_SHORT).show();
                return;
            }

            if (question.isEmpty()) {
                Toast.makeText(this, "Please enter a question",
                        Toast.LENGTH_SHORT).show();
                return;
            }

            Event selectedEvent = eventList.get(position);

            // Prevent duplicate submissions
            saveButton.setEnabled(false);

            // Save survey question for selected event
            surveysRef.child(selectedEvent.event_id)
                    .child("question")
                    .setValue(question)
                    .addOnCompleteListener(task -> {

                        saveButton.setEnabled(true);

                        if (task.isSuccessful()) {

                            Toast.makeText(this,
                                    "Survey saved successfully",
                                    Toast.LENGTH_SHORT).show();

                            questionInput.setText("");

                        } else {

                            Toast.makeText(this,
                                    "Failed to save survey",
                                    Toast.LENGTH_SHORT).show();
                        }
                    });
        });

        // Return to administrator dashboard
        backButton.setOnClickListener(v -> finish());
    }
}