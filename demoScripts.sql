USE gans_realty;

-- Listing Report (Presentation)


SELECT l.ListingID, p.Street, p.Unit, p.City,
       a.Name AS AgentName, l.AskingPrice, l.ListingStatus
FROM Listing l
JOIN Property p ON l.PropertyID = p.PropertyID
JOIN Agent a ON l.AgentID = a.AgentID
ORDER BY l.ListingID;


-- Agent Listing Count (Presentation)


SELECT a.AgentID, a.Name,
       COUNT(l.ListingID) AS ListingCount
FROM Agent a
LEFT JOIN Listing l ON a.AgentID = l.AgentID
GROUP BY a.AgentID, a.Name
ORDER BY a.AgentID;



--  Verify listing and property ownership


SELECT l.ListingID, l.ListingStatus,
       p.PropertyID, p.Street,
       p.OwnerID, c.Name AS CurrentOwner
FROM Listing l
JOIN Property p ON l.PropertyID = p.PropertyID
JOIN Client c ON p.OwnerID = c.ClientID
WHERE l.ListingID = 3;

-- Verify new sale was recorded


SELECT *
FROM Sale
WHERE ListingID = 3;

-- Seller does not own the property


INSERT INTO Sale
    (ListingID, BuyerID, SellerID, AgentID,
     FinalSalePrice, SaleDate)
VALUES
    (2, 9, 5, 2, 640000.00, '2026-11-28');

    