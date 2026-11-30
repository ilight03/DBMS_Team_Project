package com.gansrealty.model;

import java.math.BigDecimal;

// Read-only result of joining a listing with its property address and agent.
public record ListingReport(
        int listingId,
        String propertyAddress,
        String agentName,
        BigDecimal askingPrice,
        String listingStatus) {
}
