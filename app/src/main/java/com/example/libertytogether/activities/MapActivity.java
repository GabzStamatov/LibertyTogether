package com.example.libertytogether.activities;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.location.Location;
import android.location.LocationManager;
import android.location.LocationListener;
import android.os.Bundle;
import android.util.Log;
import android.widget.Button;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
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
    private Location userLocation;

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

        nearMeButton.setOnClickListener(v -> getUserLocation());

        allEventsButton.setOnClickListener(v -> {
            if (googleMap != null) {

                // Remove location filter
                userLocation = null;

                // Centre map on Dublin
                LatLng dublin = new LatLng(53.3498, -6.2603);

                googleMap.moveCamera(
                        CameraUpdateFactory.newLatLngZoom(dublin, 11)
                );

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

    // Retrieve the user's location
    private void getUserLocation() {

        if (ActivityCompat.checkSelfPermission(this,
                Manifest.permission.ACCESS_FINE_LOCATION)
                != PackageManager.PERMISSION_GRANTED) {

            ActivityCompat.requestPermissions(this,
                    new String[]{
                            Manifest.permission.ACCESS_FINE_LOCATION,
                            Manifest.permission.ACCESS_COARSE_LOCATION
                    }, 100);

            return;
        }

        LocationManager locationManager =
                (LocationManager) getSystemService(LOCATION_SERVICE);

        LocationListener locationListener = new LocationListener() {

            @Override
            public void onLocationChanged(Location location) {

                userLocation = location;

                double latitude = location.getLatitude();
                double longitude = location.getLongitude();

                Log.d("UserLocation", latitude + ", " + longitude);

                // Centre map on the user's location
                LatLng userPosition = new LatLng(latitude, longitude);

                googleMap.moveCamera(
                        CameraUpdateFactory.newLatLngZoom(userPosition, 13)
                );

                // Retrieve nearby events
                loadEvents();

                // Stop receiving location updates
                locationManager.removeUpdates(this);
            }
        };

        if (googleMap != null) {
            googleMap.setMyLocationEnabled(true);

            locationManager.requestLocationUpdates(
                    LocationManager.GPS_PROVIDER,
                    0,
                    0,
                    locationListener
            );
        }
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

                googleMap.clear();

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

                        // Filter events based on distance
                        if (userLocation != null) {

                            Location eventLocation = new Location("Event");

                            eventLocation.setLatitude(eventPosition.latitude);
                            eventLocation.setLongitude(eventPosition.longitude);

                            float distance =
                                    userLocation.distanceTo(eventLocation);

                            if (distance > 5000) {
                                continue;
                            }
                        }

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