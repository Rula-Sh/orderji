package com.example.driver;

import android.content.Intent;
import android.content.pm.PackageManager;
import android.location.Address;
import android.location.Geocoder;
import android.location.Location;
import android.net.Uri;
import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.app.ActivityCompat;
import androidx.fragment.app.Fragment;

import android.Manifest;
import android.os.Handler;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.PopupMenu;
import android.widget.SearchView;
import android.widget.Toast;


import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationCallback;
import com.google.android.gms.location.LocationRequest;
import com.google.android.gms.location.LocationResult;
import com.google.android.gms.location.LocationServices;
import com.google.android.gms.maps.CameraUpdateFactory;
import com.google.android.gms.maps.GoogleMap;
import com.google.android.gms.maps.OnMapReadyCallback;
import com.google.android.gms.maps.SupportMapFragment;
import com.google.android.gms.maps.model.BitmapDescriptorFactory;
import com.google.android.gms.maps.model.LatLng;
import com.google.android.gms.maps.model.MarkerOptions;
import com.google.android.gms.tasks.Task;

import java.io.IOException;
import java.util.List;

public class DriverHomeFragment extends Fragment implements OnMapReadyCallback {

    ImageView mapType, googleMaps, centerUser;
    final int FINE_PERMISSION_CODE = 1;
    GoogleMap myMap;
    Location currentLocation;
    FusedLocationProviderClient fusedLocationProviderClient;
    SearchView mapSearchView;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        // Inflate the layout for this fragment
        return inflater.inflate(R.layout.fragment_driver_home, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        mapSearchView = view.findViewById(R.id.search_view_map);

        mapType = view.findViewById(R.id.ic_map_type);
        SupportMapFragment mapFragment = (SupportMapFragment) getChildFragmentManager().findFragmentById(R.id.home_driver_map_view);

        googleMaps = view.findViewById(R.id.ic_google_maps);
        googleMaps.setOnClickListener(v -> {
            //new Handler().postDelayed( new Runnable() { @Override public void run() {//code } ); } });
            new Handler().postDelayed(() -> {
                Uri gmmIntentUri = Uri.parse("geo:0,0?q=");
                Intent mapIntent = new Intent(Intent.ACTION_VIEW, gmmIntentUri);
                mapIntent.setPackage("com.google.android.apps.maps");
                startActivity(mapIntent);
            }, 1000);
        });

        centerUser= view.findViewById(R.id.iv_center_icon);
        centerUser.setOnClickListener(v ->getLastLocation());

        fusedLocationProviderClient = LocationServices.getFusedLocationProviderClient(requireActivity());
        getLastLocation();

        mapSearchView.setOnQueryTextListener(new SearchView.OnQueryTextListener() {
            @Override
            public boolean onQueryTextSubmit(String query) {
                String location = mapSearchView.getQuery().toString();
                List<Address> addressList = null;

                if (!location.isEmpty()) {
                    Geocoder geocoder = new Geocoder(requireContext());
                    try {
                        addressList = geocoder.getFromLocationName(location, 1);
                    } catch (IOException e) {
                        Log.e("TAG", "Error occurred: ", e);
                    }

                    if (addressList != null && !addressList.isEmpty()) {
                        Address address = addressList.get(0);
                        LatLng latLng = new LatLng(address.getLatitude(), address.getLongitude());
                        //myMap.addMarker(new MarkerOptions().position(latLng).title(location));
                        myMap.animateCamera(CameraUpdateFactory.newLatLngZoom(latLng, 15));
                    } else {
                        Toast.makeText(getContext(), "Location not found", Toast.LENGTH_SHORT).show();
                    }
                }

                return false;
            }

            @Override
            public boolean onQueryTextChange(String newText) {
                return false;
            }
        });

        // Set up a listener for the three dots icon to show the popup menu
        mapType.setOnClickListener(v -> {
            PopupMenu popup = new PopupMenu(requireContext(), mapType);
            popup.getMenuInflater().inflate(R.menu.driver_map_menu, popup.getMenu());
            popup.setOnMenuItemClickListener(item -> {

                int id = item.getItemId();

                if (id == R.id.normalMap) {
                    myMap.setMapType(GoogleMap.MAP_TYPE_NORMAL);
                    return true;
                }
                if (id == R.id.satelliteMap) {
                    myMap.setMapType(GoogleMap.MAP_TYPE_SATELLITE);
                    return true;
                }
                if (id == R.id.hybridMap) {
                    myMap.setMapType(GoogleMap.MAP_TYPE_HYBRID);
                    return true;
                }
                if (id == R.id.terrainMap) {
                    myMap.setMapType(GoogleMap.MAP_TYPE_TERRAIN);
                    return true;
                }
                return false;
            });
            popup.show();
        });

        if (mapFragment != null) {
            mapFragment.getMapAsync(DriverHomeFragment.this);
        }
    }

