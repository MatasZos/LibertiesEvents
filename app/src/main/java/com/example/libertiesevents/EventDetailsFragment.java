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

public class EventDetailsFragment extends Fragment {
    @Override
    public View onCreateView(LayoutInflater inflater,ViewGroup container,Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_event_details, container, false);

        Intent intent = getActivity().getIntent();
        int eventIndex = intent.getIntExtra("eventIndex", 0);

        try {
            Scanner scanner = new Scanner(getActivity().getAssets().open("community_events.json"));

            String jsonText = "";

            while (scanner.hasNextLine()) {
                jsonText = jsonText + scanner.nextLine();
            }

            scanner.close();

            JSONArray events = new JSONArray(jsonText);
            JSONObject event = events.getJSONObject(eventIndex);
            JSONObject location = event.getJSONObject("location");

            TextView eventTitle = view.findViewById(R.id.event_title);
            eventTitle.setText(event.getString("title"));

            TextView eventDescription = view.findViewById(R.id.event_description);
            eventDescription.setText(event.getString("description"));

            TextView eventVenue = view.findViewById(R.id.event_venue);
            eventVenue.setText(location.getString("venue_name"));

        } catch (Exception exception) {
            Log.e("LibertiesEvents", "Error loading the event", exception);
        }

        return view;
    }
}
