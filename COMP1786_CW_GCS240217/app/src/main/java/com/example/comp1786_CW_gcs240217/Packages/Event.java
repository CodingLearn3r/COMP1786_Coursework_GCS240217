package com.example.comp1786_CW_gcs240217.Packages;

import java.io.Serializable;

public class Event implements Serializable {
    private long id; //Same datatype as in SQL lite
    private String name;
    private String description;
    private String date;
    private String location;
    private String organiser;
    private String Type;
    private String status;
    private String contactEmail;
    private String contactPhone;

    // Empty constructor
    public Event() {
    }                   //Needed for JSON deserializers or Firebase SDKs initialize objects


    // Parameterized constructor without ID (full)
    public Event(String name, String description, String date, String location, String organiser, String type, String status, String contactEmail, String contactPhone) {
        this.name = name;
        this.description = description;
        this.date = date;
        this.location = location;
        this.organiser = organiser;
        this.Type = type;
        this.status = status;
        this.contactEmail = contactEmail;
        this.contactPhone = contactPhone;
    }

    // Parameterized constructor with ID (full)
    public Event(long id, String name, String description, String date, String location, String organiser, String type, String status, String contactEmail, String contactPhone) {
        this.id = id;
        this.name = name;
        this.description = description;
        this.date = date;
        this.location = location;
        this.organiser = organiser;
        this.Type = type;
        this.status = status;
        this.contactEmail = contactEmail;
        this.contactPhone = contactPhone;
    }

    // Getters and Setters
    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getDate() {
        return date;
    }

    public void setDate(String date) {
        this.date = date;
    }

    public String getLocation() {
        return location;
    }

    public void setLocation(String location) {
        this.location = location;
    }

    public String getOrganiser() {
        return organiser;
    }

    public void setOrganiser(String organiser) {
        this.organiser = organiser;
    }

    public String getType() {
        return Type;
    }

    public void setType(String type) {
        Type = type;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getContactEmail() {
        return contactEmail;
    }

    public void setContactEmail(String contactEmail) {
        this.contactEmail = contactEmail;
    }

    public String getContactPhone() {
        return contactPhone;
    }

    public void setContactPhone(String contactPhone) {
        this.contactPhone = contactPhone;
    }




    //For testers
    // Parameterized constructor without ID, email, phone (legacy/convenience)
    public Event(String name, String description, String date, String location, String organiser, String type, String status) {
        this(name, description, date, location, organiser, type, status, "", "");
    }

    // Parameterized constructor with ID, No Email and Phone (legacy/convenience)
    public Event(long id, String name, String description, String date, String location, String organiser, String type, String status) {
        this(id, name, description, date, location, organiser, type, status, "", "");
    }
}