    private void getLastLocation() {
        if (ActivityCompat.checkSelfPermission(requireContext(), Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED &&
                ActivityCompat.checkSelfPermission(requireContext(), Manifest.permission.ACCESS_COARSE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(requireActivity(), new String[]{Manifest.permission.ACCESS_FINE_LOCATION}, FINE_PERMISSION_CODE);
            return;
        }

        Task<Location> task = fusedLocationProviderClient.getLastLocation();
        task.addOnSuccessListener(location -> {
            if (location != null) {
                currentLocation = location;

                SupportMapFragment mapFragment = (SupportMapFragment) getChildFragmentManager().findFragmentById(R.id.home_driver_map_view);
                if (mapFragment != null) {
                    mapFragment.getMapAsync(DriverHomeFragment.this);
                }
            } else {
                requestLocationUpdates();
            }
        });
    }

    private void requestLocationUpdates() {
        LocationRequest locationRequest = LocationRequest.create();
        locationRequest.setPriority(LocationRequest.PRIORITY_HIGH_ACCURACY);
        locationRequest.setInterval(10000); // 10 seconds

        LocationCallback locationCallback = new LocationCallback() {
            @Override
            public void onLocationResult(@NonNull LocationResult locationResult) {
                super.onLocationResult(locationResult);
                if (locationResult.getLastLocation() != null) {
                    currentLocation = locationResult.getLastLocation();
                    SupportMapFragment mapFragment = (SupportMapFragment) getChildFragmentManager().findFragmentById(R.id.home_driver_map_view);
                    if (mapFragment != null) {
                        mapFragment.getMapAsync(DriverHomeFragment.this);
                    }
                    fusedLocationProviderClient.removeLocationUpdates(this);
                }
            }
        };

        if (ActivityCompat.checkSelfPermission(requireContext(), Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED &&
                ActivityCompat.checkSelfPermission(requireContext(), Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED) {
            fusedLocationProviderClient.requestLocationUpdates(locationRequest, locationCallback, null);
        }
    }

    @Override
    public void onMapReady(@NonNull GoogleMap googleMap) {
        myMap = googleMap;

        if (currentLocation != null) {
            LatLng currentL = new LatLng(currentLocation.getLatitude(), currentLocation.getLongitude()); //location coordinates
            myMap.moveCamera(CameraUpdateFactory.newLatLngZoom(currentL,15)); // location place
            MarkerOptions options = new MarkerOptions().position(currentL).title("My location"); // marker name
            //options.icon(BitmapDescriptorFactory.defaultMarker(BitmapDescriptorFactory.HUE_GREEN)); //set marker color
            //myMap.addMarker(options);


            if (ActivityCompat.checkSelfPermission(requireContext(), Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED &&
                    ActivityCompat.checkSelfPermission(requireContext(), Manifest.permission.ACCESS_COARSE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
                ActivityCompat.requestPermissions(requireActivity(), new String[]{Manifest.permission.ACCESS_FINE_LOCATION}, FINE_PERMISSION_CODE);
                return;
            }

            myMap.setMyLocationEnabled(true);

        } else {
            // Fallback location if currentLocation is null
            LatLng jordan = new LatLng(32, 36);
            //myMap.addMarker(new MarkerOptions().position(jordan).title("Jordan"));
            myMap.moveCamera(CameraUpdateFactory.newLatLngZoom(jordan,7));
        }

        myMap.getUiSettings().setZoomControlsEnabled(true);
        myMap.getUiSettings().setCompassEnabled(true);

        //myMap.getUiSettings().setZoomGesturesEnabled(false);
        //myMap.getUiSettings().setScrollGesturesEnabled(false);
        //if i wanted to depend om the zoom in and out buttons

    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == FINE_PERMISSION_CODE) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                getLastLocation();
            } else {
                Toast.makeText(getContext(), "Location permission is denied, please allow the permission", Toast.LENGTH_LONG).show();
            }
        }
    }

}