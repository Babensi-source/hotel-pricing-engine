# Hotel Pricing Engine

A Java refactoring project: the price calculation in a small hotel booking system, redesigned with the **Strategy pattern** so that each pricing rule is its own class.

![Java](https://img.shields.io/badge/Java-21-ED8B00?logo=openjdk&logoColor=white) ![Gradle](https://img.shields.io/badge/build-Gradle-02303A?logo=gradle&logoColor=white)

## The problem

`Hotel` managed rooms, bookings and notifications, and also worked out every price itself. Adding or changing a discount meant editing that large class.

## The solution

`Hotel` now hands the booking details to a `PricingEngine`, which applies a list of rules in order. A new rule is one new class, and `Hotel` stays unchanged.

```mermaid
classDiagram
    Hotel --> PricingEngine
    PricingEngine o-- PricingRule
    PricingEngine ..> PricingContext
    PricingRule <|.. SeasonalPricingRule
    PricingRule <|.. LengthOfStayRule
    PricingRule <|.. LoyaltyDiscountRule
    class PricingRule {
        <<interface>>
        +apply(price, context) double
    }
    class PricingEngine {
        +standard() PricingEngine
        +calculate(context) double
    }
```

| Order | Rule | Effect |
| --- | --- | --- |
| 1 | Season | June to August ×1.5, November to February ×0.8 |
| 2 | Length of stay | 7 to 13 nights −10%, 14 nights or more −15% |
| 3 | Loyalty | Silver −5%, Gold −10% |

The final price is rounded to two decimals. February 29 uses the regular price, as in the original system.

## Run it

Requires JDK 21 and Gradle.

```bash
gradle run        # demo with six booking scenarios
gradle smokeTest  # behaviour checks
```

The behaviour checks confirm that bookings, prices and refunds still work as expected after the refactoring.

## Project structure

```text
app/src/main/java/com/sleepyhollow/          booking system
app/src/main/java/com/sleepyhollow/pricing/  pricing engine and rules
verification/                                behaviour checks
```

## Background

Built for the course Object Oriented Analysis and Design at Linnaeus University. The booking system and behaviour checks were supplied as starter code. The work in this project is the design and implementation of the `pricing` package.
