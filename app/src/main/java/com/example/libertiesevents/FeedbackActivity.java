package com.example.libertiesevents;

import android.os.Bundle;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import android.widget.Button;
import android.widget.EditText;
import android.widget.RadioGroup;
import android.widget.Toast;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

import java.util.HashMap;

public class FeedbackActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_feedback);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        Button submitButton = findViewById(R.id.submit_feedback_button);
        submitButton.setOnClickListener(button -> submitFeedback(submitButton));
    }

    private void submitFeedback(Button submitButton) {
        RadioGroup ratingGroup = findViewById(R.id.feedback_rating);
        int selectedId = ratingGroup.getCheckedRadioButtonId();
        int rating;

        if (selectedId == R.id.rating_one) {
            rating = 1;
        } else if (selectedId == R.id.rating_two) {
            rating = 2;
        } else if (selectedId == R.id.rating_three) {
            rating = 3;
        } else if (selectedId == R.id.rating_four) {
            rating = 4;
        } else if (selectedId == R.id.rating_five) {
            rating = 5;
        } else {
            Toast.makeText(this, "Choose a rating first.", Toast.LENGTH_SHORT).show();
            return;
        }

        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
        String eventId = getIntent().getStringExtra("event_id");
        if (user == null || eventId == null) {
            Toast.makeText(this, "Could not find user or evet",Toast.LENGTH_SHORT).show();
            return;
        }

        EditText commentField = findViewById(R.id.feedback_comment);
        String comment = commentField.getText().toString().trim();

        HashMap<String, Object>response = new HashMap<>();
        response.put("rating",rating);
        response.put("comment",comment);

        FirebaseDatabase database= FirebaseDatabase.getInstance("https://liberties-events-75e2c-default-rtdb.europe-west1.firebasedatabase.app");
        DatabaseReference feedbackRef =database.getReference("feedback").child(eventId).child(user.getUid());

        submitButton.setEnabled(false);
        feedbackRef.setValue(response).addOnCompleteListener(this, task -> {
            if (task.isSuccessful()) {
                Toast.makeText(this, "Feedback saved.", Toast.LENGTH_SHORT).show();
                finish();
            } else {
                submitButton.setEnabled(true);
                Toast.makeText(this, "Could not save feedback.",Toast.LENGTH_SHORT).show();
            }
        });
    }
}