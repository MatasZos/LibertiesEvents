package com.example.libertiesevents;

import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.ListView;

import androidx.fragment.app.Fragment;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.Scanner;

import android.content.Intent;
import android.widget.AdapterView;

public class EventListFragment extends Fragment {

    @Override
    public View onCreateView(LayoutInflater inflater,ViewGroup container,Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_event_list, container, false);
        ListView list = view.findViewById(R.id.event_list);
        ArrayList<String> eventTitles = new ArrayList<>();
        ArrayList<Integer> eventIndexes = new ArrayList<>();

        try {
            Scanner scanner = new Scanner(
                    getActivity().getAssets().open("community_events.json"));

            String jsonText = "";

            while (scanner.hasNextLine()) {
                jsonText = jsonText + scanner.nextLine();
            }

            scanner.close();
            JSONArray events = new JSONArray(jsonText);

            String selectedCategory = null;
            if (getArguments() != null) {
                selectedCategory = getArguments().getString("category");
            }

            for (int index = 0; index < events.length(); index++) {
                JSONObject event = events.getJSONObject(index);
                if (selectedCategory == null || selectedCategory.equals(event.getString("category"))) {
                    eventTitles.add(event.getString("title"));
                    eventIndexes.add(index);
                }
            }
        } catch (Exception exception) {
            Log.e("LibertiesEvents", "Error loading events", exception);
        }

        ArrayAdapter<String> adapter = new ArrayAdapter<String>(getActivity(), android.R.layout.simple_list_item_1, eventTitles);
        list.setAdapter(adapter);

        list.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            @Override
            public void onItemClick(AdapterView<?> parent, View row, int index, long rowId) {
                Intent intent = new Intent(getActivity(), EventDetailsActivity.class);
                intent.putExtra("eventIndex", eventIndexes.get(index));
                startActivity(intent);
            }
        });
        return view;
    }
}