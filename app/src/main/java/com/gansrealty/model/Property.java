package com.gansrealty.model;

public record Property(
        int propertyId,
        int ownerId,
        String street,
        String unit,
        String city,
        String state,
        String zip,
        String propertyType,
        String characteristics) {
}
