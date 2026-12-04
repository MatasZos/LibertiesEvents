package com.example.libertiesevents;

import android.os.Bundle;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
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


import android.Manifest;
import android.content.pm.PackageManager;
import android.view.View;
import android.widget.Button;
import android.widget.Toast;

import androidx.core.app.ActivityCompat;


import android.location.Location;
import android.location.LocationListener;
import android.location.LocationManager;
import android.os.Looper;

import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

public class EventMapActivity extends AppCompatActivity implements OnMapReadyCallback {
    private GoogleMap eventMap;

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

        MapFragment mapFragment = (MapFragment) getFragmentManager().findFragmentById(R.id.map_container);

        if (mapFragment == null) {
            mapFragment = new MapFragment();

            getFragmentManager().beginTransaction().add(R.id.map_container, mapFragment).commit();
        }

        mapFragment.getMapAsync(this);

        Button nearMeButton = findViewById(R.id.near_me_button);

        nearMeButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View button) {
                if (ActivityCompat.checkSelfPermission(EventMapActivity.this, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED || ActivityCompat.checkSelfPermission(EventMapActivity.this, Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED) {
                    requestNearMeLocation();
                } else {
                    ActivityCompat.requestPermissions(EventMapActivity.this, new String[]{
                                    Manifest.permission.ACCESS_FINE_LOCATION,
                                    Manifest.permission.ACCESS_COARSE_LOCATION

                            },
                            101);
                }

            }
        });
    }

    private void requestNearMeLocation() {
        LocationManager locationManager = (LocationManager) getSystemService(LOCATION_SERVICE);

        LocationListener locationListener = new LocationListener() {
            @Override
            public void onLocationChanged(Location location) {
                showEventMarkers(location);

            }

            @Override
            public void onStatusChanged(String provider, int status, Bundle extras) {

            }
        };
        try {
            locationManager.requestSingleUpdate(LocationManager.GPS_PROVIDER, locationListener, Looper.myLooper());
        } catch (SecurityException exception) {
            Toast.makeText(this, "Location permission is needed.", Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    public void onMapReady(GoogleMap map) {
        eventMap = map;
        showEventMarkers(null);
        map.moveCamera(CameraUpdateFactory.newLatLngZoom(new LatLng(53.343908, -6.267554), 10));
    }

    private void showEventMarkers(Location userLocation) {
        if (eventMap == null) {
            return;
        }

        FirebaseDatabase database = FirebaseDatabase.getInstance("https://liberties-events-75e2c-default-rtdb.europe-west1.firebasedatabase.app");
        DatabaseReference dbRef = database.getReference("events");

        dbRef.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot dataSnapshot) {
                eventMap.clear();
                float[] distance = new float[1];
                int markersShown = 0;

                for (DataSnapshot event : dataSnapshot.getChildren()) {
                    String title = event.child("title").getValue(String.class);
                    DataSnapshot coordinates = event.child("location").child("coordinates");
                    Double latitude = coordinates.child("lat").getValue(Double.class);
                    Double longitude = coordinates.child("lng").getValue(Double.class);

                    if (title == null || latitude == null || longitude == null) {
                        continue;
                    }

                    if (userLocation != null) {
                        Location.distanceBetween(userLocation.getLatitude(), userLocation.getLongitude(), latitude, longitude, distance);
                        if (distance[0] > 5000) {
                            continue;
                        }
                    }

                    eventMap.addMarker(new MarkerOptions().position(new LatLng(latitude, longitude)).title(title));markersShown++;
                }

                if (userLocation != null) {
                    LatLng centre = new LatLng(userLocation.getLatitude(),userLocation.getLongitude());
                    eventMap.moveCamera(CameraUpdateFactory.newLatLngZoom(centre, 12));
                    Toast.makeText(EventMapActivity.this, "Events within 5 km: " + markersShown, Toast.LENGTH_SHORT).show();
                }
            }
            @Override
            public void onCancelled(DatabaseError databaseError) {
                Log.e("LibertiesEvents", "Could not load map events", databaseError.toException());
            }
        });
    }
}