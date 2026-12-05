package com.example.comp1786_CW_gcs240217;

import android.app.TimePickerDialog;
import android.os.Build;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.example.comp1786_CW_gcs240217.Packages.Session;
import com.google.android.material.bottomsheet.BottomSheetDialogFragment;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

import java.util.Calendar;
import java.util.Locale;

public class AddSessionFragment extends BottomSheetDialogFragment {
    private static final String ARG_EVENT_ID = "arg_event_id";
    private static final String ARG_SESSION = "arg_session";

    private TextInputLayout tilSessionName, tilSessionTime, tilSpeaker, tilRoom, tilSessionDescription;
    private TextInputEditText etSessionName, etSessionTime, etSpeaker, etRoom, etSessionDescription;
    private Spinner spinnerSessionType;
    private TextView tvTitle;
    private Button btnSave;

    private long eventId = -1;
    private Session existingSession;

    public static AddSessionFragment newInstance(long eventId, @Nullable Session session) {
        AddSessionFragment fragment = new AddSessionFragment();
        Bundle args = new Bundle();
        args.putLong(ARG_EVENT_ID, eventId);
        if (session != null) {
            args.putSerializable(ARG_SESSION, session);
        }
        fragment.setArguments(args);
        return fragment;
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_add_session, container, false);

        tvTitle = view.findViewById(R.id.tvAddSessionTitle);

        tilSessionName = view.findViewById(R.id.tilSessionName);
        tilSessionTime = view.findViewById(R.id.tilSessionTime);
        tilSpeaker = view.findViewById(R.id.tilSpeaker);
        tilRoom = view.findViewById(R.id.tilRoom);
        tilSessionDescription = view.findViewById(R.id.tilSessionDescription);

        etSessionName = view.findViewById(R.id.etSessionName);
        etSessionTime = view.findViewById(R.id.etSessionTime);
        etSpeaker = view.findViewById(R.id.etSpeaker);
        etRoom = view.findViewById(R.id.etRoom);
        etSessionDescription = view.findViewById(R.id.etSessionDescription);

        spinnerSessionType = view.findViewById(R.id.spinnerSessionType);
        btnSave = view.findViewById(R.id.btnSaveSession);

        String[] sessionTypes = new String[]{"Workshop", "Presentation", "Panel Discussion", "Networking", "Keynote", "Others"};
        ArrayAdapter<String> typeAdapter = new ArrayAdapter<>(requireContext(), android.R.layout.simple_spinner_item, sessionTypes);
        typeAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerSessionType.setAdapter(typeAdapter);

        if (getArguments() != null) {
            eventId = getArguments().getLong(ARG_EVENT_ID, -1);
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                existingSession = getArguments().getSerializable(ARG_SESSION, Session.class);
            } else {
                @SuppressWarnings("deprecation")
                Session temp = (Session) getArguments().getSerializable(ARG_SESSION);
                existingSession = temp;
            }
        }

        if (existingSession != null) {
            tvTitle.setText(R.string.editSessionTitle);
            btnSave.setText(R.string.btnUpdateSession);

            etSessionName.setText(existingSession.getName());
            etSessionTime.setText(existingSession.getTime());
            etSpeaker.setText(existingSession.getSpeaker());
            etRoom.setText(existingSession.getRoom());
            etSessionDescription.setText(existingSession.getDescription());

            if (existingSession.getType() != null) {
                for (int i = 0; i < sessionTypes.length; i++) {
                    if (sessionTypes[i].equalsIgnoreCase(existingSession.getType())) {
                        spinnerSessionType.setSelection(i);
                        break;
                    }
                }
            }
        }

        // Time Picker Setup
        etSessionTime.setOnClickListener(v -> {
            Calendar calendar = Calendar.getInstance();
            int hour = calendar.get(Calendar.HOUR_OF_DAY);
            int minute = calendar.get(Calendar.MINUTE);

            TimePickerDialog timePickerDialog = new TimePickerDialog(requireContext(), (view1, hourOfDay, minute1) -> {
                String amPm = hourOfDay >= 12 ? "PM" : "AM";
                int displayHour = hourOfDay % 12;
                if (displayHour == 0) displayHour = 12;
                String formattedTime = String.format(Locale.getDefault(), "%02d:%02d %s", displayHour, minute1, amPm);
                etSessionTime.setText(formattedTime);
                if (tilSessionTime != null) {
                    tilSessionTime.setError(null);
                }
            }, hour, minute, false);
            timePickerDialog.show();
        });

        btnSave.setOnClickListener(v -> saveSession());

        return view;
    }

    private void saveSession() {
        if (tilSessionName != null) tilSessionName.setError(null);
        if (tilSessionTime != null) tilSessionTime.setError(null);

        String name = etSessionName.getText() != null ? etSessionName.getText().toString().trim() : "";
        String time = etSessionTime.getText() != null ? etSessionTime.getText().toString().trim() : "";
        String speaker = etSpeaker.getText() != null ? etSpeaker.getText().toString().trim() : "";
        String room = etRoom.getText() != null ? etRoom.getText().toString().trim() : "";
        String description = etSessionDescription.getText() != null ? etSessionDescription.getText().toString().trim() : "";
        String type = spinnerSessionType.getSelectedItem() != null ? spinnerSessionType.getSelectedItem().toString() : "";

        boolean isValid = true;

        if (name.isEmpty()) {
            if (tilSessionName != null) tilSessionName.setError(getString(R.string.errSessionNameRequired));
            isValid = false;
        }

        if (time.isEmpty()) {
            if (tilSessionTime != null) tilSessionTime.setError(getString(R.string.errSessionTimeRequired));
            isValid = false;
        }

        if (!isValid) {
            return;
        }

        Session session;
        if (existingSession != null) {
            session = new Session(existingSession.getId(), eventId, name, time, speaker, room, type, description);
        } else {
            session = new Session(eventId, name, time, speaker, room, type, description);
        }

        Bundle result = new Bundle();
        result.putSerializable("sessionObj", session);
        result.putBoolean("isEditSession", existingSession != null);
        getParentFragmentManager().setFragmentResult("sessionRequestKey", result);

        String message = existingSession != null ? "Session updated: " + name : "Session added: " + name;
        Toast.makeText(getContext(), message, Toast.LENGTH_SHORT).show();
        dismiss();
    }
}
