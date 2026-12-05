package com.example.comp1786_CW_gcs240217;

import android.app.DatePickerDialog;
import android.os.Build;
import android.os.Bundle;
import android.util.Patterns; //Email and Phone Validation
import android.view.LayoutInflater; //Convert xml Views to Java Objects
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;

import com.example.comp1786_CW_gcs240217.Packages.Event;
import com.google.android.material.bottomsheet.BottomSheetDialogFragment;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

import java.util.Calendar;
import java.util.Locale;

public class AddEventFragment extends BottomSheetDialogFragment {
    private static final String ARG_EVENT = "arg_event";

    private TextInputLayout tilEventName, tilDate, tilLocation, tilOrganiser, tilDescription, tilContactEmail, tilContactPhone;
    private TextInputEditText etEventName, etDescription, etLocation, etDate, etOrganiser, etContactEmail, etContactPhone;
    private Spinner spinnerEventType, spinnerEventStatus;
    private TextView tvTitle;
    private Button btnSave;
    private Event existingEvent;

    public static AddEventFragment newInstance(@Nullable Event event) {
        AddEventFragment fragment = new AddEventFragment();
        if (event != null) {
            Bundle args = new Bundle();
            args.putSerializable(ARG_EVENT, event);
            fragment.setArguments(args);
        }
        return fragment;
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_add_event, container, false);

        tvTitle = view.findViewById(R.id.tvAddEventTitle);

        tilEventName = view.findViewById(R.id.tilEventName);
        tilDate = view.findViewById(R.id.tilDate);
        tilLocation = view.findViewById(R.id.tilLocation);
        tilOrganiser = view.findViewById(R.id.tilOrganiser);
        tilDescription = view.findViewById(R.id.tilDescription);
        tilContactEmail = view.findViewById(R.id.tilContactEmail);
        tilContactPhone = view.findViewById(R.id.tilContactPhone);

        etEventName = view.findViewById(R.id.etEventName);
        etDescription = view.findViewById(R.id.etDescription);
        etLocation = view.findViewById(R.id.etLocation);
        etDate = view.findViewById(R.id.etDate);
        etOrganiser = view.findViewById(R.id.etOrganiser);
        etContactEmail = view.findViewById(R.id.etContactEmail);
        etContactPhone = view.findViewById(R.id.etContactPhone);

        spinnerEventType = view.findViewById(R.id.spinnerEventType);
        spinnerEventStatus = view.findViewById(R.id.spinnerEventStatus);
        btnSave = view.findViewById(R.id.btnSave);

        // Setup Event Type Spinner
        String[] eventTypes = new String[]{"Conference", "Workshop", "Seminar", "Social", "Other"};
        ArrayAdapter<String> typeAdapter = new ArrayAdapter<>(requireContext(), android.R.layout.simple_spinner_item, eventTypes);
        typeAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerEventType.setAdapter(typeAdapter);

        // Setup Event Status Spinner
        String[] eventStatuses = new String[]{"Upcoming", "Completed", "Cancelled"};
        ArrayAdapter<String> statusAdapter = new ArrayAdapter<>(requireContext(), android.R.layout.simple_spinner_item, eventStatuses);
        statusAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerEventStatus.setAdapter(statusAdapter);

