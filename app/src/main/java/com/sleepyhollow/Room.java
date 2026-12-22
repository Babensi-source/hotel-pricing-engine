package com.sleepyhollow;

import java.util.Locale;

public class Room {
    private int number;
    private String type; // SINGLE, DOUBLE, SUITE
    private int capacity;
    private double basePrice;
    private String cancellationPolicy; // FLEXIBLE, MODERATE, STRICT

    public Room(int number, String type) {
        this.number = number;
        this.type = type;

        // Initialize based on type
        if (type.equals("SINGLE")) {
            this.capacity = 1;
            this.basePrice = 80.0;
            this.cancellationPolicy = "FLEXIBLE";
        } else if (type.equals("DOUBLE")) {
            this.capacity = 2;
            this.basePrice = 120.0;
            this.cancellationPolicy = "MODERATE";
        } else if (type.equals("SUITE")) {
            this.capacity = 4;
            this.basePrice = 200.0;
            this.cancellationPolicy = "STRICT";
        } else {
            throw new IllegalArgumentException("Unknown room type: " + type);
        }
    }

    public int getNumber() {
        return number;
    }

    public String getType() {
        return type;
    }

    public int getCapacity() {
        return capacity;
    }

    public double getBasePrice() {
        return basePrice;
    }

    public String getCancellationPolicy() {
        return cancellationPolicy;
    }

    @Override
    public String toString() {
        return "Room{" +
                "number=" + number +
                ", type='" + type + '\'' +
                ", capacity=" + capacity +
                ", basePrice=$" + String.format(Locale.ROOT, "%.2f", basePrice) +
                '}';
    }
}
