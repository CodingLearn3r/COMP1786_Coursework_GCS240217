package com.example.comp1786_CW_gcs240217;

import android.content.Context;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.comp1786_CW_gcs240217.Packages.Event;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class EventAdapter extends RecyclerView.Adapter<EventAdapter.EventViewHolder> {

    public interface OnEventClickListener {
        void onEventClick(Event event);
        void onEditClick(Event event);
        void onDeleteClick(Event event);
    }

    private List<Event> eventList = new ArrayList<>();
    private final OnEventClickListener listener;
    private DatabaseHelper dbHelper;

    public EventAdapter(Context context, OnEventClickListener listener) {
        this.listener = listener;
        if (context != null) {
            this.dbHelper = new DatabaseHelper(context.getApplicationContext());
        }
    }

    public void setEventList(List<Event> events) {
        this.eventList = events != null ? events : new ArrayList<>();
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public EventViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_event, parent, false);
        return new EventViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull EventViewHolder holder, int position) {
        Event event = eventList.get(position);
        holder.bind(event, listener, dbHelper);
    }

    @Override
    public int getItemCount() {
        return eventList.size();
    }

    static class EventViewHolder extends RecyclerView.ViewHolder {
        private final TextView tvName;
        private final TextView tvStatus;
        private final TextView tvTypeDate;
        private final TextView tvDetails;
        private final TextView tvContact;
        private final TextView tvSessionsCount;
        private final TextView tvDescription;
        private final ImageButton btnEdit;
        private final ImageButton btnDelete;

        public EventViewHolder(@NonNull View itemView) {
            super(itemView);
            tvName = itemView.findViewById(R.id.tvItemName);
            tvStatus = itemView.findViewById(R.id.tvItemStatus);
            tvTypeDate = itemView.findViewById(R.id.tvItemTypeDate);
            tvDetails = itemView.findViewById(R.id.tvItemDetails);
            tvContact = itemView.findViewById(R.id.tvItemContact);
            tvSessionsCount = itemView.findViewById(R.id.tvItemSessionsCount);
            tvDescription = itemView.findViewById(R.id.tvItemDescription);
            btnEdit = itemView.findViewById(R.id.btnItemEdit);
            btnDelete = itemView.findViewById(R.id.btnItemDelete);
        }

        public void bind(Event event, OnEventClickListener listener, DatabaseHelper dbHelper) {
            tvName.setText(event.getName());

            String type = event.getType() != null ? event.getType() : "Event";
            String date = event.getDate() != null ? event.getDate() : "N/A";
            tvTypeDate.setText(String.format(Locale.getDefault(), "%s • %s", type, date));

            String location = event.getLocation() != null ? event.getLocation() : "N/A";
            String organiser = event.getOrganiser() != null ? event.getOrganiser() : "N/A";
            tvDetails.setText(String.format(Locale.getDefault(), "Location: %s | By: %s", location, organiser));

            String email = event.getContactEmail() != null ? event.getContactEmail().trim() : "";
            String phone = event.getContactPhone() != null ? event.getContactPhone().trim() : "";

            if (!email.isEmpty() || !phone.isEmpty()) {
                StringBuilder contactText = new StringBuilder();
                if (!email.isEmpty()) {
                    contactText.append("Email: ").append(email);
                }
                if (!phone.isEmpty()) {
                    if (contactText.length() > 0) {
                        contactText.append(" | ");
                    }
                    contactText.append("Phone: ").append(phone);
                }
                tvContact.setText(contactText.toString());
                tvContact.setVisibility(View.VISIBLE);
            } else {
                tvContact.setVisibility(View.GONE);
            }

            // Bind Total Sessions Count
            if (dbHelper != null) {
                int sessionCount = dbHelper.getSessionsCountForEvent(event.getId());
                tvSessionsCount.setText(String.format(Locale.getDefault(), "Sessions: %d", sessionCount));
                tvSessionsCount.setVisibility(View.VISIBLE);
            } else {
                tvSessionsCount.setVisibility(View.GONE);
            }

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
                    badgeColor = Color.parseColor("#388E3C"); // Green
                    break;
                case "cancelled":
                    badgeColor = Color.parseColor("#D32F2F"); // Red
                    break;
                case "upcoming":
                default:
                    badgeColor = Color.parseColor("#1976D2"); // Blue
                    break;
            }

            GradientDrawable drawable = new GradientDrawable();
            drawable.setShape(GradientDrawable.RECTANGLE);
            drawable.setCornerRadius(16);
            drawable.setColor(badgeColor);
            tvStatus.setBackground(drawable);
            tvStatus.setPadding(16, 8, 16, 8);

            // Item click listener to navigate to EventDetailActivity
            itemView.setOnClickListener(v -> {
                if (listener != null) {
                    listener.onEventClick(event);
                }
            });

            // Button Callbacks
            btnEdit.setOnClickListener(v -> {
                if (listener != null) {
                    listener.onEditClick(event);
                }
            });

            btnDelete.setOnClickListener(v -> {
                if (listener != null) {
                    listener.onDeleteClick(event);
                }
            });
        }
    }
}
