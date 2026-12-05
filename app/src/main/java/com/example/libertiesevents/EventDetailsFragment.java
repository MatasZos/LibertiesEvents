package com.example.libertiesevents;


import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentTransaction;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.Scanner;

import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import android.content.ActivityNotFoundException;
import android.provider.CalendarContract;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;
import java.util.TimeZone;

import android.widget.Button;
import android.widget.Toast;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;

public class EventDetailsFragment extends Fragment {
    @Override
    public View onCreateView(LayoutInflater inflater,ViewGroup container,Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_event_details, container, false);
        TextView eventTitle = view.findViewById(R.id.event_title);
        TextView eventDescription = view.findViewById(R.id.event_description);
        TextView eventVenue = view.findViewById(R.id.event_venue);
        Button subscribeButton = view.findViewById(R.id.subscribe_button);
        Button calendarButton = view.findViewById(R.id.add_to_calendar_button);
        Button feedbackButton = view.findViewById(R.id.give_feedback_button);

        Intent intent = getActivity().getIntent();
        String eventId = intent.getStringExtra("event_id");

        if(eventId == null){
            eventTitle.setText("Event not found.");
            return view;
        }

        FirebaseDatabase database = FirebaseDatabase.getInstance("https://liberties-events-75e2c-default-rtdb.europe-west1.firebasedatabase.app");
        DatabaseReference dbRef = database.getReference("events").child(eventId);

        dbRef.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot event) {
                if (!event.exists()) {
                    eventTitle.setText("Event not found.");
                    return;
                }
                eventTitle.setText(event.child("title").getValue(String.class));
                eventDescription.setText(event.child("description").getValue(String.class));
                eventVenue.setText(event.child("location").child("venue_name").getValue(String.class));
                setupSubscribeButton(subscribeButton, database, eventId);
                calendarButton.setVisibility(View.VISIBLE);
                calendarButton.setOnClickListener(button -> openCalendar(event));
                feedbackButton.setVisibility(View.VISIBLE);


                feedbackButton.setOnClickListener(button -> {
                    Intent intent = new Intent(getActivity(),FeedbackActivity.class);
                    intent.putExtra("event_id",eventId);
                    startActivity(intent);
                });
            }

            @Override
            public void onCancelled(DatabaseError databaseError) {
                Log.e("LibertiesEvents", "Could not load event details",databaseError.toException());
                eventTitle.setText("Could not load event details.");
            }
        });
        return view;
    }

    private void setupSubscribeButton(Button subscribeButton, FirebaseDatabase database, String eventId) {
        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
        if (user == null) {
            return;
        }
        DatabaseReference subscriptionRef = database.getReference("subscriptions").child(user.getUid()).child(eventId);
        subscriptionRef.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot snapshot) {
                boolean subscribed = Boolean.TRUE.equals(snapshot.getValue(Boolean.class));
                subscribeButton.setText(subscribed ? "Subscribed" : "Subscribe");
                subscribeButton.setEnabled(!subscribed);
                subscribeButton.setVisibility(View.VISIBLE);
            }
            @Override
            public void onCancelled(DatabaseError databaseError) {
                Log.e("LibertiesEvents", "Could not check subscription",databaseError.toException());
            }
        });
        subscribeButton.setOnClickListener(button -> {
            subscribeButton.setEnabled(false);
            subscriptionRef.setValue(true).addOnCompleteListener(task -> {
                if (task.isSuccessful()) {
                    subscribeButton.setText("Subscribed");
                } else {
                    subscribeButton.setEnabled(true);
                    Toast.makeText(subscribeButton.getContext(), "Could not subscribe. Try again.",Toast.LENGTH_SHORT).show();
                }
            });
        });
    }



    private void openCalendar(DataSnapshot event){
        String start = event.child("datetime").child("start").getValue(String.class);
        String end = event.child("datetime").child("end").getValue(String.class);

        if (start == null || end == null) {
            Toast.makeText(getActivity(), "This event has no start or end time.",Toast.LENGTH_SHORT).show();
            return;
        }
        SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss'Z'", Locale.UK);
        dateFormat.setTimeZone(TimeZone.getTimeZone("UTC"));
        dateFormat.setLenient(false);

        try {
            Date startTime = dateFormat.parse(start);
            Date endTime = dateFormat.parse(end);
            if (startTime == null || endTime == null || !endTime.after(startTime)) {
                Toast.makeText(getActivity(), "This event has invalid dates.", Toast.LENGTH_SHORT).show();
                return;
            }

            Intent intent = new Intent(Intent.ACTION_INSERT)
                    .setData(CalendarContract.Events.CONTENT_URI)
                    .putExtra(CalendarContract.EXTRA_EVENT_BEGIN_TIME, startTime.getTime())
                    .putExtra(CalendarContract.EXTRA_EVENT_END_TIME, endTime.getTime())
                    .putExtra(CalendarContract.Events.TITLE, event.child("title").getValue(String.class))
                    .putExtra(CalendarContract.Events.DESCRIPTION, event.child("description").getValue(String.class))
                    .putExtra(CalendarContract.Events.EVENT_LOCATION, event.child("location").child("venue_name").getValue(String.class));
            startActivity(intent);
        }catch (ParseException exception){
            Toast.makeText(getActivity(), "This event has invalid dates.",Toast.LENGTH_SHORT).show();
        }catch (ActivityNotFoundException exception) {
            Toast.makeText(getActivity(), "No calendar app on this device.", Toast.LENGTH_SHORT).show();
        }
    }
}
