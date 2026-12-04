package com.example.libertytogether.activities;

import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.libertytogether.R;

import java.util.ArrayList;

public class EventDetailsActivity extends AppCompatActivity {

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
        Button subscribeButton = findViewById(R.id.btnSubscribe);

        // Subscribe to selected event
        subscribeButton.setOnClickListener(v -> {
            Toast.makeText(this, "Subscribe selected",
                    Toast.LENGTH_SHORT).show();
        });

        // Retrieve Bundle
        Bundle bundle = getIntent().getExtras();

        if (bundle == null) {
            Toast.makeText(this, "Event information unavailable",
                    Toast.LENGTH_SHORT).show();

            finish();
            return;
        }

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

        // Return to HomeActivity
        backButton.setOnClickListener(v -> finish());
    }
}