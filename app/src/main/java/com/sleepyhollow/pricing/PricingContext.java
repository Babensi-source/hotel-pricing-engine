package com.sleepyhollow.pricing;

import com.sleepyhollow.Booking;
import java.time.LocalDate;

// Holds the booking details the pricing rules need, without passing the whole Booking around.
public class PricingContext {
    private final double nightlyBasePrice;
    private final int nights;
    private final LocalDate checkIn;
    private final LocalDate bookingDate;
    private final String loyaltyLevel;

    public PricingContext(double nightlyBasePrice, int nights, LocalDate checkIn,
                    LocalDate bookingDate, String loyaltyLevel) {
        this.nightlyBasePrice = nightlyBasePrice;
        this.nights = nights;
        this.checkIn = checkIn;
        this.bookingDate = bookingDate;
        this.loyaltyLevel = loyaltyLevel;
    }

    // Builds the pricing details from an existing booking.
    public static PricingContext from(Booking booking) {
        return new PricingContext(
                booking.getRoom().getBasePrice(),
                booking.getNumberOfNights(),
                booking.getCheckInDate(),
                booking.getCreatedDate(),
                booking.getGuest().getLoyaltyLevel());
    }

    public double getNightlyBasePrice() { return nightlyBasePrice; }
    public int getNights() { return nights; }
    public LocalDate getCheckIn() { return checkIn; }
    public LocalDate getBookingDate() { return bookingDate; }
    public String getLoyaltyLevel() { return loyaltyLevel; }
}
