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

import android.widget.CalendarView;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

import java.util.ArrayList;
import android.content.Intent;

public class CalendarActivity extends AppCompatActivity {

    private ArrayList<Event> eventList = new ArrayList<>();
    private ArrayList<String> eventTitles = new ArrayList<>();

    private ArrayList<Event> filteredEvents = new ArrayList<>();
    private String selectedDate;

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
        CalendarView calendarView = findViewById(R.id.calendarView);

        // Set up event list adapter
        adapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_list_item_1,
                eventTitles
        );

        listEvents.setAdapter(adapter);

        // Retrieve the initially selected date
        SimpleDateFormat dateFormat =
                new SimpleDateFormat("yyyy-MM-dd", Locale.US);

        selectedDate = dateFormat.format(
                new Date(calendarView.getDate())
        );

        // Filter events when a date is selected
        calendarView.setOnDateChangeListener(
                (view, year, month, dayOfMonth) -> {

                    selectedDate = String.format(
                            Locale.US,
                            "%04d-%02d-%02d",
                            year,
                            month + 1,
                            dayOfMonth
                    );

                    filterEvents();
                });

        // Retrieve events from Firebase
        loadEvents();

        // Open selected event details
        listEvents.setOnItemClickListener(
                (parent, view, position, id) -> {

                    Event selectedEvent = filteredEvents.get(position);

                    Intent intent = new Intent(
                            CalendarActivity.this,
                            EventDetailsActivity.class
                    );

                    Bundle bundle = new Bundle();

                    bundle.putString("event_id", selectedEvent.event_id);
                    bundle.putString("title", selectedEvent.title);
                    bundle.putString("category", selectedEvent.category);
                    bundle.putString("description", selectedEvent.description);

                    bundle.putString("start", selectedEvent.datetime.start);
                    bundle.putString("end", selectedEvent.datetime.end);
                    bundle.putString("recurrence", selectedEvent.datetime.recurrence);

                    bundle.putString("venue", selectedEvent.location.venue_name);
                    bundle.putString("address", selectedEvent.location.address);

                    bundle.putString("organisation",
                            selectedEvent.partner_organization.name);

                    bundle.putInt("capacity", selectedEvent.capacity);
                    bundle.putBoolean("is_free", selectedEvent.is_free);

                    bundle.putStringArrayList("accessibility",
                            selectedEvent.accessibility == null
                                    ? new ArrayList<>()
                                    : new ArrayList<>(selectedEvent.accessibility));

                    intent.putExtras(bundle);
                    startActivity(intent);
                });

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
                    }
                }

                filterEvents();

            } else {

                Toast.makeText(this,
                        "Failed to retrieve events",
                        Toast.LENGTH_SHORT).show();
            }
        });
    }
    // Display events matching the selected date
    private void filterEvents() {

        filteredEvents.clear();
        eventTitles.clear();

        for (Event event : eventList) {

            if (event.datetime != null &&
                    event.datetime.start != null &&
                    event.datetime.start.startsWith(selectedDate)) {

                filteredEvents.add(event);
                eventTitles.add(event.title);
            }
        }

        adapter.notifyDataSetChanged();
    }
}