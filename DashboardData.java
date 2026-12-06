package com.healthcare.model;

import java.util.ArrayList;
import java.util.List;

/** Everything the Overview page shows. */
public class DashboardData {
    /** One statistics card. */
    public static class Stat {
        private final String title;
        private final int value;
        private final String note;

        public Stat(String title, int value, String note) {
            this.title = title;
            this.value = value;
            this.note = note;
        }

        public String getTitle() { return title; }
        public int getValue() { return value; }
        public String getNote() { return note; }
    }

    private final List<Stat> stats = new ArrayList<>();
    private final List<Appointment> recent = new ArrayList<>();
    private final List<Appointment> today = new ArrayList<>();

    public List<Stat> getStats() { return stats; }
    public List<Appointment> getRecent() { return recent; }
    public List<Appointment> getToday() { return today; }
}
