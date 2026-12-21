package com.example.android_lab_class;

import android.Manifest;
import android.content.pm.PackageManager;
import android.location.Address;
import android.location.Geocoder;
import android.location.Location;
import android.location.LocationListener;
import android.os.Bundle;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

import com.google.android.gms.maps.CameraUpdateFactory;
import com.google.android.gms.maps.GoogleMap;
import com.google.android.gms.maps.OnMapReadyCallback;
import com.google.android.gms.maps.SupportMapFragment;
import com.google.android.gms.maps.UiSettings;
import com.google.android.gms.maps.model.LatLng;
import com.google.android.gms.maps.model.MarkerOptions;
import com.google.android.gms.maps.model.PointOfInterest;

import java.io.IOException;
import java.util.List;
import java.util.Locale;

public class MapsActivity extends AppCompatActivity implements
        OnMapReadyCallback,
        LocationListener,
        GoogleMap.OnPoiClickListener {

    private static final int LOCATION_REQ_CODE = 1001;
    
    private GoogleMap mMapController;
    private UiSettings mMapUiOptions;
    private TextView mTvLocationBanner;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_maps);

        mTvLocationBanner = findViewById(R.id.lbl_map_status);

        SupportMapFragment mapFragment = (SupportMapFragment) getSupportFragmentManager()
                .findFragmentById(R.id.fragment_map_container);
        if (mapFragment != null) {
            mapFragment.getMapAsync(this);
        }
    }

    @Override
    public void onMapReady(@NonNull GoogleMap googleMap) {
        mMapController = googleMap;
        mMapUiOptions = mMapController.getUiSettings();

        initMapSettings();

        LatLng defaultCoords = new LatLng(7.6736450324877294, 36.83693743308046);
        mMapController.addMarker(new MarkerOptions().position(defaultCoords).title("Marker in Jimma"));
        mMapController.moveCamera(CameraUpdateFactory.newLatLngZoom(defaultCoords, 15f));

        verifyLocationPermission();
    }

    private void initMapSettings() {
        if (mMapUiOptions != null) {
            mMapUiOptions.setZoomControlsEnabled(true);
            mMapUiOptions.setCompassEnabled(true);
            mMapUiOptions.setScrollGesturesEnabled(true);
            mMapUiOptions.setZoomGesturesEnabled(true);
            mMapUiOptions.setTiltGesturesEnabled(true);
            mMapUiOptions.setRotateGesturesEnabled(true);
            mMapUiOptions.setIndoorLevelPickerEnabled(true);
        }
        if (mMapController != null) {
            mMapController.setMapType(GoogleMap.MAP_TYPE_SATELLITE);
            mMapController.setTrafficEnabled(true);
            mMapController.setIndoorEnabled(true);
            mMapController.setOnPoiClickListener(this);
        }
    }

    private void verifyLocationPermission() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION)
                == PackageManager.PERMISSION_GRANTED) {
            if (mMapController != null) {
                mMapController.setMyLocationEnabled(true);
                if (mMapUiOptions != null) {
                    mMapUiOptions.setMyLocationButtonEnabled(true);
                }
            }
        } else {
            ActivityCompat.requestPermissions(
                    this,
                    new String[]{Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION},
                    LOCATION_REQ_CODE
            );
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == LOCATION_REQ_CODE) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                verifyLocationPermission();
            }
        }
    }

    public void locateAddress(String addressQuery) {
        if (addressQuery == null || addressQuery.trim().isEmpty()) {
            return;
        }
        Geocoder geocoder = new Geocoder(this);
        try {
            List<Address> addressResults = geocoder.getFromLocationName(addressQuery, 1);
            if (addressResults != null && !addressResults.isEmpty()) {
                Address locationAddress = addressResults.get(0);
                LatLng coordinates = new LatLng(locationAddress.getLatitude(), locationAddress.getLongitude());
                mMapController.addMarker(new MarkerOptions().position(coordinates).title(addressQuery));
                mMapController.animateCamera(CameraUpdateFactory.newLatLngZoom(coordinates, 14f));
                Toast.makeText(this, "Found: " + locationAddress.getAddressLine(0), Toast.LENGTH_SHORT).show();
            }
        } catch (IOException ioException) {
            ioException.printStackTrace();
            Toast.makeText(this, "Geocoding failed: " + ioException.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    public void onPoiClick(@NonNull PointOfInterest pointOfInterest) {
        Toast.makeText(this, "POI: " + pointOfInterest.name + "\nID: " + pointOfInterest.placeId, Toast.LENGTH_SHORT).show();
        if (mTvLocationBanner != null) {
            mTvLocationBanner.setText(String.format(Locale.getDefault(), "POI: %s (Lat: %s, Lng: %s)",
                    pointOfInterest.name, pointOfInterest.latLng.latitude, pointOfInterest.latLng.longitude));
        }
    }

    @Override
    public void onLocationChanged(@NonNull Location location) {
        if (mTvLocationBanner != null) {
            mTvLocationBanner.setText(String.format(Locale.getDefault(), "Lat: %f, Lng: %f",
                    location.getLatitude(), location.getLongitude()));
        }
    }
}
