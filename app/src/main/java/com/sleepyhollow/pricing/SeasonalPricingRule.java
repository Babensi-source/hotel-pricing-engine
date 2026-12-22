package com.sleepyhollow.pricing;

import java.time.LocalDate;

// Adjusts the price based on the month of the guest's arrival.
public class SeasonalPricingRule implements PricingRule {
    @Override
    public double apply(double price, PricingContext context) {
        LocalDate checkIn = context.getCheckIn();
        int month = checkIn.getMonthValue();

        // Summer is busier, so the regular price is increased.
        if (month >= 6 && month <= 8) {
            return price * 1.5;
        }

        // February 29 stays at the regular price, matching the original pricing behavior.
        if (month >= 11 || month == 1 || (month == 2 && checkIn.getDayOfMonth() <= 28)) {
            return price * 0.80;
        }

        return price;
    }
}
