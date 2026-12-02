-- GANS REALTY | COSC 457 FINAL LIVE DEMO
-- Run one statement at a time, not the entire file.
USE gans_realty;

-- ============================================================
-- 1. TABLE DEFINITIONS
-- ============================================================
SHOW CREATE TABLE Client;
SHOW CREATE TABLE Agent;
SHOW CREATE TABLE Property;
SHOW CREATE TABLE Listing;
SHOW CREATE TABLE Appointment;
SHOW CREATE TABLE Sale;

-- ============================================================
-- 2. ROW COUNTS AND SAMPLE DATA 
-- ============================================================
-- Expected seed counts: 12, 10, 12, 12, 13, 4.
SELECT 'Client' AS TableName, COUNT(*) AS RowCount FROM Client
UNION ALL
SELECT 'Agent', COUNT(*) FROM Agent
UNION ALL
SELECT 'Property', COUNT(*) FROM Property
UNION ALL
SELECT 'Listing', COUNT(*) FROM Listing
UNION ALL
SELECT 'Appointment', COUNT(*) FROM Appointment
UNION ALL
SELECT 'Sale', COUNT(*) FROM Sale;

SELECT * FROM Client ORDER BY ClientID LIMIT 5;
SELECT * FROM Agent ORDER BY AgentID LIMIT 5;
SELECT * FROM Property ORDER BY PropertyID LIMIT 5;
SELECT * FROM Listing ORDER BY ListingID LIMIT 5;
SELECT * FROM Appointment ORDER BY AppointmentID LIMIT 5;
SELECT * FROM Sale ORDER BY SaleID LIMIT 5;

-- ============================================================
-- 3. BUSINESS QUERIES
-- ============================================================
-- Q1 / Slide 5: Which properties are listed, and who manages them?
-- Includes historical listings, prices and statuses.
SELECT l.ListingID, p.Street, p.Unit, p.City,
       a.Name AS AgentName, l.AskingPrice, l.ListingStatus
FROM Listing l
JOIN Property p ON l.PropertyID = p.PropertyID
JOIN Agent a ON l.AgentID = a.AgentID
ORDER BY l.ListingID;

-- Q2 / Slide 6: How many listings has each agent been assigned?
-- LEFT JOIN retains agents with zero listings; counts all statuses.
SELECT a.AgentID, a.Name,
       COUNT(l.ListingID) AS ListingCount
FROM Agent a
LEFT JOIN Listing l ON a.AgentID = l.AgentID
GROUP BY a.AgentID, a.Name
ORDER BY a.AgentID;

-- Q3: Which active listings cost less than $300,000?
SELECT L.ListingID, P.Street, P.City, L.AskingPrice
FROM Listing L
JOIN Property P ON L.PropertyID = P.PropertyID
WHERE L.ListingStatus = 'Active'
    AND L.AskingPrice < 300000
ORDER BY L.AskingPrice ASC;

-- Q4: Which clients have appointments, and with which agents?
SELECT AP.AppointmentID, C.Name AS ClientName,
       A.Name AS AgentName, AP.ApptDate, AP.StartTime, AP.EndTime
FROM Appointment AP
JOIN Client C ON AP.ClientID = C.ClientID
JOIN Listing L ON AP.ListingID = L.ListingID
JOIN Agent A ON L.AgentID = A.AgentID
ORDER BY AP.ApptDate, AP.StartTime;

-- Q5: Average asking price and count of active listings by property type.
SELECT P.PropertyType, COUNT(*) AS ListingCount,
       ROUND(AVG(L.AskingPrice), 2) AS AveragePrice
FROM Property P
JOIN Listing L ON P.PropertyID = L.PropertyID
WHERE L.ListingStatus = 'Active'
GROUP BY P.PropertyType
ORDER BY AveragePrice DESC;

-- Q6: Completed sales and combined sale value per agent (not commission).
SELECT A.AgentID, A.Name, COUNT(S.SaleID) AS TotalSales,
       COALESCE(SUM(S.FinalSalePrice), 0) AS TotalSaleValue
FROM Agent A
LEFT JOIN Sale S ON A.AgentID = S.AgentID
GROUP BY A.AgentID, A.Name
ORDER BY TotalSaleValue DESC;

