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
import android.widget.Button;

import android.widget.AdapterView;

import com.google.firebase.auth.FirebaseAuth;

import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import com.google.firebase.auth.FirebaseUser;

public class CategoryListFragment extends Fragment {

    @Override
    public View onCreateView(LayoutInflater inflater,ViewGroup container,Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_category_list, container, false);
        ListView list = view.findViewById(R.id.event_list);
        ArrayList<String> categories = new ArrayList<>();

        ArrayAdapter<String> adapter = new ArrayAdapter<String>(getActivity(), android.R.layout.simple_list_item_1, categories);
        list.setAdapter(adapter);

        list.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            @Override
            public void onItemClick(AdapterView<?> parent, View row, int index, long rowId) {
                ((MainActivity) getActivity()).showCategory(categories.get(index));
            }
        });

        FirebaseDatabase database = FirebaseDatabase.getInstance("https://liberties-events-75e2c-default-rtdb.europe-west1.firebasedatabase.app");
        DatabaseReference dbRef = database.getReference("events");

        dbRef.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot dataSnapshot){
                categories.clear();
                for(DataSnapshot event : dataSnapshot.getChildren()){
                    String category = event.child("category").getValue(String.class);

                    if(category !=null && !categories.contains(category)){
                        categories.add(category);
                    }
                }

                adapter.notifyDataSetChanged();
            }
            @Override
            public void onCancelled(DatabaseError databaseError) {
                Log.e("LibertiesEvents", "Could not load categories",databaseError.toException());
            }
        });


        Button openMapButton = view.findViewById(R.id.open_map_button);

        openMapButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View button) {
                Intent intent = new Intent(getActivity(), EventMapActivity.class);
                startActivity(intent);

            }
        });

        Button signOutButton = view.findViewById(R.id.sign_out_button);

        signOutButton.setOnClickListener(new View.OnClickListener(){
            @Override
            public void onClick(View button){
                FirebaseAuth.getInstance().signOut();

                Intent intent =new Intent(getActivity(), AuthActivity.class);
                startActivity(intent);
                getActivity().finish();
            }
        });

        Button addEventButton = view.findViewById(R.id.add_event_button);
        addEventButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View button) {
                Intent intent = new Intent(getActivity(), AddEventActivity.class);
                startActivity(intent);
            }
        });
        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
        if (user != null) {
            DatabaseReference adminRef = database.getReference("admins").child(user.getUid());
            adminRef.addListenerForSingleValueEvent(new ValueEventListener() {
                @Override
                public void onDataChange(DataSnapshot snapshot) {
                    if (Boolean.TRUE.equals(snapshot.getValue(Boolean.class))) {
                        addEventButton.setVisibility(View.VISIBLE);
                    }
                }

                @Override
                public void onCancelled(DatabaseError databaseError) {
                    Log.e("LibertiesEvents", "Could not check admin access",databaseError.toException());
                }
            });
        }
        return view;
    }
}