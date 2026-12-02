package com.example.libertytogether.activities;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.ListView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.libertytogether.R;
import com.example.libertytogether.models.Event;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

import java.util.ArrayList;

public class HomeActivity extends AppCompatActivity {

    private ArrayList<Event> eventList = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_home);

        ViewCompat.setOnApplyWindowInsetsListener(
                findViewById(R.id.main), (v, insets) -> {

                    Insets systemBars = insets.getInsets(
                            WindowInsetsCompat.Type.systemBars());

                    v.setPadding(systemBars.left, systemBars.top,
                            systemBars.right, systemBars.bottom);

                    return insets;
                });

        // Firebase Authentication
        FirebaseAuth auth = FirebaseAuth.getInstance();

        // Firebase Realtime Database
        FirebaseDatabase database = FirebaseDatabase.getInstance(
                "https://libertytogether-49659-default-rtdb.europe-west1.firebasedatabase.app"
        );

        DatabaseReference eventsRef = database.getReference("Events");

        // Connect XML components
        ListView listEvents = findViewById(R.id.listEvents);
        Button logoutButton = findViewById(R.id.btnLogout);

        // Store event titles
        ArrayList<String> eventTitles = new ArrayList<>();

        // Create adapter
        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_list_item_1,
                eventTitles
        );

        listEvents.setAdapter(adapter);

        // Retrieve community events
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

                        Log.d("CommunityEvents", event.title);
                    }
                }

                adapter.notifyDataSetChanged();

                Log.d("CommunityEvents",
                        "Total events: " + eventList.size());

            } else {

                Log.e("CommunityEvents",
                        "Failed to retrieve events",
                        task.getException());
            }
        });

        // Handle event selection
        listEvents.setOnItemClickListener(
                (parent, view, position, id) -> {

                    Event selectedEvent = eventList.get(position);

                    Intent intent = new Intent(
                            HomeActivity.this,
                            EventDetailsActivity.class
                    );

                    Bundle bundle = new Bundle();

                    bundle.putString("event_id", selectedEvent.event_id);
                    bundle.putString("title", selectedEvent.title);
                    bundle.putString("category", selectedEvent.category);
                    bundle.putString("description", selectedEvent.description);

                    bundle.putString("start", selectedEvent.datetime.start);
                    bundle.putString("end", selectedEvent.datetime.end);
                    bundle.putString("recurrence",
                            selectedEvent.datetime.recurrence);

                    bundle.putString("venue",
                            selectedEvent.location.venue_name);

                    bundle.putString("address",
                            selectedEvent.location.address);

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

        // Logout functionality
        logoutButton.setOnClickListener(v -> {

            auth.signOut();

            Intent intent = new Intent(
                    HomeActivity.this,
                    LoginActivity.class
            );

            startActivity(intent);
            finish();

        });
    }
}