package com.example.libertytogether.models;

import java.util.List;

public class Event {

    public String event_id;
    public String title;
    public String description;
    public String category;

    public PartnerOrganization partner_organization;
    public DateTime datetime;
    public Location location;

    public int capacity;
    public boolean is_free;
    public List<String> accessibility;

    // Empty constructor required by Firebase
    public Event() {
    }

    public static class PartnerOrganization {

        public String partner_id;
        public String name;
        public String contact_email;

        public PartnerOrganization() {
        }
    }

    public static class DateTime {

        public String start;
        public String end;
        public String recurrence;

        public DateTime() {
        }
    }

    public static class Location {

        public String venue_name;
        public String address;
        public String eircode;
        public String area;

        public Coordinates coordinates;

        public Location() {
        }
    }

    public static class Coordinates {

        public double lat;
        public double lng;

        public Coordinates() {
        }
    }
}