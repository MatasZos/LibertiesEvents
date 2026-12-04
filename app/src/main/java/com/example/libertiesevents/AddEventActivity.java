package com.example.libertiesevents;

import android.os.Bundle;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.HashMap;
import java.util.Locale;
import java.util.TimeZone;

public class AddEventActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_add_event);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        Button saveEventButton = findViewById(R.id.save_event_button);
        saveEventButton.setOnClickListener(button -> saveEvent(saveEventButton));


    }

    private String readField(int fieldId){
        EditText field = findViewById(fieldId);
        return field.getText().toString().trim();
    }

    private void saveEvent(Button saveEventButton){
        String title = readField(R.id.add_event_title);
        String category = readField(R.id.add_event_category);
        String description = readField(R.id.add_event_description);
        String venue = readField(R.id.add_event_venue);
        String start = readField(R.id.add_event_start);
        String end = readField(R.id.add_event_end);

        if (title.isEmpty() || category.isEmpty() || description.isEmpty() || venue.isEmpty()) {
            Toast.makeText(this, "Enter a title, category, description, and venue.",Toast.LENGTH_SHORT).show();
            return;
        }
        double latitude;
        double longitude;

        try {
            latitude = Double.parseDouble(readField(R.id.add_event_latitude));
            longitude = Double.parseDouble(readField(R.id.add_event_longitude));
        } catch (NumberFormatException exception) {
            Toast.makeText(this, "Enter valid latitude and longitude numbers.",
                    Toast.LENGTH_SHORT).show();
            return;
        }

        if (!(latitude>=-90 && latitude<=90 && longitude>=-180 && longitude<=180)) {
            Toast.makeText(this, "Coordinates not in range.", Toast.LENGTH_SHORT).show();
            return;
        }
        SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss'Z'",Locale.UK);
        dateFormat.setTimeZone(TimeZone.getTimeZone("UTC"));
        dateFormat.setLenient(false);

        try {
            Date startTime = dateFormat.parse(start);
            Date endTime = dateFormat.parse(end);

            if (!start.equals(dateFormat.format(startTime)) || !end.equals(dateFormat.format(endTime))|| !endTime.after(startTime)) {
                Toast.makeText(this, "Use date format shown.",
                        Toast.LENGTH_LONG).show();
                return;
            }
        } catch (ParseException exception) {
            Toast.makeText(this, "Enter start and end times in the format shown.",
                    Toast.LENGTH_LONG).show();
            return;
        }

        FirebaseDatabase database = FirebaseDatabase.getInstance("https://liberties-events-75e2c-default-rtdb.europe-west1.firebasedatabase.app");
        DatabaseReference eventRef = database.getReference("events").push();

        HashMap<String, Object> coordinates = new HashMap<>();
        coordinates.put("lat", latitude);
        coordinates.put("lng", longitude);

        HashMap<String, Object> location = new HashMap<>();
        location.put("venue_name", venue);
        location.put("coordinates", coordinates);

        HashMap<String, Object> datetime = new HashMap<>();
        datetime.put("start", start);
        datetime.put("end", end);

        HashMap<String, Object> event = new HashMap<>();
        event.put("event_id", eventRef.getKey());
        event.put("title", title);
        event.put("category", category);
        event.put("description", description);
        event.put("location", location);
        event.put("datetime", datetime);

        saveEventButton.setEnabled(false);
        eventRef.setValue(event).addOnCompleteListener(this, task -> {
            if (task.isSuccessful()) {
                Toast.makeText(this, "Event saved.",Toast.LENGTH_SHORT).show();
                finish();
            }else {
                saveEventButton.setEnabled(true);
                Toast.makeText(this, "Could not save the event.",Toast.LENGTH_SHORT).show();
            }
        });
    }
}