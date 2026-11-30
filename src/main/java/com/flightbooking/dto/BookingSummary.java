package com.flightbooking.dto;

import java.math.BigDecimal;

public record BookingSummary(int totalBookings, long confirmedBookings, BigDecimal totalSpent) {
}
