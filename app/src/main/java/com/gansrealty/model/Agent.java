package com.gansrealty.model;

// Immutable data for one Agent row.
public record Agent(int agentId, String name, String phoneNo, String email) {
}
