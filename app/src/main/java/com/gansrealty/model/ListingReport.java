package com.gansrealty.model;

import java.math.BigDecimal;

public record ListingReport(
        int listingId,
        String propertyAddress,
        String agentName,
        BigDecimal askingPrice,
        String listingStatus) {
}
