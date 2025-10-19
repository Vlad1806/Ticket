package org.hillel.enums;

public enum Station {
    ODESSA("Odessa"),
    KIEV("Kiev"),
    LVOV("Lvov"),
    HARKOV("Harkov");

    private String station;

    Station(String station) {
        this.station = station;
    }

    public String getStation() {
        return station;
    }
}
