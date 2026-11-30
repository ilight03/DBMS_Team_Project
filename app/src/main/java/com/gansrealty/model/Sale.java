package com.gansrealty.model;

import java.math.BigDecimal;
import java.time.LocalDate;

public record Sale(
        int saleId,
        int listingId,
        int buyerId,
        int sellerId,
        int agentId,
        BigDecimal finalSalePrice,
        LocalDate saleDate) {
}
