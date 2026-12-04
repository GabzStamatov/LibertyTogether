package com.example.libertytogether.activities;

import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.ListView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.libertytogether.R;
import com.example.libertytogether.models.Event;

import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

import java.util.ArrayList;

public class CalendarActivity extends AppCompatActivity {

    private ArrayList<Event> eventList = new ArrayList<>();
    private ArrayList<String> eventTitles = new ArrayList<>();

    private ArrayAdapter<String> adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_calendar);

        ViewCompat.setOnApplyWindowInsetsListener(
                findViewById(R.id.main), (v, insets) -> {

                    Insets systemBars = insets.getInsets(
                            WindowInsetsCompat.Type.systemBars());

                    v.setPadding(systemBars.left, systemBars.top,
                            systemBars.right, systemBars.bottom);

                    return insets;
                });

        // Connect interface elements
        ListView listEvents = findViewById(R.id.listCalendarEvents);
        Button backButton = findViewById(R.id.btnBack);

        // Set up event list adapter
        adapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_list_item_1,
                eventTitles
        );

        listEvents.setAdapter(adapter);

        // Retrieve events from Firebase
        loadEvents();

        // Back button
        backButton.setOnClickListener(v -> finish());
    }

    // Retrieve events from Firebase
    private void loadEvents() {

        FirebaseDatabase database = FirebaseDatabase.getInstance(
                "https://libertytogether-49659-default-rtdb.europe-west1.firebasedatabase.app"
        );

        DatabaseReference eventsRef = database.getReference("Events");

        eventsRef.get().addOnCompleteListener(task -> {

            if (task.isSuccessful()) {

                eventList.clear();
                eventTitles.clear();

                for (DataSnapshot snapshot :
                        task.getResult().getChildren()) {

                    Event event = snapshot.getValue(Event.class);

                    if (event != null) {
                        eventList.add(event);
                        eventTitles.add(event.title);
                    }
                }

                adapter.notifyDataSetChanged();

            } else {

                Toast.makeText(this,
                        "Failed to retrieve events",
                        Toast.LENGTH_SHORT).show();
            }
        });
    }
}