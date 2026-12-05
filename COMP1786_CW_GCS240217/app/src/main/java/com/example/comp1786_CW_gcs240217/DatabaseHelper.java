package com.example.comp1786_CW_gcs240217;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import com.example.comp1786_CW_gcs240217.Packages.Event;
import com.example.comp1786_CW_gcs240217.Packages.Session;

import java.util.ArrayList;
import java.util.List;

public class DatabaseHelper extends SQLiteOpenHelper {

    private static final String DATABASE_NAME = "event_manager.db";
    private static final int DATABASE_VERSION = 3;

    // Events table
    public static final String TABLE_EVENTS = "events";
    public static final String COLUMN_ID = "id";
    public static final String COLUMN_NAME = "name";
    public static final String COLUMN_DESCRIPTION = "description";
    public static final String COLUMN_DATE = "date";
    public static final String COLUMN_LOCATION = "location";
    public static final String COLUMN_ORGANISER = "organiser";
    public static final String COLUMN_TYPE = "type";
    public static final String COLUMN_STATUS = "status";
    public static final String COLUMN_CONTACT_EMAIL = "contact_email";
    public static final String COLUMN_CONTACT_PHONE = "contact_phone";

    // Sessions table
    public static final String TABLE_SESSIONS = "sessions";
    public static final String COLUMN_SESSION_ID = "id";
    public static final String COLUMN_SESSION_EVENT_ID = "event_id";
    public static final String COLUMN_SESSION_NAME = "name";
    public static final String COLUMN_SESSION_TIME = "time";
    public static final String COLUMN_SESSION_SPEAKER = "speaker";
    public static final String COLUMN_SESSION_ROOM = "room";
    public static final String COLUMN_SESSION_TYPE = "type";
    public static final String COLUMN_SESSION_DESCRIPTION = "description";

    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onOpen(SQLiteDatabase db) {
        super.onOpen(db);
        if (!db.isReadOnly()) {
            db.execSQL("PRAGMA foreign_keys=ON;");
        }
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        String createEventsTable = "CREATE TABLE " + TABLE_EVENTS + " (" +
                COLUMN_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                COLUMN_NAME + " TEXT, " +
                COLUMN_DESCRIPTION + " TEXT, " +
                COLUMN_DATE + " TEXT, " +
                COLUMN_LOCATION + " TEXT, " +
                COLUMN_ORGANISER + " TEXT, " +
                COLUMN_TYPE + " TEXT, " +
                COLUMN_STATUS + " TEXT, " +
                COLUMN_CONTACT_EMAIL + " TEXT, " +
                COLUMN_CONTACT_PHONE + " TEXT" +
                ")";
        db.execSQL(createEventsTable);

        String createSessionsTable = "CREATE TABLE " + TABLE_SESSIONS + " (" +
                COLUMN_SESSION_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                COLUMN_SESSION_EVENT_ID + " INTEGER NOT NULL, " +
                COLUMN_SESSION_NAME + " TEXT NOT NULL, " +
                COLUMN_SESSION_TIME + " TEXT NOT NULL, " +
                COLUMN_SESSION_SPEAKER + " TEXT, " +
                COLUMN_SESSION_ROOM + " TEXT, " +
                COLUMN_SESSION_TYPE + " TEXT, " +
                COLUMN_SESSION_DESCRIPTION + " TEXT, " +
                "FOREIGN KEY(" + COLUMN_SESSION_EVENT_ID + ") REFERENCES " + TABLE_EVENTS + "(" + COLUMN_ID + ") ON DELETE CASCADE" +
                ")";
        db.execSQL(createSessionsTable);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        if (oldVersion < 2) {
            db.execSQL("ALTER TABLE " + TABLE_EVENTS + " ADD COLUMN " + COLUMN_CONTACT_EMAIL + " TEXT");
            db.execSQL("ALTER TABLE " + TABLE_EVENTS + " ADD COLUMN " + COLUMN_CONTACT_PHONE + " TEXT");
        }
        if (oldVersion < 3) {
            String createSessionsTable = "CREATE TABLE " + TABLE_SESSIONS + " (" +
                    COLUMN_SESSION_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                    COLUMN_SESSION_EVENT_ID + " INTEGER NOT NULL, " +
                    COLUMN_SESSION_NAME + " TEXT NOT NULL, " +
                    COLUMN_SESSION_TIME + " TEXT NOT NULL, " +
                    COLUMN_SESSION_SPEAKER + " TEXT, " +
                    COLUMN_SESSION_ROOM + " TEXT, " +
                    COLUMN_SESSION_TYPE + " TEXT, " +
                    COLUMN_SESSION_DESCRIPTION + " TEXT, " +
                    "FOREIGN KEY(" + COLUMN_SESSION_EVENT_ID + ") REFERENCES " + TABLE_EVENTS + "(" + COLUMN_ID + ") ON DELETE CASCADE" +
                    ")";
            db.execSQL(createSessionsTable);
        }
    }

