USE gans_realty;

SELECT l.ListingID, p.Street, p.Unit, p.City,
       a.Name AS AgentName, l.AskingPrice, l.ListingStatus
FROM Listing l
JOIN Property p ON l.PropertyID = p.PropertyID
JOIN Agent a ON l.AgentID = a.AgentID
ORDER BY l.ListingID;