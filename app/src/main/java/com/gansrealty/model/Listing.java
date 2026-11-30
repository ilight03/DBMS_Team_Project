package com.gansrealty.model;

import java.math.BigDecimal;
import java.time.LocalDate;

public record Listing(
        int listingId,
        int propertyId,
        int agentId,
        BigDecimal askingPrice,
        LocalDate listingDate,
        String listingStatus) {
}
