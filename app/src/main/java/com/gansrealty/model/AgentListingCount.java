package com.gansrealty.model;

// One row from the grouped report; agents with no listings are included too.
public record AgentListingCount(int agentId, String agentName, long listingCount) {
}
