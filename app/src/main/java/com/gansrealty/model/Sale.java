package com.gansrealty.model;

import java.math.BigDecimal;
import java.time.LocalDate;

// One sale row; inserting it also triggers updates to the listing and property.
public record Sale(
        int saleId,
        int listingId,
        int buyerId,
        int sellerId,
        int agentId,
        BigDecimal finalSalePrice,
        LocalDate saleDate) {
}
