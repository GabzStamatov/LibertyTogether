package com.example.libertytogether.activities;

import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.ListView;
import android.widget.Spinner;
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

public class ViewFeedbackActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_view_feedback);

        ViewCompat.setOnApplyWindowInsetsListener(
                findViewById(R.id.main), (v, insets) -> {

                    Insets systemBars = insets.getInsets(
                            WindowInsetsCompat.Type.systemBars());

                    v.setPadding(systemBars.left, systemBars.top,
                            systemBars.right, systemBars.bottom);

                    return insets;
                });

        // Connect interface components
        Spinner eventSpinner = findViewById(R.id.spinnerEvents);
        ListView feedbackList = findViewById(R.id.listFeedback);
        Button backButton = findViewById(R.id.btnBack);

        // Connect to Firebase
        FirebaseDatabase database = FirebaseDatabase.getInstance(
                "https://libertytogether-49659-default-rtdb.europe-west1.firebasedatabase.app"
        );

        DatabaseReference eventsRef = database.getReference("Events");
        DatabaseReference feedbackRef = database.getReference("Feedback");

        // Store events and feedback
        ArrayList<Event> eventList = new ArrayList<>();
        ArrayList<String> eventTitles = new ArrayList<>();
        ArrayList<String> feedbackItems = new ArrayList<>();

        // Configure event dropdown
        ArrayAdapter<String> eventAdapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_item,
                eventTitles
        );

        eventAdapter.setDropDownViewResource(
                android.R.layout.simple_spinner_dropdown_item
        );

        eventSpinner.setAdapter(eventAdapter);

        // Configure feedback list
        ArrayAdapter<String> feedbackAdapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_list_item_1,
                feedbackItems
        );

        feedbackList.setAdapter(feedbackAdapter);

        // Retrieve community events
        eventsRef.get().addOnCompleteListener(task -> {

            if (task.isSuccessful()) {

                for (DataSnapshot snapshot : task.getResult().getChildren()) {

                    Event event = snapshot.getValue(Event.class);

                    if (event != null && event.event_id != null) {
                        eventList.add(event);
                        eventTitles.add(event.title);
                    }
                }

                eventAdapter.notifyDataSetChanged();

            } else {

                Toast.makeText(this, "Failed to load events",
                        Toast.LENGTH_SHORT).show();
            }
        });

        // Retrieve feedback for selected event
        eventSpinner.setOnItemSelectedListener(
                new AdapterView.OnItemSelectedListener() {

                    @Override
                    public void onItemSelected(
                            AdapterView<?> parent, View view,
                            int position, long id) {

                        Event selectedEvent = eventList.get(position);

                        feedbackItems.clear();
                        feedbackAdapter.notifyDataSetChanged();

                        feedbackRef.child(selectedEvent.event_id).get()
                                .addOnCompleteListener(task -> {

                                    // Ignore results from a previous selection
                                    if (eventSpinner.getSelectedItemPosition()
                                            != position) {
                                        return;
                                    }

                                    feedbackItems.clear();

                                    if (task.isSuccessful()) {

                                        for (DataSnapshot snapshot :
                                                task.getResult().getChildren()) {

                                            String question = snapshot
                                                    .child("question")
                                                    .getValue(String.class);

                                            String answer = snapshot
                                                    .child("answer")
                                                    .getValue(String.class);

                                            feedbackItems.add(
                                                    "Question: " + question
                                                            + "\nAnswer: " + answer
                                            );
                                        }

                                        if (feedbackItems.isEmpty()) {
                                            feedbackItems.add(
                                                    "No feedback submitted yet"
                                            );
                                        }

                                    } else {

                                        Toast.makeText(
                                                ViewFeedbackActivity.this,
                                                "Failed to load feedback",
                                                Toast.LENGTH_SHORT
                                        ).show();
                                    }

                                    feedbackAdapter.notifyDataSetChanged();
                                });
                    }

                    @Override
                    public void onNothingSelected(AdapterView<?> parent) {
                    }
                });

        // Return to administrator dashboard
        backButton.setOnClickListener(v -> finish());
    }
}