    // Insert Event into Database
    public long insertEvent(Event event) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_NAME, event.getName());
        values.put(COLUMN_DESCRIPTION, event.getDescription());
        values.put(COLUMN_DATE, event.getDate());
        values.put(COLUMN_LOCATION, event.getLocation());
        values.put(COLUMN_ORGANISER, event.getOrganiser());
        values.put(COLUMN_TYPE, event.getType());
        values.put(COLUMN_STATUS, event.getStatus() != null ? event.getStatus() : "Upcoming");
        values.put(COLUMN_CONTACT_EMAIL, event.getContactEmail());
        values.put(COLUMN_CONTACT_PHONE, event.getContactPhone());

        long id = db.insert(TABLE_EVENTS, null, values);
        db.close();
        return id;
    }

    // Retrieve All Events from Database
    public List<Event> getAllEvents() {
        List<Event> eventList = new ArrayList<>();
        String selectQuery = "SELECT * FROM " + TABLE_EVENTS + " ORDER BY " + COLUMN_ID + " DESC";
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery(selectQuery, null);

        if (cursor.moveToFirst()) {
            do {
                long id = cursor.getLong(cursor.getColumnIndexOrThrow(COLUMN_ID));
                String name = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_NAME));
                String description = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_DESCRIPTION));
                String date = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_DATE));
                String location = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_LOCATION));
                String organiser = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_ORGANISER));
                String type = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_TYPE));
                String status = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_STATUS));

                int emailIdx = cursor.getColumnIndex(COLUMN_CONTACT_EMAIL);
                String email = emailIdx != -1 ? cursor.getString(emailIdx) : "";

                int phoneIdx = cursor.getColumnIndex(COLUMN_CONTACT_PHONE);
                String phone = phoneIdx != -1 ? cursor.getString(phoneIdx) : "";

                Event event = new Event(id, name, description, date, location, organiser, type, status, email, phone);
                eventList.add(event);
            } while (cursor.moveToNext());
        }

        cursor.close();
        db.close();
        return eventList;
    }

    // Update an existing Event
    public int updateEvent(Event event) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_NAME, event.getName());
        values.put(COLUMN_DESCRIPTION, event.getDescription());
        values.put(COLUMN_DATE, event.getDate());
        values.put(COLUMN_LOCATION, event.getLocation());
        values.put(COLUMN_ORGANISER, event.getOrganiser());
        values.put(COLUMN_TYPE, event.getType());
        values.put(COLUMN_STATUS, event.getStatus() != null ? event.getStatus() : "Upcoming");
        values.put(COLUMN_CONTACT_EMAIL, event.getContactEmail());
        values.put(COLUMN_CONTACT_PHONE, event.getContactPhone());

        int rowsAffected = db.update(TABLE_EVENTS, values, COLUMN_ID + " = ?", new String[]{String.valueOf(event.getId())});
        db.close();
        return rowsAffected;
    }

    // Delete an Event by ID (also deletes linked sessions via CASCADE and explicit delete)
    public void deleteEvent(long eventId) {
        SQLiteDatabase db = this.getWritableDatabase();
        db.delete(TABLE_SESSIONS, COLUMN_SESSION_EVENT_ID + " = ?", new String[]{String.valueOf(eventId)});
        db.delete(TABLE_EVENTS, COLUMN_ID + " = ?", new String[]{String.valueOf(eventId)});
        db.close();
    }

    // Check if an event with the same name and date already exists
    public boolean isDuplicateEvent(String name, String date, long excludeId) {
        SQLiteDatabase db = this.getReadableDatabase();
        String query = "SELECT COUNT(*) FROM " + TABLE_EVENTS + " WHERE LOWER(" + COLUMN_NAME + ") = LOWER(?) AND " + COLUMN_DATE + " = ? AND " + COLUMN_ID + " != ?";
        Cursor cursor = db.rawQuery(query, new String[]{name.trim(), date.trim(), String.valueOf(excludeId)});
        boolean exists = false;
        if (cursor.moveToFirst()) {
            exists = cursor.getInt(0) > 0;
        }
        cursor.close();
        db.close();
        return exists;
    }

    // ==========================================
    // SESSION CRUD OPERATIONS
    // ==========================================

    // Insert Session
    public long insertSession(Session session) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_SESSION_EVENT_ID, session.getEventId());
        values.put(COLUMN_SESSION_NAME, session.getName());
        values.put(COLUMN_SESSION_TIME, session.getTime());
        values.put(COLUMN_SESSION_SPEAKER, session.getSpeaker());
        values.put(COLUMN_SESSION_ROOM, session.getRoom());
        values.put(COLUMN_SESSION_TYPE, session.getType());
        values.put(COLUMN_SESSION_DESCRIPTION, session.getDescription());

        long id = db.insert(TABLE_SESSIONS, null, values);
        db.close();
        return id;
    }

    // Update Session
    public int updateSession(Session session) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_SESSION_NAME, session.getName());
        values.put(COLUMN_SESSION_TIME, session.getTime());
        values.put(COLUMN_SESSION_SPEAKER, session.getSpeaker());
        values.put(COLUMN_SESSION_ROOM, session.getRoom());
        values.put(COLUMN_SESSION_TYPE, session.getType());
        values.put(COLUMN_SESSION_DESCRIPTION, session.getDescription());

        int rowsAffected = db.update(TABLE_SESSIONS, values, COLUMN_SESSION_ID + " = ?", new String[]{String.valueOf(session.getId())});
        db.close();
        return rowsAffected;
    }

    // Delete Session
    public void deleteSession(long sessionId) {
        SQLiteDatabase db = this.getWritableDatabase();
        db.delete(TABLE_SESSIONS, COLUMN_SESSION_ID + " = ?", new String[]{String.valueOf(sessionId)});
        db.close();
    }

    // Get All Sessions for a specific Event
    public List<Session> getSessionsForEvent(long eventId) {
        List<Session> sessionList = new ArrayList<>();
        String selectQuery = "SELECT * FROM " + TABLE_SESSIONS + " WHERE " + COLUMN_SESSION_EVENT_ID + " = ? ORDER BY " + COLUMN_SESSION_ID + " ASC";
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery(selectQuery, new String[]{String.valueOf(eventId)});

        if (cursor.moveToFirst()) {
            do {
                long id = cursor.getLong(cursor.getColumnIndexOrThrow(COLUMN_SESSION_ID));
                long evId = cursor.getLong(cursor.getColumnIndexOrThrow(COLUMN_SESSION_EVENT_ID));
                String name = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_SESSION_NAME));
                String time = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_SESSION_TIME));
                String speaker = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_SESSION_SPEAKER));
                String room = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_SESSION_ROOM));
                String type = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_SESSION_TYPE));
                String description = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_SESSION_DESCRIPTION));

                Session session = new Session(id, evId, name, time, speaker, room, type, description);
                sessionList.add(session);
            } while (cursor.moveToNext());
        }

        cursor.close();
        db.close();
        return sessionList;
    }

    // Get Total Sessions Count for a specific Event
    public int getSessionsCountForEvent(long eventId) {
        SQLiteDatabase db = this.getReadableDatabase();
        String query = "SELECT COUNT(*) FROM " + TABLE_SESSIONS + " WHERE " + COLUMN_SESSION_EVENT_ID + " = ?";
        Cursor cursor = db.rawQuery(query, new String[]{String.valueOf(eventId)});
        int count = 0;
        if (cursor.moveToFirst()) {
            count = cursor.getInt(0);
        }
        cursor.close();
        db.close();
        return count;
    }

    // ==========================================
    // SEARCH & ADVANCED SEARCH OPERATIONS
    // ==========================================

    // Search Events by Name or Description
    public List<Event> searchEvents(String keyword) {
        if (keyword == null || keyword.trim().isEmpty()) {
            return getAllEvents();
        }
        List<Event> eventList = new ArrayList<>();
        String query = "SELECT * FROM " + TABLE_EVENTS +
                " WHERE " + COLUMN_NAME + " LIKE ? OR " + COLUMN_DESCRIPTION + " LIKE ?" +
                " ORDER BY " + COLUMN_ID + " DESC";
        String wildCard = "%" + keyword.trim() + "%";
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery(query, new String[]{wildCard, wildCard});

        if (cursor.moveToFirst()) {
            do {
                long id = cursor.getLong(cursor.getColumnIndexOrThrow(COLUMN_ID));
                String name = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_NAME));
                String description = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_DESCRIPTION));
                String date = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_DATE));
                String location = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_LOCATION));
                String organiser = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_ORGANISER));
                String type = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_TYPE));
                String status = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_STATUS));

                int emailIdx = cursor.getColumnIndex(COLUMN_CONTACT_EMAIL);
                String email = emailIdx != -1 ? cursor.getString(emailIdx) : "";

                int phoneIdx = cursor.getColumnIndex(COLUMN_CONTACT_PHONE);
                String phone = phoneIdx != -1 ? cursor.getString(phoneIdx) : "";

                Event event = new Event(id, name, description, date, location, organiser, type, status, email, phone);
                eventList.add(event);
            } while (cursor.moveToNext());
        }

        cursor.close();
        db.close();
        return eventList;
    }

    // Advanced Search Events by Keyword (Name/Description), Date, and Organiser
    public List<Event> searchEventsAdvanced(String keyword, String dateFilter, String organiserFilter) {
        List<Event> eventList = new ArrayList<>();
        StringBuilder queryBuilder = new StringBuilder("SELECT * FROM " + TABLE_EVENTS + " WHERE 1=1");
        List<String> argsList = new ArrayList<>();

        if (keyword != null && !keyword.trim().isEmpty()) {
            queryBuilder.append(" AND (").append(COLUMN_NAME).append(" LIKE ? OR ").append(COLUMN_DESCRIPTION).append(" LIKE ?)");
            String wildCard = "%" + keyword.trim() + "%";
            argsList.add(wildCard);
            argsList.add(wildCard);
        }

        if (dateFilter != null && !dateFilter.trim().isEmpty()) {
            queryBuilder.append(" AND ").append(COLUMN_DATE).append(" = ?");
            argsList.add(dateFilter.trim());
        }

        if (organiserFilter != null && !organiserFilter.trim().isEmpty()) {
            queryBuilder.append(" AND ").append(COLUMN_ORGANISER).append(" LIKE ?");
            argsList.add("%" + organiserFilter.trim() + "%");
        }

        queryBuilder.append(" ORDER BY ").append(COLUMN_ID).append(" DESC");

        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery(queryBuilder.toString(), argsList.toArray(new String[0]));

        if (cursor.moveToFirst()) {
            do {
                long id = cursor.getLong(cursor.getColumnIndexOrThrow(COLUMN_ID));
                String name = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_NAME));
                String description = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_DESCRIPTION));
                String date = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_DATE));
                String location = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_LOCATION));
                String organiser = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_ORGANISER));
                String type = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_TYPE));
                String status = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_STATUS));

                int emailIdx = cursor.getColumnIndex(COLUMN_CONTACT_EMAIL);
                String email = emailIdx != -1 ? cursor.getString(emailIdx) : "";

                int phoneIdx = cursor.getColumnIndex(COLUMN_CONTACT_PHONE);
                String phone = phoneIdx != -1 ? cursor.getString(phoneIdx) : "";

                Event event = new Event(id, name, description, date, location, organiser, type, status, email, phone);
                eventList.add(event);
            } while (cursor.moveToNext());
        }

        cursor.close();
        db.close();
        return eventList;
    }

    // Search Sessions for a specific Event by Name or Description
    public List<Session> searchSessionsForEvent(long eventId, String keyword) {
        if (keyword == null || keyword.trim().isEmpty()) {
            return getSessionsForEvent(eventId);
        }
        List<Session> sessionList = new ArrayList<>();
        String query = "SELECT * FROM " + TABLE_SESSIONS +
                " WHERE " + COLUMN_SESSION_EVENT_ID + " = ? AND (" +
                COLUMN_SESSION_NAME + " LIKE ? OR " + COLUMN_SESSION_DESCRIPTION + " LIKE ?)" +
                " ORDER BY " + COLUMN_SESSION_ID + " ASC";
        String wildCard = "%" + keyword.trim() + "%";
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery(query, new String[]{String.valueOf(eventId), wildCard, wildCard});

        if (cursor.moveToFirst()) {
            do {
                long id = cursor.getLong(cursor.getColumnIndexOrThrow(COLUMN_SESSION_ID));
                long evId = cursor.getLong(cursor.getColumnIndexOrThrow(COLUMN_SESSION_EVENT_ID));
                String name = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_SESSION_NAME));
                String time = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_SESSION_TIME));
                String speaker = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_SESSION_SPEAKER));
                String room = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_SESSION_ROOM));
                String type = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_SESSION_TYPE));
                String description = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_SESSION_DESCRIPTION));

                Session session = new Session(id, evId, name, time, speaker, room, type, description);
                sessionList.add(session);
            } while (cursor.moveToNext());
        }

        cursor.close();
        db.close();
        return sessionList;
    }
}
