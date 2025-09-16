//package com.example.driver;
//
//import android.content.Intent;
//import android.net.Uri;
//import android.os.Bundle;
//import android.util.Log;
//import android.widget.Button;
//import android.widget.EditText;
//
//import androidx.activity.EdgeToEdge;
//import androidx.appcompat.app.AppCompatActivity;
//
//import java.io.IOException;
//import java.net.HttpURLConnection;
//import java.net.URL;
//import java.util.concurrent.ExecutorService;
//import java.util.concurrent.Executors;
//
//public class XTestLocation extends AppCompatActivity {
//
//    @Override
//    protected void onCreate(Bundle savedInstanceState) {
//        super.onCreate(savedInstanceState);
//        EdgeToEdge.enable(this);
//        setContentView(R.layout.activity_xtest_location);
//
//        EditText from = findViewById(R.id.from);
//        EditText to = findViewById(R.id.to);
//        Button getD = findViewById(R.id.get_directions);
//
//        from.setText("https://maps.app.goo.gl/xq43cWn7mQTwzJVj9");
//        to.setText("https://maps.app.goo.gl/GJADKZM3xjuDC8G18?g_st=ac");
//        //from phone app
//        //https://maps.app.goo.gl/GJADKZM3xjuDC8G18?g_st=ac
//        //from browser
//        //https://maps.app.goo.gl/B52Kdc2S7H2h5tTb6
//        //https://maps.app.goo.gl/xq43cWn7mQTwzJVj9
//
//        getD.setOnClickListener(v -> {
//            String fromUrl = from.getText().toString();
//            String toUrl = to.getText().toString();
//
//            // Perform resolution and directions in the background
//            new Thread(() -> {
//                try {
//                    // Resolve the shortened URLs
//                    String resolvedFrom = resolveShortenedLink(fromUrl);
//                    String resolvedTo = resolveShortenedLink(toUrl);
//
//                    // Extract coordinates
//                    String fromCoordinates = extractCoordinates(resolvedFrom);
//                    String toCoordinates = extractCoordinates(resolvedTo);
//
//                    Log.d("Resolved From URL", resolvedFrom);
//                    Log.d("Resolved To URL", resolvedTo);
//                    Log.d("From Coordinates", fromCoordinates);
//                    Log.d("To Coordinates", toCoordinates);
//
//                    if (fromCoordinates != null && toCoordinates != null) {
//                        // Launch Google Maps with the extracted coordinates
//                        launchGoogleMaps(fromCoordinates, toCoordinates);
//                    } else {
//                        Log.e("Error", "Could not extract coordinates from one or both URLs");
//                    }
//                } catch (IOException e) {
//                    Log.e("Error", "Failed to resolve links", e);
//                }
//            }).start();
//        });
//    }
//
//    // Resolves a shortened Google Maps URL to its original URL
//    public String resolveShortenedLink(String shortUrl) throws IOException {
//        String finalUrl = shortUrl;
//        HttpURLConnection connection;
//        while (true) {
//            URL url = new URL(finalUrl);
//            connection = (HttpURLConnection) url.openConnection();
//            connection.setInstanceFollowRedirects(false); // Manually handle redirects
//            connection.connect();
//            String redirectedUrl = connection.getHeaderField("Location");
//
//            if (redirectedUrl == null) {
//                // No more redirects; we've reached the final URL
//                break;
//            }
//
//            finalUrl = redirectedUrl;
//            connection.disconnect();
//        }
//        return finalUrl;
//        /*    public String resolveShortenedLink(String shortUrl) throws IOException {
//        HttpURLConnection connection = (HttpURLConnection) new URL(shortUrl).openConnection();
//        connection.setInstanceFollowRedirects(false); // Don't follow redirects automatically
//        String redirectedUrl = connection.getHeaderField("Location"); // Get the redirected URL
//        connection.disconnect();
//        return redirectedUrl;
//    }*/
//    }
//
//
//    // Extracts coordinates from a resolved Google Maps URL
//    public String extractCoordinates(String url) {
//        try {
//            Log.d("ExtractCoordinates", "Processing URL: " + url);
//            if (url.contains("@")) {
//                int atIndex = url.indexOf("@");
//                int commaIndex = url.indexOf(",", atIndex);
//                int end = url.indexOf(",", commaIndex + 1);
//                if (end == -1) end = url.length();
//                return url.substring(atIndex + 1, end);
//            }
//
//            if (url.contains("/maps/search/")) {
//                String prefix = "/maps/search/";
//                int start = url.indexOf(prefix) + prefix.length();// Start after '/maps/search/'
//                int end = url.indexOf("?", start); // End before '?'
//                if (end == -1) end = url.length();// Handle URLs without query parameters
//                return url.substring(start, end); // Returns coordinates as "lat,lng"
//            }
//
//            if (url.contains("!3d") && url.contains("!4d")) {
//                int latIndex = url.indexOf("!3d") + 3; // Start of latitude
//                int lonIndex = url.indexOf("!4d") + 3; // Start of longitude
//
//                int latEnd = url.indexOf("!", latIndex);
//                if (latEnd == -1) latEnd = url.length();
//
//                int lonEnd = url.indexOf("!", lonIndex);
//                if (lonEnd == -1) lonEnd = url.indexOf("?", lonIndex); // Stop at '?' if present
//                if (lonEnd == -1) lonEnd = url.length(); // If no '?', take till end of URL
//
//                String latitude = url.substring(latIndex, latEnd);
//                String longitude = url.substring(lonIndex, lonEnd);
//
//                return latitude + "," + longitude;
//            }
//
//        } catch (Exception e) {
//            Log.e("ExtractCoordinates", "Failed to extract coordinates", e);
//        }
//        return null;// Coordinates not found
//    }
//
//
//    // Launches Google Maps with directions between two sets of coordinates
//    public void launchGoogleMaps(String fromCoordinates, String toCoordinates) {
//        String mapsUrl = "https://www.google.com/maps/dir/?api=1"
//                + "&origin=" + fromCoordinates
//                + "&destination=" + toCoordinates
//                + "&travelmode=driving"; // Can change 'driving' to 'walking', 'transit', etc.
//
//        Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(mapsUrl));
//        intent.setPackage("com.google.android.apps.maps"); // Ensure it opens in Google Maps
//
//        // Check if Google Maps is installed
//        if (intent.resolveActivity(getPackageManager()) != null) {
//            startActivity(intent);
//        } else {
//            Log.e("Error", "Google Maps app is not installed");
//        }
//    }
//
//    @Override
//    protected void onDestroy() {
//        super.onDestroy();
//    }
//}
