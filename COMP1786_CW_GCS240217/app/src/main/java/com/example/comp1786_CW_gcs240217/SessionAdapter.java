package com.example.comp1786_CW_gcs240217;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.comp1786_CW_gcs240217.Packages.Session;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class SessionAdapter extends RecyclerView.Adapter<SessionAdapter.SessionViewHolder> {

    public interface OnSessionClickListener {
        void onEditSessionClick(Session session);
        void onDeleteSessionClick(Session session);
    }

    private List<Session> sessionList = new ArrayList<>();
    private final OnSessionClickListener listener;

    public SessionAdapter(OnSessionClickListener listener) {
        this.listener = listener;
    }

    public void setSessionList(List<Session> sessions) {
        this.sessionList = sessions != null ? sessions : new ArrayList<>();
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public SessionViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_session, parent, false);
        return new SessionViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull SessionViewHolder holder, int position) {
        Session session = sessionList.get(position);
        holder.bind(session, listener);
    }

    @Override
    public int getItemCount() {
        return sessionList.size();
    }

    static class SessionViewHolder extends RecyclerView.ViewHolder {
        private final TextView tvName;
        private final TextView tvTimeType;
        private final TextView tvSpeakerRoom;
        private final TextView tvDescription;
        private final ImageButton btnEdit;
        private final ImageButton btnDelete;

        public SessionViewHolder(@NonNull View itemView) {
            super(itemView);
            tvName = itemView.findViewById(R.id.tvSessionName);
            tvTimeType = itemView.findViewById(R.id.tvSessionTimeType);
            tvSpeakerRoom = itemView.findViewById(R.id.tvSessionSpeakerRoom);
            tvDescription = itemView.findViewById(R.id.tvSessionDescription);
            btnEdit = itemView.findViewById(R.id.btnSessionEdit);
            btnDelete = itemView.findViewById(R.id.btnSessionDelete);
        }

        public void bind(Session session, OnSessionClickListener listener) {
            tvName.setText(session.getName());

            String time = session.getTime() != null ? session.getTime() : "N/A";
            String type = session.getType() != null ? session.getType() : "General";
            tvTimeType.setText(String.format(Locale.getDefault(), "%s • %s", time, type));

            String speaker = session.getSpeaker() != null ? session.getSpeaker().trim() : "";
            String room = session.getRoom() != null ? session.getRoom().trim() : "";

            StringBuilder speakerRoomText = new StringBuilder();
            if (!speaker.isEmpty()) {
                speakerRoomText.append("Speaker: ").append(speaker);
            }
            if (!room.isEmpty()) {
                if (speakerRoomText.length() > 0) {
                    speakerRoomText.append(" | ");
                }
                speakerRoomText.append("Room: ").append(room);
            }

            if (speakerRoomText.length() > 0) {
                tvSpeakerRoom.setText(speakerRoomText.toString());
                tvSpeakerRoom.setVisibility(View.VISIBLE);
            } else {
                tvSpeakerRoom.setVisibility(View.GONE);
            }

            if (session.getDescription() != null && !session.getDescription().trim().isEmpty()) {
                tvDescription.setText(session.getDescription());
                tvDescription.setVisibility(View.VISIBLE);
            } else {
                tvDescription.setVisibility(View.GONE);
            }

            btnEdit.setOnClickListener(v -> {
                if (listener != null) {
                    listener.onEditSessionClick(session);
                }
            });

            btnDelete.setOnClickListener(v -> {
                if (listener != null) {
                    listener.onDeleteSessionClick(session);
                }
            });
        }
    }
}
