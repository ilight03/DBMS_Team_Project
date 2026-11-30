package com.gansrealty.model;

import java.math.BigDecimal;
import java.time.LocalDate;

// One listing row; MySQL calculates ActiveProperty, so it is not stored here.
public record Listing(
        int listingId,
        int propertyId,
        int agentId,
        BigDecimal askingPrice,
        LocalDate listingDate,
        String listingStatus) {
}
