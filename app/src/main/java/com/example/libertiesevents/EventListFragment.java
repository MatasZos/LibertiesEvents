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

import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

public class EventListFragment extends Fragment {

    @Override
    public View onCreateView(LayoutInflater inflater,ViewGroup container,Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_event_list, container, false);
        ListView list = view.findViewById(R.id.event_list);
        ArrayList<String> eventTitles = new ArrayList<>();
        ArrayList<String> eventIds= new ArrayList<>();

        ArrayAdapter<String> adapter = new ArrayAdapter<String>(getActivity(), android.R.layout.simple_list_item_1, eventTitles);
        list.setAdapter(adapter);

        FirebaseDatabase database = FirebaseDatabase.getInstance("https://liberties-events-75e2c-default-rtdb.europe-west1.firebasedatabase.app");
        DatabaseReference dbRef = database.getReference("events");

        dbRef.addListenerForSingleValueEvent(new ValueEventListener(){
            @Override
            public void onDataChange(DataSnapshot dataSnapshot){
                String selectedCategory = null;
                if (getArguments()!= null) {
                    selectedCategory = getArguments().getString("category");
                }

                eventTitles.clear();
                eventIds.clear();

                for (DataSnapshot event : dataSnapshot.getChildren()) {
                    String category = event.child("category").getValue(String.class);
                    String title = event.child("title").getValue(String.class);

                    if (title != null && (selectedCategory == null || selectedCategory.equals(category))) {
                        eventTitles.add(title);
                        eventIds.add(event.getKey());
                    }
                }

                adapter.notifyDataSetChanged();

            }

            @Override
            public void onCancelled(DatabaseError databaseError) {
                Log.e("LibertiesEvents", "Could not load events", databaseError.toException());
            }

        });
        list.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            @Override
            public void onItemClick(AdapterView<?> parent, View row, int index, long rowId) {
                Intent intent = new Intent(getActivity(), EventDetailsActivity.class);
                intent.putExtra("event_id", eventIds.get(index));
                startActivity(intent);
            }
        });
        return view;
    }
}