package com.example.comp1786_CW_gcs240217;

import android.content.Context;
import android.os.Handler;
import android.os.Looper;

import com.example.comp1786_CW_gcs240217.Packages.Event;
import com.example.comp1786_CW_gcs240217.Packages.Session;

import org.json.JSONObject;

import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class CloudSyncManager {

    private static final String FIREBASE_RTD_URL = "https://events-c75a6-default-rtdb.asia-southeast1.firebasedatabase.app/events.json";
    private static final ExecutorService executor = Executors.newSingleThreadExecutor();
    private static final Handler mainHandler = new Handler(Looper.getMainLooper());

    public interface SyncCallback {
        void onSuccess();
        void onError(String errorMessage);
    }

    public static void syncAllEventsToCloud(Context context, DatabaseHelper dbHelper, SyncCallback callback) {
        if (!NetworkUtils.isNetworkAvailable(context)) {
            if (callback != null) {
                callback.onError(context.getString(R.string.noNetworkAvailable));
            }
            return;
        }

        executor.execute(() -> {
            try {
                List<Event> events = dbHelper.getAllEvents();
                JSONObject rootJson = new JSONObject();

                for (Event event : events) {
                    JSONObject eventJson = new JSONObject();
                    eventJson.put("id", event.getId());
                    eventJson.put("name", event.getName());
                    eventJson.put("description", event.getDescription() != null ? event.getDescription() : "");
                    eventJson.put("date", event.getDate() != null ? event.getDate() : "");
                    eventJson.put("location", event.getLocation() != null ? event.getLocation() : "");
                    eventJson.put("organiser", event.getOrganiser() != null ? event.getOrganiser() : "");
                    eventJson.put("type", event.getType() != null ? event.getType() : "");
                    eventJson.put("status", event.getStatus() != null ? event.getStatus() : "");
                    eventJson.put("contactEmail", event.getContactEmail() != null ? event.getContactEmail() : "");
                    eventJson.put("contactPhone", event.getContactPhone() != null ? event.getContactPhone() : "");

                    // Add linked sessions
                    List<Session> sessions = dbHelper.getSessionsForEvent(event.getId());
                    JSONObject sessionsJson = new JSONObject();
                    for (Session session : sessions) {
                        JSONObject sessionJson = new JSONObject();
                        sessionJson.put("id", session.getId());
                        sessionJson.put("eventId", session.getEventId());
                        sessionJson.put("name", session.getName());
                        sessionJson.put("time", session.getTime() != null ? session.getTime() : "");
                        sessionJson.put("speaker", session.getSpeaker() != null ? session.getSpeaker() : "");
                        sessionJson.put("room", session.getRoom() != null ? session.getRoom() : "");
                        sessionJson.put("type", session.getType() != null ? session.getType() : "");
                        sessionJson.put("description", session.getDescription() != null ? session.getDescription() : "");

                        sessionsJson.put("session_" + session.getId(), sessionJson);
                    }
                    eventJson.put("sessions", sessionsJson);

                    rootJson.put("event_" + event.getId(), eventJson);
                }

                URL url = new URL(FIREBASE_RTD_URL);
                HttpURLConnection conn = (HttpURLConnection) url.openConnection();
                conn.setRequestMethod("PUT");
                conn.setRequestProperty("Content-Type", "application/json; charset=UTF-8");
                conn.setDoOutput(true);
                conn.setConnectTimeout(10000);
                conn.setReadTimeout(10000);

                byte[] body = rootJson.toString().getBytes(StandardCharsets.UTF_8);
                try (OutputStream os = conn.getOutputStream()) {
                    os.write(body, 0, body.length);
                }

                int responseCode = conn.getResponseCode();
                conn.disconnect();

                if (responseCode == HttpURLConnection.HTTP_OK || responseCode == HttpURLConnection.HTTP_NO_CONTENT) {
                    mainHandler.post(() -> {
                        if (callback != null) {
                            callback.onSuccess();
                        }
                    });
                } else {
                    mainHandler.post(() -> {
                        if (callback != null) {
                            callback.onError("Server HTTP Error: " + responseCode);
                        }
                    });
                }

            } catch (Exception e) {
                mainHandler.post(() -> {
                    if (callback != null) {
                        callback.onError("Sync failed: " + e.getMessage());
                    }
                });
            }
        });
    }

    public static void autoSyncInBackground(Context context, DatabaseHelper dbHelper) {
        if (context == null || dbHelper == null) return;
        if (NetworkUtils.isNetworkAvailable(context)) {
            syncAllEventsToCloud(context, dbHelper, null);
        }
    }
}
