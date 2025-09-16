package com.example.driver;

import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.gms.maps.GoogleMap;
import com.google.android.gms.maps.MapFragment;
import com.google.android.gms.maps.OnMapReadyCallback;
import com.google.android.gms.maps.model.LatLng;
import com.google.android.gms.maps.model.MarkerOptions;
import com.google.android.gms.maps.model.Polyline;
import com.google.android.gms.maps.model.PolylineOptions;

public class XXPathInLocationName extends AppCompatActivity implements OnMapReadyCallback, XXTaskLoadedCallback {

    // from video3
    GoogleMap mMap;
    MarkerOptions place1, place2;
    Button getDirection;
    Polyline currentPolyline;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        //setContentView(R.layout.);
        // from video1: https://www.youtube.com/watch?v=WiMa7nh7rF4&ab_channel=CodesEasy and https://www.youtube.com/watch?v=Nnt-xgwn3YQ&list=PLHQRWugvckFrWppucVnQ6XhiJyDbaCU79&index=7&ab_channel=CodingZest
        EditText sourceET = findViewById(R.id.et_from_location_a);
        EditText destinationET = findViewById(R.id.et_to_location_b);
        Button submit=  findViewById(R.id.btn_submit);

        submit.setOnClickListener(v -> {
            String source = sourceET.getText().toString();
            String destination = destinationET.getText().toString();
            if(source.isEmpty() || destination.isEmpty()){
                Toast.makeText(this,"enter both source and destination",Toast.LENGTH_LONG).show();
            } else {
                try {

                    Uri uri= Uri.parse("https://www.google.com/maps/dir/"+ source +"/"+ destination); // the location is inside the link
                    Intent intent = new Intent(Intent.ACTION_VIEW,uri);
                    intent.setPackage("com.google.android.apps.maps");
                    intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                    startActivity(intent);
                }
                catch (ActivityNotFoundException e){
                    Uri uri= Uri.parse("https://play.google.com/store/apps/details?id=com.google.android.apps.maps&hl=en");
                    Intent intent = new Intent(Intent.ACTION_VIEW,uri);
                    intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                    startActivity(intent);
                }
            }

            // from video2: https://www.youtube.com/watch?v=usJ9ro4XSPA&ab_channel=TechnicalCoding
            Intent intent2= new Intent(Intent.ACTION_VIEW,
                    Uri.parse("google.navigation:q=22.659239,88.435534&mode=d")); // the location
            intent2.setPackage("com.google.android.apps.maps");
            //check if google maps application exists
            if (intent2.resolveActivity(getPackageManager()) != null){
                startActivity(intent2);
            }
        });

        //from video3: https://www.youtube.com/watch?v=wRDLjUK8nyU&ab_channel=TheCodeCity

        getDirection = findViewById(R.id.et_from_location_a);
        getDirection.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                new XXFetchURL(XXPathInLocationName.this).execute(getUrl(place1.getPosition(), place2.getPosition(), "driving"), "driving");
            }
        });
        //27.658143,85.3199503
        //27.667491,85.3208583
        place1 = new MarkerOptions().position(new LatLng(27.658143, 85.3199503)).title("Location 1");
        place2 = new MarkerOptions().position(new LatLng(27.667491, 85.3208583)).title("Location 2");
        MapFragment mapFragment = (MapFragment) getFragmentManager()
                .findFragmentById(R.id.home_driver_map_view);
        mapFragment.getMapAsync(this);


    }

    // from video3
    @Override
    public void onMapReady(GoogleMap googleMap) {
        mMap = googleMap;
        Log.d("mylog", "Added Markers");
        mMap.addMarker(place1);
        mMap.addMarker(place2);
    }

    private String getUrl(LatLng origin, LatLng dest, String directionMode) {
        // Origin of route
        String str_origin = "origin=" + origin.latitude + "," + origin.longitude;
        // Destination of route
        String str_dest = "destination=" + dest.latitude + "," + dest.longitude;
        // Mode
        String mode = "mode=" + directionMode;
        // Building the parameters to the web service
        String parameters = str_origin + "&" + str_dest + "&" + mode;
        // Output format
        String output = "json";
        // Building the url to the web service
        String url = "https://maps.googleapis.com/maps/api/directions/" + output + "?" + parameters + "&key=" + getString(R.string.google_maps_api_key);
        return url;
    }

    @Override
    public void onTaskDone(Object... values) {
        if (currentPolyline != null)
            currentPolyline.remove();
        currentPolyline = mMap.addPolyline((PolylineOptions) values[0]);
    }

}
