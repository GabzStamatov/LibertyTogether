package com.example.libertytogether.activities;

import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;
import java.text.SimpleDateFormat;
import java.text.ParseException;
import java.util.Locale;
import java.util.TimeZone;
import android.content.Intent;
import android.content.ActivityNotFoundException;
import android.provider.CalendarContract;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.libertytogether.R;

import java.util.ArrayList;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.DatabaseReference;
import android.view.View;

public class EventDetailsActivity extends AppCompatActivity {
    private boolean isSubscribed = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_event_details);

        ViewCompat.setOnApplyWindowInsetsListener(
                findViewById(R.id.main), (v, insets) -> {

                    Insets systemBars = insets.getInsets(
                            WindowInsetsCompat.Type.systemBars());

                    v.setPadding(systemBars.left, systemBars.top,
                            systemBars.right, systemBars.bottom);

                    return insets;
                });

        // Connect XML components
        TextView title = findViewById(R.id.txtEventTitle);
        TextView category = findViewById(R.id.txtCategory);
        TextView description = findViewById(R.id.txtDescription);
        TextView dateTime = findViewById(R.id.txtDateTime);
        TextView location = findViewById(R.id.txtLocation);
        TextView organisation = findViewById(R.id.txtOrganisation);
        TextView capacity = findViewById(R.id.txtCapacity);
        TextView cost = findViewById(R.id.txtCost);
        TextView accessibility = findViewById(R.id.txtAccessibility);

        Button backButton = findViewById(R.id.btnBack);
        // Connect to Firebase subscriptions
        FirebaseAuth auth = FirebaseAuth.getInstance();

        // Retrieve Bundle
        Bundle bundle = getIntent().getExtras();

        if (bundle == null) {
            Toast.makeText(this, "Event information unavailable",
                    Toast.LENGTH_SHORT).show();

            finish();
            return;
        }
        Button subscribeButton = findViewById(R.id.btnSubscribe);
        Button reminderButton = findViewById(R.id.btnReminder);
        Button surveyButton = findViewById(R.id.btnSurvey);

        // Connect to Firebase subscriptions
        FirebaseDatabase database = FirebaseDatabase.getInstance(
                "https://libertytogether-49659-default-rtdb.europe-west1.firebasedatabase.app"
        );

        DatabaseReference subscriptionsRef =
                database.getReference("Subscriptions");

        String eventId = bundle.getString("event_id");
        // Check whether the event has a survey
        DatabaseReference surveysRef = database.getReference("Surveys");

        if (eventId != null) {

            surveysRef.child(eventId).child("question").get()
                    .addOnCompleteListener(task -> {

                        if (task.isSuccessful()
                                && task.getResult().exists()) {

                            surveyButton.setVisibility(View.VISIBLE);
                        }
                    });
        }

        // Check whether the user is already subscribed
        subscribeButton.setEnabled(false);

        if (auth.getCurrentUser() != null && eventId != null) {

            String uid = auth.getCurrentUser().getUid();

            subscriptionsRef.child(uid).child(eventId).get()
                    .addOnCompleteListener(task -> {

                        if (task.isSuccessful()) {

                            isSubscribed = task.getResult().exists();

                            subscribeButton.setText(
                                    isSubscribed ? "Unsubscribe" : "Subscribe"
                            );

                            subscribeButton.setEnabled(true);

                        } else {
                            Toast.makeText(this,
                                    "Failed to check subscription",
                                    Toast.LENGTH_SHORT).show();
                        }
                    });
        }


        // Subscribe or unsubscribe from selected event
        subscribeButton.setOnClickListener(v -> {

            if (auth.getCurrentUser() == null || eventId == null) {
                return;
            }

            String uid = auth.getCurrentUser().getUid();

            DatabaseReference subscriptionRef =
                    subscriptionsRef.child(uid).child(eventId);

            subscribeButton.setEnabled(false);

            if (isSubscribed) {

                // Remove subscription
                subscriptionRef.removeValue()
                        .addOnCompleteListener(task -> {

                            subscribeButton.setEnabled(true);

                            if (task.isSuccessful()) {
                                isSubscribed = false;
                                subscribeButton.setText("Subscribe");

                                Toast.makeText(this, "Unsubscribed successfully",
                                        Toast.LENGTH_SHORT).show();
                            } else {
                                Toast.makeText(this, "Unsubscribe failed",
                                        Toast.LENGTH_SHORT).show();
                            }
                        });

            } else {

                // Save subscription
                subscriptionRef.setValue(true)
                        .addOnCompleteListener(task -> {

                            subscribeButton.setEnabled(true);

                            if (task.isSuccessful()) {
                                isSubscribed = true;
                                subscribeButton.setText("Unsubscribe");

                                Toast.makeText(this, "Subscribed successfully",
                                        Toast.LENGTH_SHORT).show();
                            } else {
                                Toast.makeText(this, "Subscription failed",
                                        Toast.LENGTH_SHORT).show();
                            }
                        });
            }
        });

        // Display event information
        title.setText(bundle.getString("title"));

        category.setText(bundle.getString("category"));

        description.setText(bundle.getString("description"));

        dateTime.setText(
                "Start: " + bundle.getString("start")
                        + "\nEnd: " + bundle.getString("end")
                        + "\nRecurrence: " + bundle.getString("recurrence")
        );

        location.setText(
                "Location:\n" + bundle.getString("venue")
                        + "\n" + bundle.getString("address")
        );

        organisation.setText(
                "Organisation: " + bundle.getString("organisation")
        );

        capacity.setText(
                "Capacity: " + bundle.getInt("capacity")
        );

        if (bundle.getBoolean("is_free")) {
            cost.setText("Cost: Free");
        } else {
            cost.setText("Cost: Paid");
        }

        // Retrieve accessibility list
        ArrayList<String> accessibilityList =
                bundle.getStringArrayList("accessibility");

        if (accessibilityList != null && !accessibilityList.isEmpty()) {

            accessibility.setText(
                    "Accessibility:\n"
                            + String.join("\n", accessibilityList)
            );

        } else {
            accessibility.setText("Accessibility: Not specified");
        }

        // Convert event dates for calendar
        reminderButton.setOnClickListener(v -> {

            SimpleDateFormat dateFormat = new SimpleDateFormat(
                    "yyyy-MM-dd'T'HH:mm:ss'Z'", Locale.US
            );

            dateFormat.setTimeZone(TimeZone.getTimeZone("UTC"));
            dateFormat.setLenient(false);

            try {

                long startTime = dateFormat.parse(
                        bundle.getString("start")
                ).getTime();

                long endTime = dateFormat.parse(
                        bundle.getString("end")
                ).getTime();

                // Validate event time
                if (endTime <= startTime) {
                    Toast.makeText(this, "Invalid event time",
                            Toast.LENGTH_SHORT).show();
                    return;
                }

                // Open calendar with event information
                Intent intent = new Intent(Intent.ACTION_INSERT);

                intent.setData(CalendarContract.Events.CONTENT_URI);

                intent.putExtra(CalendarContract.Events.TITLE,
                        bundle.getString("title"));

                intent.putExtra(CalendarContract.Events.DESCRIPTION,
                        bundle.getString("description"));

                intent.putExtra(CalendarContract.Events.EVENT_LOCATION,
                        bundle.getString("address"));

                intent.putExtra(CalendarContract.EXTRA_EVENT_BEGIN_TIME,
                        startTime);

                intent.putExtra(CalendarContract.EXTRA_EVENT_END_TIME,
                        endTime);

                startActivity(intent);

            } catch (ActivityNotFoundException e) {

                Toast.makeText(this, "No calendar app available",
                        Toast.LENGTH_SHORT).show();

            } catch (ParseException | NullPointerException e) {

                Toast.makeText(this, "Invalid event dates",
                        Toast.LENGTH_SHORT).show();
            }
        });

        // Open event survey
        surveyButton.setOnClickListener(v -> {

            Intent intent = new Intent(
                    EventDetailsActivity.this, SurveyActivity.class
            );

            intent.putExtra("event_id", eventId);
            intent.putExtra("title", bundle.getString("title"));

            startActivity(intent);
        });

        // Return to HomeActivity
        backButton.setOnClickListener(v -> finish());
    }
}