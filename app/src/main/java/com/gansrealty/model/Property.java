package com.gansrealty.model;

// One property row; OwnerID identifies the client who currently owns it.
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
