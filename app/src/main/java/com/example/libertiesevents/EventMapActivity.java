package com.example.libertiesevents;

import android.os.Bundle;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;


import com.google.android.gms.maps.CameraUpdateFactory;
import com.google.android.gms.maps.GoogleMap;
import com.google.android.gms.maps.MapFragment;
import com.google.android.gms.maps.OnMapReadyCallback;
import com.google.android.gms.maps.model.LatLng;
import com.google.android.gms.maps.model.MarkerOptions;

import android.util.Log;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.Scanner;

import java.util.Map;

public class EventMapActivity extends AppCompatActivity implements OnMapReadyCallback{

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_event_map);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        MapFragment mapFragment = (MapFragment) getFragmentManager().findFragmentById(R.id.main);

        if(mapFragment==null){
            mapFragment=new MapFragment();

            getFragmentManager().beginTransaction().add(R.id.main, mapFragment).commit();
        }

        mapFragment.getMapAsync(this);
    }

    @Override
    public void onMapReady(GoogleMap map){

        try{
            Scanner scanner = new Scanner(getAssets().open("community_events.json"));
            String jsonText = "";

            while(scanner.hasNextLine()){
                jsonText = jsonText + scanner.nextLine();
            }

            scanner.close();

            JSONArray events = new JSONArray(jsonText);

            for(int index = 0; index<events.length(); index++){
                JSONObject event = events.getJSONObject(index);
                JSONObject location = event.getJSONObject("location");
                JSONObject coordinates = location.getJSONObject("coordinates");

                double latitude = coordinates.getDouble("lat");
                double longitude = coordinates.getDouble("lng");
                LatLng venue = new LatLng(latitude,longitude);

                map.addMarker(new MarkerOptions().position(venue).title(event.getString("title")));

            }
        }catch (Exception exception){
            Log.e("LibertiesEvents", "Error loading event markers", exception);
        }

        map.moveCamera(CameraUpdateFactory.newLatLngZoom(new LatLng(53.343908, -6.267554),10));


    }
}