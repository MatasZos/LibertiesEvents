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

public class EventDetailsFragment extends Fragment {
    @Override
    public View onCreateView(LayoutInflater inflater,ViewGroup container,Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_event_details, container, false);
        TextView eventTitle = view.findViewById(R.id.event_title);
        TextView eventDescription = view.findViewById(R.id.event_description);
        TextView eventVenue = view.findViewById(R.id.event_venue);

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
            }

            @Override
            public void onCancelled(DatabaseError databaseError) {
                Log.e("LibertiesEvents", "Could not load event details",databaseError.toException());
                eventTitle.setText("Could not load event details.");
            }
        });
        return view;
    }
}
