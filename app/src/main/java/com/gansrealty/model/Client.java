package com.gansrealty.model;

// Immutable data for one Client row.
public record Client(int clientId, String name, String homeNo, String cellNo, String email) {
    
}