        // Check if editing existing event
        if (getArguments() != null) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                existingEvent = getArguments().getSerializable(ARG_EVENT, Event.class);
            } else {
                @SuppressWarnings("deprecation")
                Event temp = (Event) getArguments().getSerializable(ARG_EVENT);
                existingEvent = temp;
            }
        }

        if (existingEvent != null) {
            tvTitle.setText(R.string.editEventTitle);
            btnSave.setText(R.string.btnUpdate);

            etEventName.setText(existingEvent.getName());
            etDescription.setText(existingEvent.getDescription());
            etLocation.setText(existingEvent.getLocation());
            etDate.setText(existingEvent.getDate());
            etOrganiser.setText(existingEvent.getOrganiser());
            etContactEmail.setText(existingEvent.getContactEmail());
            etContactPhone.setText(existingEvent.getContactPhone());

            // Select matching type in spinner
            if (existingEvent.getType() != null) {
                for (int i = 0; i < eventTypes.length; i++) {
                    if (eventTypes[i].equalsIgnoreCase(existingEvent.getType())) {
                        spinnerEventType.setSelection(i);
                        break;
                    }
                }
            }

            // Select matching status in spinner
            if (existingEvent.getStatus() != null) {
                for (int i = 0; i < eventStatuses.length; i++) {
                    if (eventStatuses[i].equalsIgnoreCase(existingEvent.getStatus())) {
                        spinnerEventStatus.setSelection(i);
                        break;
                    }
                }
            }
        }

        // Setup Date Picker
        etDate.setOnClickListener(v -> {
            Calendar calendar = Calendar.getInstance();
            int year = calendar.get(Calendar.YEAR);
            int month = calendar.get(Calendar.MONTH);
            int day = calendar.get(Calendar.DAY_OF_MONTH);

            DatePickerDialog datePickerDialog = new DatePickerDialog(requireContext(), (view1, year1, month1, dayOfMonth) -> {
                String formattedDate = String.format(Locale.getDefault(), "%02d/%02d/%d", dayOfMonth, (month1 + 1), year1);
                etDate.setText(formattedDate);
                if (tilDate != null) {
                    tilDate.setError(null);
                }
            }, year, month, day);
            datePickerDialog.show();
        });

        btnSave.setOnClickListener(v -> validateAndSaveEvent());

        return view;
    }

    private void validateAndSaveEvent() {
        if (tilEventName != null) tilEventName.setError(null);
        if (tilDate != null) tilDate.setError(null);
        if (tilLocation != null) tilLocation.setError(null);
        if (tilOrganiser != null) tilOrganiser.setError(null);
        if (tilDescription != null) tilDescription.setError(null);
        if (tilContactEmail != null) tilContactEmail.setError(null);
        if (tilContactPhone != null) tilContactPhone.setError(null);

        String name = etEventName.getText() != null ? etEventName.getText().toString().trim() : "";
        String date = etDate.getText() != null ? etDate.getText().toString().trim() : "";
        String location = etLocation.getText() != null ? etLocation.getText().toString().trim() : "";
        String organiser = etOrganiser.getText() != null ? etOrganiser.getText().toString().trim() : "";
        String description = etDescription.getText() != null ? etDescription.getText().toString().trim() : "";
        String contactEmail = etContactEmail.getText() != null ? etContactEmail.getText().toString().trim() : "";
        String contactPhone = etContactPhone.getText() != null ? etContactPhone.getText().toString().trim() : "";
        String type = spinnerEventType.getSelectedItem() != null ? spinnerEventType.getSelectedItem().toString() : "";
        String status = spinnerEventStatus.getSelectedItem() != null ? spinnerEventStatus.getSelectedItem().toString() : "";

        boolean isValid = true;

        if (name.isEmpty()) {
            if (tilEventName != null) tilEventName.setError(getString(R.string.errEventNameRequired));
            isValid = false;
        }

        if (date.isEmpty()) {
            if (tilDate != null) tilDate.setError(getString(R.string.errDateRequired));
            isValid = false;
        } else if (!date.matches("^(0[1-9]|[12][0-9]|3[01])/(0[1-9]|1[0-2])/(19|20)\\d\\d$")) {
            if (tilDate != null) tilDate.setError(getString(R.string.errDateFormatInvalid));
            isValid = false;
        }

        if (location.isEmpty()) {
            if (tilLocation != null) tilLocation.setError(getString(R.string.errLocationRequired));
            isValid = false;
        }

        if (organiser.isEmpty()) {
            if (tilOrganiser != null) tilOrganiser.setError(getString(R.string.errOrganiserRequired));
            isValid = false;
        }

        if (!contactEmail.isEmpty() && !Patterns.EMAIL_ADDRESS.matcher(contactEmail).matches()) {
            if (tilContactEmail != null) tilContactEmail.setError(getString(R.string.errEmailInvalid));
            isValid = false;
        }

        if (!contactPhone.isEmpty() && !Patterns.PHONE.matcher(contactPhone).matches()) {
            if (tilContactPhone != null) tilContactPhone.setError(getString(R.string.errPhoneInvalid));
            isValid = false;
        }

        if (!isValid) {
            return;
        }

        // Duplicate Check (Same Name and Date)
        DatabaseHelper dbHelper = new DatabaseHelper(requireContext());
        long excludeId = (existingEvent != null) ? existingEvent.getId() : -1;
        if (dbHelper.isDuplicateEvent(name, date, excludeId)) {
            if (tilEventName != null) tilEventName.setError(getString(R.string.errDuplicateEvent));
            if (tilDate != null) tilDate.setError(getString(R.string.errDuplicateEvent));
            Toast.makeText(requireContext(), R.string.errDuplicateEvent, Toast.LENGTH_LONG).show();
            return;
        }

        showConfirmationDialog(name, description, date, location, organiser, type, status, contactEmail, contactPhone);
    }

    private void showConfirmationDialog(String name, String description, String date, String location,
                                        String organiser, String type, String status,
                                        String contactEmail, String contactPhone) {
        View dialogView = LayoutInflater.from(requireContext()).inflate(R.layout.dialog_event_confirmation, null);

        TextView tvName = dialogView.findViewById(R.id.tvConfirmName);
        TextView tvDateLocation = dialogView.findViewById(R.id.tvConfirmDateLocation);
        TextView tvOrganiser = dialogView.findViewById(R.id.tvConfirmOrganiser);
        TextView tvTypeStatus = dialogView.findViewById(R.id.tvConfirmTypeStatus);

        TextView tvDescription = dialogView.findViewById(R.id.tvConfirmDescription);
        TextView lblDescription = dialogView.findViewById(R.id.lblConfirmDescription);
        TextView tvEmail = dialogView.findViewById(R.id.tvConfirmEmail);
        TextView lblEmail = dialogView.findViewById(R.id.lblConfirmEmail);
        TextView tvPhone = dialogView.findViewById(R.id.tvConfirmPhone);
        TextView lblPhone = dialogView.findViewById(R.id.lblConfirmPhone);

        Button btnConfirmEdit = dialogView.findViewById(R.id.btnConfirmEdit);
        Button btnConfirmSave = dialogView.findViewById(R.id.btnConfirmSave);

        tvName.setText(name);
        tvDateLocation.setText(String.format(Locale.getDefault(), "%s • %s", date, location));
        tvOrganiser.setText(organiser);
        tvTypeStatus.setText(String.format(Locale.getDefault(), "%s (%s)", type, status));

        if (!description.isEmpty()) {
            tvDescription.setText(description);
            tvDescription.setVisibility(View.VISIBLE);
            lblDescription.setVisibility(View.VISIBLE);
        } else {
            tvDescription.setVisibility(View.GONE);
            lblDescription.setVisibility(View.GONE);
        }

        if (!contactEmail.isEmpty()) {
            tvEmail.setText(contactEmail);
            tvEmail.setVisibility(View.VISIBLE);
            lblEmail.setVisibility(View.VISIBLE);
        } else {
            tvEmail.setVisibility(View.GONE);
            lblEmail.setVisibility(View.GONE);
        }

        if (!contactPhone.isEmpty()) {
            tvPhone.setText(contactPhone);
            tvPhone.setVisibility(View.VISIBLE);
            lblPhone.setVisibility(View.VISIBLE);
        } else {
            tvPhone.setVisibility(View.GONE);
            lblPhone.setVisibility(View.GONE);
        }

        AlertDialog alertDialog = new AlertDialog.Builder(requireContext())
                .setView(dialogView)
                .setCancelable(true)
                .create();

        btnConfirmEdit.setOnClickListener(v -> alertDialog.dismiss());

        btnConfirmSave.setOnClickListener(v -> {
            alertDialog.dismiss();

            Event event;
            if (existingEvent != null) {
                event = new Event(existingEvent.getId(), name, description, date, location, organiser, type, status, contactEmail, contactPhone);
            } else {
                event = new Event(name, description, date, location, organiser, type, status, contactEmail, contactPhone);
            }

            Bundle result = new Bundle();
            result.putSerializable("eventObj", event);
            result.putBoolean("isEdit", existingEvent != null);
            getParentFragmentManager().setFragmentResult("eventRequestKey", result);

            String message = existingEvent != null ? "Event updated: " + name : "Event saved: " + name;
            Toast.makeText(getContext(), message, Toast.LENGTH_SHORT).show();
            dismiss();
        });

        alertDialog.show();
    }
}
