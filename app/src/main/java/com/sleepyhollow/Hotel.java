package com.sleepyhollow;

import com.sleepyhollow.pricing.PricingContext;
import com.sleepyhollow.pricing.PricingEngine;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

// Manages rooms, handles bookings, and coordinates notifications across staff departments.
public class Hotel {
    private String name;
    private List<Room> rooms;
    private List<Booking> bookings;
    private final PricingEngine pricingEngine;

    public Hotel(String name) {
        this.name = name;
        this.rooms = new ArrayList<>();
        this.bookings = new ArrayList<>();
        this.pricingEngine = PricingEngine.standard();
    }

    public String getName() {
        return name;
    }

    public void addRoom(Room room) {
        if (room == null) {
            throw new IllegalArgumentException("Room cannot be null");
        }
        for (Room existing : rooms) {
            if (existing.getNumber() == room.getNumber()) {
                throw new IllegalArgumentException("Duplicate room number: " + room.getNumber());
            }
        }
        rooms.add(room);
    }

    public List<Room> getRooms() {
        return rooms;
    }

    public List<Booking> getBookings() {
        return bookings;
    }

    // Validates inputs, checks room availability, prices the stay, and records the booking.
    public Booking createBooking(Guest guest, Room room, LocalDate checkIn, LocalDate checkOut) {
        if (guest == null || room == null || checkIn == null || checkOut == null) {
            throw new IllegalArgumentException("Booking details cannot be null");
        }
        if (!checkIn.isBefore(checkOut) || checkIn.isBefore(LocalDate.now())) {
            throw new IllegalArgumentException("Invalid dates");
        }
        boolean roomInInventory = false;
        for (Room existing : rooms) {
            if (existing == room) {
                roomInInventory = true;
                break;
            }
        }
        if (!roomInInventory) {
            throw new IllegalArgumentException("Room does not belong to this hotel");
        }

        if (!isRoomAvailable(room, checkIn, checkOut)) {
            throw new IllegalStateException("Room not available for these dates");
        }

        Booking booking = new Booking(guest, room, checkIn, checkOut);

        double price = calculatePrice(booking);
        booking.setTotalPrice(price);

        bookings.add(booking);
        guest.addBooking(booking);

        sendEmailToGuest(guest, "Booking created! ID: " + booking.getId());
        System.out.println("[FRONT DESK] New booking created: " + booking.getId());

        return booking;
    }

    // Only pending bookings can be confirmed; alerts staff to prepare for the guest.
    public void confirmBooking(Booking booking) {
        if (booking.getStatus().equals("PENDING")) {
            booking.setStatus("CONFIRMED");

            sendEmailToGuest(booking.getGuest(), "Booking confirmed! Total: $" + String.format(Locale.ROOT, "%.2f", booking.getTotalPrice()));
            notifyHousekeeping("Prepare room " + booking.getRoom().getNumber() + " for " + booking.getCheckInDate());
            notifyFrontDesk("Booking " + booking.getId() + " confirmed");
            notifyAccounting("Deposit received for booking " + booking.getId());

        } else if (booking.getStatus().equals("CANCELLED")) {
            throw new IllegalStateException("Cannot confirm a cancelled booking");
        } else if (booking.getStatus().equals("CONFIRMED")) {
            throw new IllegalStateException("Booking already confirmed");
        } else if (booking.getStatus().equals("CHECKED_IN")) {
            throw new IllegalStateException("Booking already checked in");
        } else if (booking.getStatus().equals("CHECKED_OUT")) {
            throw new IllegalStateException("Booking already completed");
        }
    }

    // Checks in a guest once confirmed and arrival day has been reached.
    public void checkIn(Booking booking) {
        if (booking.getStatus().equals("CONFIRMED")) {
            if (LocalDate.now().isBefore(booking.getCheckInDate())) {
                throw new IllegalStateException("Cannot check in before the reserved check-in date");
            }
            booking.setStatus("CHECKED_IN");

            sendEmailToGuest(booking.getGuest(), "Welcome to Sleepy Hollow Inn!");
            notifyHousekeeping("Room " + booking.getRoom().getNumber() + " occupied");
            notifyFrontDesk("Guest " + booking.getGuest().getName() + " checked in");
            notifyAccounting("Payment due for booking " + booking.getId());

        } else if (booking.getStatus().equals("PENDING")) {
            throw new IllegalStateException("Cannot check in - booking not confirmed");
        } else if (booking.getStatus().equals("CANCELLED")) {
            throw new IllegalStateException("Cannot check in - booking cancelled");
        } else if (booking.getStatus().equals("CHECKED_IN")) {
            throw new IllegalStateException("Already checked in");
        } else if (booking.getStatus().equals("CHECKED_OUT")) {
            throw new IllegalStateException("Booking already completed");
        }
    }

