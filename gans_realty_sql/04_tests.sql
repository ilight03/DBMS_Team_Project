START TRANSACTION;

INSERT INTO Sale (ListingID, BuyerID, SellerID, AgentID, FinalSalePrice, SaleDate)
VALUES (3, 9, 3, 3, 185000.00, '2026-11-28');

SELECT ListingID, ListingStatus FROM Listing WHERE ListingID = 3;

SELECT PropertyID, OwnerID FROM Property WHERE PropertyID = 3;

ROLLBACK;

-- Listing 4 is On Hold
INSERT INTO Sale (ListingID, BuyerID, SellerID, AgentID, FinalSalePrice, SaleDate)
VALUES (4, 9, 3, 3, 140000.00, '2026-11-28');

-- Listing 2 is Active, but client 5 doesn't own that property (Dwight does)
INSERT INTO Sale (ListingID, BuyerID, SellerID, AgentID, FinalSalePrice, SaleDate)
VALUES (2, 9, 5, 2, 640000.00, '2026-11-28');

SELECT COUNT(*) FROM Sale;