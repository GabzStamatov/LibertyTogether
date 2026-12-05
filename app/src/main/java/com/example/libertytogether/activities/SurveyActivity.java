package com.example.libertytogether.activities;

import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.libertytogether.R;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.DatabaseReference;

public class SurveyActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_survey);

        ViewCompat.setOnApplyWindowInsetsListener(
                findViewById(R.id.main), (v, insets) -> {

                    Insets systemBars = insets.getInsets(
                            WindowInsetsCompat.Type.systemBars());

                    v.setPadding(systemBars.left, systemBars.top,
                            systemBars.right, systemBars.bottom);

                    return insets;
                });

        // Connect survey components
        TextView eventTitle = findViewById(R.id.txtEventTitle);
        TextView questionText = findViewById(R.id.txtQuestion);
        EditText answerInput = findViewById(R.id.editAnswer);
        Button submitButton = findViewById(R.id.btnSubmitFeedback);
        Button backButton = findViewById(R.id.btnBack);

        // Retrieve selected event information
        String eventId = getIntent().getStringExtra("event_id");
        String title = getIntent().getStringExtra("title");

        if (eventId == null) {
            Toast.makeText(this, "Event unavailable",
                    Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        eventTitle.setText(title);

        // Connect to Firebase surveys
        FirebaseDatabase database = FirebaseDatabase.getInstance(
                "https://libertytogether-49659-default-rtdb.europe-west1.firebasedatabase.app"
        );

        DatabaseReference surveysRef = database.getReference("Surveys");

        // Retrieve survey question
        surveysRef.child(eventId).child("question").get()
                .addOnCompleteListener(task -> {

                    if (task.isSuccessful()
                            && task.getResult().exists()) {

                        String question = task.getResult()
                                .getValue(String.class);

                        questionText.setText(question);
                        submitButton.setEnabled(true);

                    } else {

                        questionText.setText("Survey unavailable");

                        Toast.makeText(this, "Failed to load survey",
                                Toast.LENGTH_SHORT).show();
                    }
                });

        // Validate user answer
        submitButton.setOnClickListener(v -> {

            String answer = answerInput.getText().toString().trim();

            if (answer.isEmpty()) {
                Toast.makeText(this, "Please enter an answer",
                        Toast.LENGTH_SHORT).show();
                return;
            }

            Toast.makeText(this, "Validation successful",
                    Toast.LENGTH_SHORT).show();
        });

        // Return to event details
        backButton.setOnClickListener(v -> finish());
    }
}