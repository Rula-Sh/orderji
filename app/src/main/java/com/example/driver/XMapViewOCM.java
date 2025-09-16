package com.example.driver;

import android.graphics.BitmapFactory;
import android.os.Bundle;
import android.preference.PreferenceManager;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import org.osmdroid.api.IMapController;
import org.osmdroid.config.Configuration;
import org.osmdroid.library.BuildConfig;
import org.osmdroid.tileprovider.tilesource.TileSourceFactory;
import org.osmdroid.views.MapView;
import org.osmdroid.views.overlay.mylocation.GpsMyLocationProvider;
import org.osmdroid.views.overlay.mylocation.MyLocationNewOverlay;

public class XMapViewOCM extends Fragment {

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.ocm, container, false);

        android.content.Context ctx = requireActivity().getApplicationContext();
        Configuration.getInstance().load(ctx, PreferenceManager.getDefaultSharedPreferences(ctx));
        Configuration.getInstance().setUserAgentValue(BuildConfig.APPLICATION_ID);

        MapView map = view.findViewById(R.id.ocm_map_view);
        map.setUseDataConnection(true);
        map.setTileSource(TileSourceFactory.MAPNIK);
        map.setMultiTouchControls(true);

        IMapController mapController = map.getController();
        mapController.setZoom(14.0);

        GpsMyLocationProvider mGpsMyLocationProvider = new GpsMyLocationProvider(requireActivity());
        MyLocationNewOverlay mLocationOverlay = new MyLocationNewOverlay(mGpsMyLocationProvider, map);
        mLocationOverlay.enableMyLocation();
        mLocationOverlay.enableFollowLocation();

        android.graphics.Bitmap icon = BitmapFactory.decodeResource(getResources(), R.drawable.img);
        mLocationOverlay.setPersonIcon(icon);
        map.getOverlays().add(mLocationOverlay);

        //mLocationOverlay.runOnFirstFix(new Runnable() { @Override public void run() { //code } });
        mLocationOverlay.runOnFirstFix(() -> {
            map.getOverlays().clear();
            map.getOverlays().add(mLocationOverlay);
            mapController.animateTo(mLocationOverlay.getMyLocation());
        });

        return view;
    }
}