    // Completes the stay, alerts housekeeping to clean, and refreshes guest loyalty status.
    public void checkOut(Booking booking) {
        if (booking.getStatus().equals("CHECKED_IN")) {
            booking.setStatus("CHECKED_OUT");
            booking.getGuest().refreshLoyaltyLevel();

            sendEmailToGuest(booking.getGuest(), "Thank you for staying at Sleepy Hollow Inn!");
            notifyHousekeeping("Clean room " + booking.getRoom().getNumber());
            notifyFrontDesk("Guest " + booking.getGuest().getName() + " checked out");
            notifyAccounting("Final payment received for booking " + booking.getId());

        } else if (booking.getStatus().equals("PENDING")) {
            throw new IllegalStateException("Cannot check out - not checked in");
        } else if (booking.getStatus().equals("CONFIRMED")) {
            throw new IllegalStateException("Cannot check out - guest hasn't checked in");
        } else if (booking.getStatus().equals("CANCELLED")) {
            throw new IllegalStateException("Cannot check out - booking cancelled");
        } else if (booking.getStatus().equals("CHECKED_OUT")) {
            throw new IllegalStateException("Already checked out");
        }
    }

    // Cancels a booking and applies the room policy to figure out refund amounts.
    public double cancelBooking(Booking booking) {
        double refundAmount = 0.0;

        if (booking.getStatus().equals("PENDING")) {
            booking.setStatus("CANCELLED");
            refundAmount = 0.0;

            sendEmailToGuest(booking.getGuest(), "Booking cancelled. No charges.");
            notifyHousekeeping("Cancel preparation for room " + booking.getRoom().getNumber());
            notifyFrontDesk("Booking " + booking.getId() + " cancelled (was pending)");

        } else if (booking.getStatus().equals("CONFIRMED")) {
            long daysUntilCheckIn = ChronoUnit.DAYS.between(LocalDate.now(), booking.getCheckInDate());
            String policy = booking.getRoom().getCancellationPolicy();

            if (policy.equals("FLEXIBLE")) {
                if (daysUntilCheckIn >= 1) {
                    refundAmount = booking.getTotalPrice();
                } else {
                    refundAmount = 0.0;
                }
            } else if (policy.equals("MODERATE")) {
                if (daysUntilCheckIn >= 7) {
                    refundAmount = booking.getTotalPrice();
                } else if (daysUntilCheckIn >= 3) {
                    refundAmount = booking.getTotalPrice() * 0.5;
                } else {
                    refundAmount = 0.0;
                }
            } else if (policy.equals("STRICT")) {
                if (daysUntilCheckIn >= 14) {
                    refundAmount = booking.getTotalPrice() * 0.5;
                } else {
                    refundAmount = 0.0;
                }
            }

            // Round refunds to whole cents.
            refundAmount = BigDecimal.valueOf(refundAmount)
                    .setScale(2, RoundingMode.HALF_UP)
                    .doubleValue();
            booking.setStatus("CANCELLED");

            String displayedRefund = String.format(Locale.ROOT, "%.2f", refundAmount);
            sendEmailToGuest(booking.getGuest(), "Booking cancelled. Refund: $" + displayedRefund);
            notifyHousekeeping("Cancel preparation for room " + booking.getRoom().getNumber());
            notifyFrontDesk("Booking " + booking.getId() + " cancelled");
            notifyAccounting("Process refund: $" + displayedRefund + " for booking " + booking.getId());

        } else if (booking.getStatus().equals("CHECKED_IN")) {
            throw new IllegalStateException("Cannot cancel - guest is currently checked in");
        } else if (booking.getStatus().equals("CHECKED_OUT")) {
            throw new IllegalStateException("Cannot cancel - booking already completed");
        } else if (booking.getStatus().equals("CANCELLED")) {
            throw new IllegalStateException("Booking already cancelled");
        }

        return refundAmount;
    }

    // Delegates calculation directly to our configured pricing rules.
    public double calculatePrice(Booking booking) {
        return pricingEngine.calculate(PricingContext.from(booking));
    }

    // Checks if the dates clash with an existing non-cancelled booking for this room.
    public boolean isRoomAvailable(Room room, LocalDate checkIn, LocalDate checkOut) {
        for (Booking booking : bookings) {
            if (booking.getRoom().getNumber() == room.getNumber()) {
                if (booking.getStatus().equals("CANCELLED")) {
                    continue;
                }

                // Checkout is exclusive: another stay can safely start on checkout day.
                boolean overlap = checkIn.isBefore(booking.getCheckOutDate()) &&
                                  checkOut.isAfter(booking.getCheckInDate());

                if (overlap) {
                    return false;
                }
            }
        }
        return true;
    }

    private void sendEmailToGuest(Guest guest, String message) {
        System.out.println("[EMAIL] To: " + guest.getEmail() + " - " + message);
    }

    private void notifyHousekeeping(String message) {
        System.out.println("[HOUSEKEEPING] " + message);
    }

    private void notifyFrontDesk(String message) {
        System.out.println("[FRONT DESK] " + message);
    }

    private void notifyAccounting(String message) {
        System.out.println("[ACCOUNTING] " + message);
    }

    public List<Booking> getBookingsForGuest(Guest guest) {
        List<Booking> guestBookings = new ArrayList<>();
        for (Booking booking : bookings) {
            if (booking.getGuest().equals(guest)) {
                guestBookings.add(booking);
            }
        }
        return guestBookings;
    }

    public List<Booking> getActiveBookings() {
        List<Booking> active = new ArrayList<>();
        for (Booking booking : bookings) {
            if (!booking.getStatus().equals("CANCELLED") &&
                !booking.getStatus().equals("CHECKED_OUT")) {
                active.add(booking);
            }
        }
        return active;
    }
}
