package com.example.comp1786_CW_gcs240217;

import android.app.DatePickerDialog;
import android.content.Intent;
import android.os.Build;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.comp1786_CW_gcs240217.Packages.Event;
import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.textfield.TextInputEditText;

import java.util.Calendar;
import java.util.List;
import java.util.Locale;

public class MainActivity extends AppCompatActivity implements EventAdapter.OnEventClickListener {

    private DatabaseHelper dbHelper;
    private EventAdapter adapter;
    private TextView tvEmptyState;

    private EditText etSearchEvents;
    private Button btnFilterEvents;
    private LinearLayout layoutActiveFilter;
    private TextView tvActiveFilterText;
    private TextView tvClearActiveFilter;

    private String activeDateFilter = "";
    private String activeOrganiserFilter = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        dbHelper = new DatabaseHelper(this);

        MaterialToolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);

        RecyclerView recyclerView = findViewById(R.id.recyclerViewEvents);
        tvEmptyState = findViewById(R.id.tvEmptyState);

        etSearchEvents = findViewById(R.id.etSearchEvents);
        btnFilterEvents = findViewById(R.id.btnFilterEvents);
        layoutActiveFilter = findViewById(R.id.layoutActiveFilter);
        tvActiveFilterText = findViewById(R.id.tvActiveFilterText);
        tvClearActiveFilter = findViewById(R.id.tvClearActiveFilter);

        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        adapter = new EventAdapter(this, this);
        recyclerView.setAdapter(adapter);

        Button btnAdd = findViewById(R.id.btnAdd);
        btnAdd.setOnClickListener(v -> {
            AddEventFragment addEventFragment = AddEventFragment.newInstance(null);
            addEventFragment.show(getSupportFragmentManager(), "AddEventFragment");
        });

        // Real-time Event Search Listener
        etSearchEvents.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) { }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                performSearch();
            }

            @Override
            public void afterTextChanged(Editable s) { }
        });

        // Advanced Search Dialog Listener
        btnFilterEvents.setOnClickListener(v -> showAdvancedSearchDialog());

        // Clear Active Filters Listener
        tvClearActiveFilter.setOnClickListener(v -> clearAdvancedFilters());

        // Fragment Result Listener for Add/Edit Event
        getSupportFragmentManager().setFragmentResultListener("eventRequestKey", this, (requestKey, bundle) -> {
            Event event;
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                event = bundle.getSerializable("eventObj", Event.class);
            } else {
                @SuppressWarnings("deprecation")
                Event temp = (Event) bundle.getSerializable("eventObj");
                event = temp;
            }

            boolean isEdit = bundle.getBoolean("isEdit", false);

            if (event != null) {
                if (isEdit) {
                    dbHelper.updateEvent(event);
                } else {
                    dbHelper.insertEvent(event);
                }
                performSearch();
                CloudSyncManager.autoSyncInBackground(MainActivity.this, dbHelper);
            }
        });

        performSearch();
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_main, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        if (item.getItemId() == R.id.action_cloud_upload) {
            triggerManualCloudUpload();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    private void triggerManualCloudUpload() {
        if (!NetworkUtils.isNetworkAvailable(this)) {
            Toast.makeText(this, R.string.noNetworkAvailable, Toast.LENGTH_LONG).show();
            return;
        }

        Toast.makeText(this, R.string.uploadingToCloud, Toast.LENGTH_SHORT).show();
        CloudSyncManager.syncAllEventsToCloud(this, dbHelper, new CloudSyncManager.SyncCallback() {
            @Override
            public void onSuccess() {
                Toast.makeText(MainActivity.this, R.string.uploadSuccess, Toast.LENGTH_LONG).show();
            }

            @Override
            public void onError(String errorMessage) {
                Toast.makeText(MainActivity.this, getString(R.string.uploadFailed) + "\n" + errorMessage, Toast.LENGTH_LONG).show();
            }
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        performSearch();
    }

    private void performSearch() {
        String query = etSearchEvents.getText() != null ? etSearchEvents.getText().toString().trim() : "";
        List<Event> events;

        if (activeDateFilter.isEmpty() && activeOrganiserFilter.isEmpty()) {
            if (query.isEmpty()) {
                events = dbHelper.getAllEvents();
            } else {
                events = dbHelper.searchEvents(query);
            }
        } else {
            events = dbHelper.searchEventsAdvanced(query, activeDateFilter, activeOrganiserFilter);
        }

        adapter.setEventList(events);

        if (events.isEmpty()) {
            if (!query.isEmpty() || !activeDateFilter.isEmpty() || !activeOrganiserFilter.isEmpty()) {
                tvEmptyState.setText(R.string.noSearchEventsFound);
            } else {
                tvEmptyState.setText(R.string.emptyEvents);
            }
            tvEmptyState.setVisibility(View.VISIBLE);
        } else {
            tvEmptyState.setVisibility(View.GONE);
        }
    }

    private void showAdvancedSearchDialog() {
        View dialogView = LayoutInflater.from(this).inflate(R.layout.dialog_advanced_search, null);

        TextInputEditText etFilterDate = dialogView.findViewById(R.id.etFilterDate);
        TextInputEditText etFilterOrganiser = dialogView.findViewById(R.id.etFilterOrganiser);
        Button btnClearFilter = dialogView.findViewById(R.id.btnClearFilter);
        Button btnApplyFilter = dialogView.findViewById(R.id.btnApplyFilter);

        etFilterDate.setText(activeDateFilter);
        etFilterOrganiser.setText(activeOrganiserFilter);

        // Date Picker on Filter Date Field
        etFilterDate.setOnClickListener(v -> {
            Calendar calendar = Calendar.getInstance();
            int year = calendar.get(Calendar.YEAR);
            int month = calendar.get(Calendar.MONTH);
            int day = calendar.get(Calendar.DAY_OF_MONTH);

            DatePickerDialog datePickerDialog = new DatePickerDialog(MainActivity.this, (view1, year1, month1, dayOfMonth) -> {
                String formattedDate = String.format(Locale.getDefault(), "%02d/%02d/%d", dayOfMonth, (month1 + 1), year1);
                etFilterDate.setText(formattedDate);
            }, year, month, day);
            datePickerDialog.show();
        });

        AlertDialog dialog = new AlertDialog.Builder(this)
                .setView(dialogView)
                .setCancelable(true)
                .create();

        btnClearFilter.setOnClickListener(v -> {
            dialog.dismiss();
            clearAdvancedFilters();
        });

        btnApplyFilter.setOnClickListener(v -> {
            dialog.dismiss();
            activeDateFilter = etFilterDate.getText() != null ? etFilterDate.getText().toString().trim() : "";
            activeOrganiserFilter = etFilterOrganiser.getText() != null ? etFilterOrganiser.getText().toString().trim() : "";

            updateFilterBarUI();
            performSearch();
        });

        dialog.show();
    }

    private void clearAdvancedFilters() {
        activeDateFilter = "";
        activeOrganiserFilter = "";
        layoutActiveFilter.setVisibility(View.GONE);
        performSearch();
    }

    private void updateFilterBarUI() {
        if (!activeDateFilter.isEmpty() || !activeOrganiserFilter.isEmpty()) {
            StringBuilder filterText = new StringBuilder("Active Filters: ");
            if (!activeDateFilter.isEmpty()) {
                filterText.append("Date: ").append(activeDateFilter);
            }
            if (!activeOrganiserFilter.isEmpty()) {
                if (!activeDateFilter.isEmpty()) {
                    filterText.append(" | ");
                }
                filterText.append("By: ").append(activeOrganiserFilter);
            }
            tvActiveFilterText.setText(filterText.toString());
            layoutActiveFilter.setVisibility(View.VISIBLE);
        } else {
            layoutActiveFilter.setVisibility(View.GONE);
        }
    }

    @Override
    public void onEventClick(Event event) {
        Intent intent = new Intent(this, EventDetailActivity.class);
        intent.putExtra(EventDetailActivity.EXTRA_EVENT, event);
        startActivity(intent);
    }

    @Override
    public void onEditClick(Event event) {
        AddEventFragment editFragment = AddEventFragment.newInstance(event);
        editFragment.show(getSupportFragmentManager(), "EditEventFragment");
    }

    @Override
    public void onDeleteClick(Event event) {
        new AlertDialog.Builder(this)
                .setTitle(R.string.deleteEvent)
                .setMessage(R.string.confirmDelete)
                .setPositiveButton("Delete", (dialog, which) -> {
                    dbHelper.deleteEvent(event.getId());
                    Toast.makeText(MainActivity.this, "Event deleted", Toast.LENGTH_SHORT).show();
                    performSearch();
                    CloudSyncManager.autoSyncInBackground(MainActivity.this, dbHelper);
                })
                .setNegativeButton("Cancel", null)
                .show();
    }
}
