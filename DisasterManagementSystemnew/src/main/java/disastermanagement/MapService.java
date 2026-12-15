package com.disastermanagement;

import javax.swing.*;
import java.awt.Desktop;
import java.net.URI;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

public class MapService {

    /**
     * Opens Google Maps centered on given latitude and longitude.
     */
    public static void openMapCoordinates(double lat, double lon) {
        String url = String.format(java.util.Locale.US, "https://www.google.com/maps/search/?api=1&query=%f,%f", lat, lon);
        openBrowser(url);
    }

    /**
     * Opens Google Maps searching for a textual address or landmark.
     */
    public static void openMapLocation(String locationQuery) {
        if (locationQuery == null || locationQuery.trim().isEmpty()) {
            openGoogleMapsDefault();
            return;
        }
        try {
            String encoded = URLEncoder.encode(locationQuery.trim(), StandardCharsets.UTF_8);
            String url = "https://www.google.com/maps/search/?api=1&query=" + encoded;
            openBrowser(url);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    /**
     * Opens Google Maps for picking a location.
     */
    public static void openGoogleMapsDefault() {
        openBrowser("https://www.google.com/maps");
    }

    private static void openBrowser(String url) {
        try {
            if (Desktop.isDesktopSupported() && Desktop.getDesktop().isSupported(Desktop.Action.BROWSE)) {
                Desktop.getDesktop().browse(new URI(url));
            } else {
                // Windows fallback
                Runtime.getRuntime().exec(new String[]{"rundll32", "url.dll,FileProtocolHandler", url});
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(null, "Unable to open browser: " + e.getMessage(), "Map Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}