-- ============================================================
-- 4. SQL CRUD DEMO 
-- ============================================================
-- First verify the test email does not exist.
-- ROLLBACK at the end prevents persistent changes
START TRANSACTION;

-- INSERT: before (expect empty), operation, after (expect one row).
SELECT * FROM Client WHERE Email = 'democlient@example.com';
INSERT INTO Client (Name, HomeNo, CellNo, Email)
VALUES ('Demo Client', NULL, '410-555-0199', 'democlient@example.com');
SELECT * FROM Client WHERE Email = 'democlient@example.com';

-- UPDATE: before, operation, after (phone changes to 410-555-0188).
SELECT * FROM Client WHERE Email = 'democlient@example.com';
UPDATE Client SET CellNo = '410-555-0188'
WHERE Email = 'democlient@example.com';
SELECT * FROM Client WHERE Email = 'democlient@example.com';

-- DELETE: before, operation, after (expect empty).
SELECT * FROM Client WHERE Email = 'democlient@example.com';
DELETE FROM Client WHERE Email = 'democlient@example.com';
SELECT * FROM Client WHERE Email = 'democlient@example.com';

-- Finish this transaction BEFORE switching to the GUI.
ROLLBACK;

-- ============================================================
-- 5. FAILED SQL OPERATION 
-- ============================================================
-- Verify Listing 2 is Active, owner is Dwight (2), and no sale exists.
SELECT l.ListingID, l.ListingStatus, p.OwnerID, c.Name AS CurrentOwner
FROM Listing l JOIN Property p ON l.PropertyID = p.PropertyID
JOIN Client c ON p.OwnerID = c.ClientID
WHERE l.ListingID = 2;
SELECT * FROM Sale WHERE ListingID = 2;

-- Expected error 1644 / SQLSTATE 45000:
-- Seller must be the property's current owner.
-- Run START TRANSACTION, uncomment and execute INSERT, then ROLLBACK.
START TRANSACTION;
-- INSERT INTO Sale (ListingID, BuyerID, SellerID, AgentID, FinalSalePrice, SaleDate)
-- VALUES (2, 9, 5, 2, 640000.00, '2026-11-28');
ROLLBACK;

-- ============================================================
-- 6. VS CODE / JAVA GUI DEMO (slide 8 of team presentation)
-- ============================================================
-- First show VS Code project structure, model, DAO, PreparedStatement,
-- event handler, error handling, and config 
-- Then return here and execute BOTH SELECTs BEFORE the GUI sale.
-- Seed state: Listing 3 Active, owner Jim Halpert (3),
-- agent Darryl Philbin (3), no sale yet.
-- GUI: Listing 3, buyer Stanley Hudson (9), price 185000,
-- sale date 2026-12-02 (or presentation date).
-- Seller and agent should be determined by selected listing.
-- After saving in GUI, rerun BOTH SELECTs in Workbench.
-- Expected: Sold, ActiveProperty NULL, owner Stanley (9), new sale row.
-- Do not proceed with the sale if the listing is not Active or already sold.

SELECT l.ListingID, l.ListingStatus, l.ActiveProperty,
       p.PropertyID, p.Street, p.Unit, p.OwnerID,
       c.Name AS CurrentOwner, a.Name AS ListingAgent
FROM Listing l
JOIN Property p ON l.PropertyID = p.PropertyID
JOIN Client c ON p.OwnerID = c.ClientID
JOIN Agent a ON l.AgentID = a.AgentID
WHERE l.ListingID = 3;

SELECT * FROM Sale WHERE ListingID = 3;

-- GUI rejection: try Listing 2 with its current owner as buyer if selectable.
-- Otherwise demonstrate an overlapping appointment (same agent/date/time).
-- Verify the GUI rejects the operation; explain the relevant validation.
-- GUI sale commits independently: a Workbench ROLLBACK cannot undo it.
-- Rehearse on a separate copy or intentionally restore seed state before demo.

-- ============================================================
-- 7. TRIGGER DEFINITIONS / Q&A (read-only)
-- ============================================================
SHOW TRIGGERS;
SHOW CREATE TRIGGER trg_appt_no_double_book_ins;
SHOW CREATE TRIGGER trg_appt_no_double_book_upd;
SHOW CREATE TRIGGER trg_sale_validate;
SHOW CREATE TRIGGER trg_sale_complete;
