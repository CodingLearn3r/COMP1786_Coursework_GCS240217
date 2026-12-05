package com.example.comp1786_CW_gcs240217;

import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.os.Build;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.comp1786_CW_gcs240217.Packages.Event;
import com.example.comp1786_CW_gcs240217.Packages.Session;
import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.floatingactionbutton.FloatingActionButton;

import java.util.List;
import java.util.Locale;

public class EventDetailActivity extends AppCompatActivity implements SessionAdapter.OnSessionClickListener {

    public static final String EXTRA_EVENT = "extra_event";

    private DatabaseHelper dbHelper;
    private SessionAdapter sessionAdapter;
    private Event event;

    private TextView tvName, tvStatus, tvTypeDate, tvLocationOrganiser, tvContact, tvDescription, tvSessionsCount, tvEmptySessionsState;
    private EditText etSearchSessions;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_event_detail);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        dbHelper = new DatabaseHelper(this);

        if (getIntent() != null) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                event = getIntent().getSerializableExtra(EXTRA_EVENT, Event.class);
            } else {
                @SuppressWarnings("deprecation")
                Event temp = (Event) getIntent().getSerializableExtra(EXTRA_EVENT);
                event = temp;
            }
        }

        if (event == null) {
            Toast.makeText(this, "Event not found", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        MaterialToolbar toolbar = findViewById(R.id.toolbar);
        toolbar.setTitle(event.getName());
        toolbar.setNavigationOnClickListener(v -> finish());

        tvName = findViewById(R.id.tvDetailEventName);
        tvStatus = findViewById(R.id.tvDetailEventStatus);
        tvTypeDate = findViewById(R.id.tvDetailTypeDate);
        tvLocationOrganiser = findViewById(R.id.tvDetailLocationOrganiser);
        tvContact = findViewById(R.id.tvDetailContact);
        tvDescription = findViewById(R.id.tvDetailDescription);
        tvSessionsCount = findViewById(R.id.tvDetailSessionsCount);
        tvEmptySessionsState = findViewById(R.id.tvEmptySessionsState);
        etSearchSessions = findViewById(R.id.etSearchSessions);

        displayEventHeader();

        RecyclerView recyclerView = findViewById(R.id.recyclerViewSessions);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        sessionAdapter = new SessionAdapter(this);
        recyclerView.setAdapter(sessionAdapter);

        // Session Real-time Search TextWatcher
        etSearchSessions.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) { }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                loadSessionsFromDatabase();
            }

            @Override
            public void afterTextChanged(Editable s) { }
        });

        FloatingActionButton fabAddSession = findViewById(R.id.fabAddSession);
        fabAddSession.setOnClickListener(v -> {
            AddSessionFragment fragment = AddSessionFragment.newInstance(event.getId(), null);
            fragment.show(getSupportFragmentManager(), "AddSessionFragment");
        });

        // Result listener for Add/Edit Session
        getSupportFragmentManager().setFragmentResultListener("sessionRequestKey", this, (requestKey, bundle) -> {
            Session session;
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                session = bundle.getSerializable("sessionObj", Session.class);
            } else {
                @SuppressWarnings("deprecation")
                Session temp = (Session) bundle.getSerializable("sessionObj");
                session = temp;
            }

            boolean isEditSession = bundle.getBoolean("isEditSession", false);

            if (session != null) {
                if (isEditSession) {
                    dbHelper.updateSession(session);
                } else {
                    dbHelper.insertSession(session);
                }
                loadSessionsFromDatabase();
                CloudSyncManager.autoSyncInBackground(EventDetailActivity.this, dbHelper);
            }
        });

        loadSessionsFromDatabase();
    }

    private void displayEventHeader() {
        tvName.setText(event.getName());

        String type = event.getType() != null ? event.getType() : "Event";
        String date = event.getDate() != null ? event.getDate() : "N/A";
        tvTypeDate.setText(String.format(Locale.getDefault(), "%s • %s", type, date));

        String location = event.getLocation() != null ? event.getLocation() : "N/A";
        String organiser = event.getOrganiser() != null ? event.getOrganiser() : "N/A";
        tvLocationOrganiser.setText(String.format(Locale.getDefault(), "Location: %s | By: %s", location, organiser));

        // Contact Info
        String email = event.getContactEmail() != null ? event.getContactEmail().trim() : "";
        String phone = event.getContactPhone() != null ? event.getContactPhone().trim() : "";
        if (!email.isEmpty() || !phone.isEmpty()) {
            StringBuilder contactText = new StringBuilder();
            if (!email.isEmpty()) contactText.append("Email: ").append(email);
            if (!phone.isEmpty()) {
                if (contactText.length() > 0) contactText.append(" | ");
                contactText.append("Phone: ").append(phone);
            }
            tvContact.setText(contactText.toString());
            tvContact.setVisibility(View.VISIBLE);
        } else {
            tvContact.setVisibility(View.GONE);
        }

        // Description
        if (event.getDescription() != null && !event.getDescription().trim().isEmpty()) {
            tvDescription.setText(event.getDescription());
            tvDescription.setVisibility(View.VISIBLE);
        } else {
            tvDescription.setVisibility(View.GONE);
        }

        // Status Styling
        String status = event.getStatus() != null ? event.getStatus() : "Upcoming";
        tvStatus.setText(status);

        int badgeColor;
        switch (status.toLowerCase(Locale.ROOT)) {
            case "completed":
                badgeColor = Color.parseColor("#388E3C");
                break;
            case "cancelled":
                badgeColor = Color.parseColor("#D32F2F");
                break;
            case "upcoming":
            default:
                badgeColor = Color.parseColor("#1976D2");
                break;
        }

        GradientDrawable drawable = new GradientDrawable();
        drawable.setShape(GradientDrawable.RECTANGLE);
        drawable.setCornerRadius(16);
        drawable.setColor(badgeColor);
        tvStatus.setBackground(drawable);
        tvStatus.setPadding(16, 8, 16, 8);
    }

    private void loadSessionsFromDatabase() {
        if (event == null) return;

        String query = etSearchSessions.getText() != null ? etSearchSessions.getText().toString().trim() : "";
        List<Session> sessions = dbHelper.searchSessionsForEvent(event.getId(), query);
        sessionAdapter.setSessionList(sessions);

        int totalCount = dbHelper.getSessionsCountForEvent(event.getId());
        tvSessionsCount.setText(getString(R.string.sessionsCountLabel, totalCount));

        if (sessions.isEmpty()) {
            if (!query.isEmpty()) {
                tvEmptySessionsState.setText(R.string.noSearchSessionsFound);
            } else {
                tvEmptySessionsState.setText(R.string.emptySessions);
            }
            tvEmptySessionsState.setVisibility(View.VISIBLE);
        } else {
            tvEmptySessionsState.setVisibility(View.GONE);
        }
    }

    @Override
    public void onEditSessionClick(Session session) {
        AddSessionFragment editFragment = AddSessionFragment.newInstance(event.getId(), session);
        editFragment.show(getSupportFragmentManager(), "EditSessionFragment");
    }

    @Override
    public void onDeleteSessionClick(Session session) {
        new AlertDialog.Builder(this)
                .setTitle(R.string.deleteSession)
                .setMessage(R.string.confirmDeleteSession)
                .setPositiveButton("Delete", (dialog, which) -> {
                    dbHelper.deleteSession(session.getId());
                    Toast.makeText(EventDetailActivity.this, "Session deleted", Toast.LENGTH_SHORT).show();
                    loadSessionsFromDatabase();
                    CloudSyncManager.autoSyncInBackground(EventDetailActivity.this, dbHelper);
                })
                .setNegativeButton("Cancel", null)
                .show();
    }
}
