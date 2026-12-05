package com.example.libertytogether.activities;

import android.os.Bundle;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.libertytogether.R;
import android.widget.Button;

import android.widget.ListView;
import android.widget.ArrayAdapter;
import android.widget.Toast;

import com.example.libertytogether.models.Event;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.DataSnapshot;

import java.util.ArrayList;
import android.content.Intent;

public class SubscriptionsActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_subscriptions_activity);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        // Return to previous activity
        Button backButton = findViewById(R.id.btnBack);
        backButton.setOnClickListener(v -> finish());

        // Connect subscription list
        ListView listSubscriptions = findViewById(R.id.listSubscriptions);

        ArrayList<String> eventTitles = new ArrayList<>();

        ArrayList<Event> subscribedEvents = new ArrayList<>();

        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_list_item_1,
                eventTitles
        );

        listSubscriptions.setAdapter(adapter);

        // Connect to Firebase
        FirebaseAuth auth = FirebaseAuth.getInstance();

        FirebaseDatabase database = FirebaseDatabase.getInstance(
                "https://libertytogether-49659-default-rtdb.europe-west1.firebasedatabase.app"
        );

        DatabaseReference subscriptionsRef =
                database.getReference("Subscriptions");

        DatabaseReference eventsRef =
                database.getReference("Events");

        if (auth.getCurrentUser() == null) {
            finish();
            return;
        }

        String uid = auth.getCurrentUser().getUid();

        // Retrieve the user's subscriptions
        subscriptionsRef.child(uid).get()
                .addOnCompleteListener(subscriptionTask -> {

                    if (subscriptionTask.isSuccessful()) {

                        DataSnapshot subscriptions =
                                subscriptionTask.getResult();

                        eventsRef.get().addOnCompleteListener(eventTask -> {

                            if (eventTask.isSuccessful()) {

                                eventTitles.clear();

                                subscribedEvents.clear();

                                for (DataSnapshot snapshot :
                                        eventTask.getResult().getChildren()) {

                                    Event event = snapshot.getValue(Event.class);

                                    if (event != null && event.event_id != null
                                            && subscriptions.hasChild(event.event_id)) {

                                        eventTitles.add(event.title);
                                        subscribedEvents.add(event);
                                    }
                                }

                                adapter.notifyDataSetChanged();

                            } else {
                                Toast.makeText(this, "Failed to load events",
                                        Toast.LENGTH_SHORT).show();
                            }
                        });

                    } else {
                        Toast.makeText(this, "Failed to load subscriptions",
                                Toast.LENGTH_SHORT).show();
                    }
                });

        // Open selected subscribed event
        listSubscriptions.setOnItemClickListener((parent, view, position, id) -> {

            Event selectedEvent = subscribedEvents.get(position);

            Intent intent = new Intent(
                    SubscriptionsActivity.this,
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

            if (selectedEvent.accessibility != null) {
                bundle.putStringArrayList("accessibility",
                        new ArrayList<>(selectedEvent.accessibility));
            }

            intent.putExtras(bundle);
            startActivity(intent);
        });
    }
}