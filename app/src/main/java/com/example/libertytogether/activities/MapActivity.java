package com.example.libertytogether.activities;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.libertytogether.R;
import com.example.libertytogether.models.Event;

import com.google.android.gms.maps.CameraUpdateFactory;
import com.google.android.gms.maps.GoogleMap;
import com.google.android.gms.maps.OnMapReadyCallback;
import com.google.android.gms.maps.SupportMapFragment;
import com.google.android.gms.maps.model.LatLng;
import com.google.android.gms.maps.model.Marker;
import com.google.android.gms.maps.model.MarkerOptions;

import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

import java.util.ArrayList;

public class MapActivity extends AppCompatActivity
        implements OnMapReadyCallback {

    private GoogleMap googleMap;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_map);

        ViewCompat.setOnApplyWindowInsetsListener(
                findViewById(R.id.main), (v, insets) -> {

                    Insets systemBars = insets.getInsets(
                            WindowInsetsCompat.Type.systemBars());

                    v.setPadding(systemBars.left, systemBars.top,
                            systemBars.right, systemBars.bottom);

                    return insets;
                });

        // Initialise Google Maps
        SupportMapFragment mapFragment =
                (SupportMapFragment) getSupportFragmentManager()
                        .findFragmentById(R.id.map);

        if (mapFragment != null) {
            mapFragment.getMapAsync(this);
        }

        // Back button
        Button backButton = findViewById(R.id.btnBack);

        backButton.setOnClickListener(v -> finish());

        // Map filter buttons
        Button nearMeButton = findViewById(R.id.btnNearMe);
        Button allEventsButton = findViewById(R.id.btnAllEvents);

        allEventsButton.setOnClickListener(v -> {
            if (googleMap != null) {
                googleMap.clear();
                loadEvents();
            }
        });
    }

    // Called when Google Maps is ready
    @Override
    public void onMapReady(GoogleMap map) {

        googleMap = map;

        // Centre map on Dublin
        LatLng dublin = new LatLng(53.3498, -6.2603);

        googleMap.moveCamera(
                CameraUpdateFactory.newLatLngZoom(dublin, 11)
        );

        // Retrieve community events
        loadEvents();

        // Open event details when information window is selected
        googleMap.setOnInfoWindowClickListener(marker -> {

            Event selectedEvent = (Event) marker.getTag();

            if (selectedEvent != null) {

                Intent intent = new Intent(
                        MapActivity.this,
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
            }
        });
    }

    // Retrieve events from Firebase
    private void loadEvents() {

        FirebaseDatabase database = FirebaseDatabase.getInstance(
                "https://libertytogether-49659-default-rtdb.europe-west1.firebasedatabase.app"
        );

        DatabaseReference eventsRef =
                database.getReference("Events");

        eventsRef.get().addOnCompleteListener(task -> {

            if (task.isSuccessful()) {

                for (DataSnapshot snapshot :
                        task.getResult().getChildren()) {

                    Event event = snapshot.getValue(Event.class);

                    if (event != null &&
                            event.location != null &&
                            event.location.coordinates != null) {

                        // Retrieve event coordinates
                        LatLng eventPosition = new LatLng(
                                event.location.coordinates.lat,
                                event.location.coordinates.lng
                        );

                        // Add marker to map
                        Marker marker = googleMap.addMarker(
                                new MarkerOptions()
                                        .position(eventPosition)
                                        .title(event.title)
                                        .snippet(event.category + " - Tap for details")
                        );

                        // Associate event with marker
                        if (marker != null) {
                            marker.setTag(event);
                        }
                    }
                }

            } else {

                Toast.makeText(this,
                        "Failed to retrieve events",
                        Toast.LENGTH_SHORT).show();
            }
        });
    }
}