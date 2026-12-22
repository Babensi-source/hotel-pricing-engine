package com.sleepyhollow.pricing;

// Gives a discount when a guest stays for a longer period.
public class LengthOfStayRule implements PricingRule {
    @Override
    public double apply(double price, PricingContext context) {
        int nights = context.getNights();

        // The longer-stay discount takes priority for stays of 14 nights or more.
        if (nights >= 14) {
            return price * 0.85;
        }
        if (nights >= 7) {
            return price * 0.90;
        }

        return price;
    }
}
