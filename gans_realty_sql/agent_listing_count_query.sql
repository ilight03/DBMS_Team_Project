USE gans_realty;

SELECT a.AgentID, a.Name,
       COUNT(l.ListingID) AS ListingCount
FROM Agent a
LEFT JOIN Listing l ON a.AgentID = l.AgentID
GROUP BY a.AgentID, a.Name
ORDER BY a.AgentID;