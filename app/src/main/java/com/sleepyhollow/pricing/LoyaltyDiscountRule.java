package com.sleepyhollow.pricing;

// Applies a discount based on the guest's loyalty level.
public class LoyaltyDiscountRule implements PricingRule {
    @Override
    public double apply(double price, PricingContext context) {
        switch (context.getLoyaltyLevel()) {
            case "GOLD":
                return price * 0.90;
            case "SILVER":
                return price * 0.95;
            default:
                // Guests without one of these levels pay the current price.
                return price;
        }
    }
}
