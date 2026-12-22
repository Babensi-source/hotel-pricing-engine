package com.sleepyhollow.pricing;

// A pricing adjustment that can be applied to a booking total.
public interface PricingRule {
    double apply(double price, PricingContext context);
}
