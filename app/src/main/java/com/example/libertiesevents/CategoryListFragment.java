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

public class CategoryListFragment extends Fragment {

    @Override
    public View onCreateView(LayoutInflater inflater,ViewGroup container,Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_category_list, container, false);
        ListView list = view.findViewById(R.id.event_list);
        ArrayList<String> categories = new ArrayList<>();

        try {
            Scanner scanner = new Scanner(
                    getActivity().getAssets().open("community_events.json"));

            String jsonText = "";

            while (scanner.hasNextLine()) {
                jsonText = jsonText + scanner.nextLine();
            }

            scanner.close();
            JSONArray events = new JSONArray(jsonText);

            for (int index = 0; index < events.length(); index++) {
                JSONObject event = events.getJSONObject(index);
                String category = event.getString("category");

                if(!categories.contains(category)){
                    categories.add(category);
                }
            }
        } catch (Exception exception) {
            Log.e("LibertiesEvents", "Error loading events", exception);
        }

        ArrayAdapter<String> adapter = new ArrayAdapter<String>(getActivity(), android.R.layout.simple_list_item_1, categories);

        list.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            @Override
            public void onItemClick(AdapterView<?> parent, View row, int index, long rowId) {
                ((MainActivity) getActivity()).showCategory(categories.get(index));
            }
        });

        list.setAdapter(adapter);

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
        return view;
    }
}