package com.sleepyhollow;

import java.util.ArrayList;
import java.util.List;

// Holds a guest's contact details, booking history, and current loyalty tier.
public class Guest {
    private static int nextId = 1;

    private int id;
    private String name;
    private String email;
    private String phone;
    private List<Booking> bookingHistory;
    private String loyaltyLevel; // REGULAR, SILVER, GOLD

    public Guest(String name, String email, String phone) {
        this.id = nextId++;
        this.name = name;
        this.email = email;
        this.phone = phone;
        this.bookingHistory = new ArrayList<>();
        this.loyaltyLevel = "REGULAR";
    }

    public int getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public List<Booking> getBookingHistory() {
        return bookingHistory;
    }

    // Save the booking and recalculate the loyalty status immediately.
    public void addBooking(Booking booking) {
        this.bookingHistory.add(booking);
        refreshLoyaltyLevel();
    }

    public String getLoyaltyLevel() {
        return loyaltyLevel;
    }

    // Loyalty is based strictly on completed stays (CHECKED_OUT), not pending or active ones.
    void refreshLoyaltyLevel() {
        int completedBookings = 0;
        for (Booking b : bookingHistory) {
            if (b.getStatus().equals("CHECKED_OUT")) {
                completedBookings++;
            }
        }

        if (completedBookings >= 6) {
            loyaltyLevel = "GOLD";
        } else if (completedBookings >= 3) {
            loyaltyLevel = "SILVER";
        } else {
            loyaltyLevel = "REGULAR";
        }
    }

    @Override
    public String toString() {
        return "Guest{" +
                "id=" + id +
                ", name='" + name + '\'' +
                ", email='" + email + '\'' +
                ", loyaltyLevel='" + loyaltyLevel + '\'' +
                ", totalBookings=" + bookingHistory.size() +
                '}';
    }
}
