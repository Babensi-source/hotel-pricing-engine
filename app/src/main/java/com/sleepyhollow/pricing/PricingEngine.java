package com.sleepyhollow.pricing;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;

// Runs the pricing rules in order and returns the final booking price.
public class PricingEngine {
    private final List<PricingRule> rules;

    public PricingEngine(List<PricingRule> rules) {
        // Keep the rule list fixed so it can't be changed after setup.
        this.rules = List.copyOf(rules);
    }

    // Sets up the standard rules used by the hotel.
    public static PricingEngine standard() {
        return new PricingEngine(List.of(
                new SeasonalPricingRule(),
                new LengthOfStayRule(),
                new LoyaltyDiscountRule()));
    }

    public double calculate(PricingContext context) {
        // Start with the room's base price for every night.
        double price = context.getNightlyBasePrice() * context.getNights();

        // Each rule adjusts the result from the previous one.
        for (PricingRule rule : rules) {
            price = rule.apply(price, context);
        }

        // Round the final total to cents.
        return BigDecimal.valueOf(price)
                .setScale(2, RoundingMode.HALF_UP)
                .doubleValue();
    }
}
