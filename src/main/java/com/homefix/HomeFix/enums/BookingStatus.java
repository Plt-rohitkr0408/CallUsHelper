package com.homefix.HomeFix.enums;

public enum BookingStatus {
    PENDING,        // Booking created, awaiting provider assignment
    CONFIRMED,      // Confirmed by system/admin or provider assigned
    IN_PROGRESS,    // Service provider has arrived and started work
    COMPLETED,      // Service successfully finished
    CANCELLED
}
