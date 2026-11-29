USE gans_realty;

INSERT INTO Client (Name, HomeNo, CellNo, Email) VALUES
('Michael Scott',   '570-555-0101', '570-555-0102', 'michael.scott@example.com'),
('Dwight Schrute',  '570-555-0103', '570-555-0104', 'dwight.schrute@example.com'),
('Jim Halpert',     NULL,           '570-555-0105', 'jim.halpert@example.com'),
('Pam Beesly',      NULL,           '570-555-0106', 'pam.beesly@example.com'),
('Andy Bernard',    '570-555-0107', '570-555-0108', 'andy.bernard@example.com'),
('Angela Martin',   '570-555-0109', '570-555-0110', 'angela.martin@example.com'),
('Kevin Malone',    NULL,           '570-555-0111', 'kevin.malone@example.com'),
('Oscar Martinez',  '570-555-0112', '570-555-0113', 'oscar.martinez@example.com'),
('Stanley Hudson',  '570-555-0114', '570-555-0115', 'stanley.hudson@example.com'),
('Phyllis Vance',   '570-555-0116', '570-555-0117', 'phyllis.vance@example.com'),
('Meredith Palmer', NULL,           '570-555-0118', 'meredith.palmer@example.com'),
('Creed Bratton',   NULL,           '570-555-0119', 'creed.bratton@example.com');

INSERT INTO Agent (Name, PhoneNo, Email) VALUES
('Jan Levinson',      '570-555-0201', 'jan.levinson@example.com'),
('Toby Flenderson',   '570-555-0202', 'toby.flenderson@example.com'),
('Darryl Philbin',    '570-555-0203', 'darryl.philbin@example.com'),
('Ryan Howard',       '570-555-0204', 'ryan.howard@example.com'),
('Kelly Kapoor',      '570-555-0205', 'kelly.kapoor@example.com'),
('Erin Hannon',       '570-555-0206', 'erin.hannon@example.com'),
('Gabe Lewis',        '570-555-0207', 'gabe.lewis@example.com'),
('Holly Flax',        '570-555-0208', 'holly.flax@example.com'),
('Robert California', '570-555-0209', 'robert.california@example.com'),
('David Wallace',     '570-555-0210', 'david.wallace@example.com');

INSERT INTO Property (OwnerID, Street, Unit, City, State, Zip, PropertyType, Characteristics) VALUES
(1,  '1725 Slough Ave',   '',   'Scranton',  'PA', '18503', 'House',        '3 bed, 2 bath, finished basement'),
(2,  '1 Schrute Farm Rd', '',   'Honesdale', 'PA', '18431', 'Farm',         '60 acres, working beet farm, 2 bed farmhouse'),
(3,  '200 Mulberry St',   '2A', 'Scranton',  'PA', '18503', 'Condo',        '2 bed, 1 bath, second floor'),
(3,  '200 Mulberry St',   '2B', 'Scranton',  'PA', '18503', 'Condo',        '1 bed, 1 bath, second floor'),
(4,  '45 Linden St',      '',   'Scranton',  'PA', '18503', 'Townhouse',    '3 bed, 2.5 bath, attached garage'),
(6,  '310 Wyoming Ave',   '4C', 'Scranton',  'PA', '18503', 'Condo',        '2 bed, 2 bath, doorman building'),
(5,  '88 Penn Ave',       '',   'Scranton',  'PA', '18503', 'House',        '4 bed, 3 bath, large backyard'),
(8,  '512 Adams Ave',     '',   'Scranton',  'PA', '18510', 'House',        '3 bed, 1 bath, needs renovation'),
(9,  '77 Jefferson Ave',  '',   'Scranton',  'PA', '18510', 'Multi-Family', 'Duplex, two 2-bed units'),
(10, '14 Spruce St',      '',   'Dunmore',   'PA', '18512', 'House',        '3 bed, 2 bath, new roof'),
(11, '903 Madison Ave',   '',   'Scranton',  'PA', '18510', 'Land',         'Corner lot, 0.4 acres'),
(12, '26 Lackawanna Ave', '3',  'Scranton',  'PA', '18503', 'Commercial',   'Third floor office suite, 1,200 sq ft');

INSERT INTO Listing (PropertyID, AgentID, AskingPrice, ListingDate, ListingStatus) VALUES
(1,  1, 285000.00, '2026-03-01', 'Sold'),
(2,  2, 640000.00, '2026-04-10', 'Active'),
(3,  3, 189000.00, '2026-05-15', 'Active'),
(4,  3, 142000.00, '2026-05-15', 'On Hold'),
(5,  4, 310000.00, '2026-02-20', 'Sold'),
(6,  5, 375000.00, '2026-06-01', 'Active'),
(7,  1, 420000.00, '2026-01-12', 'Sold'),
(8,  6, 128000.00, '2026-07-08', 'Active'),
(9,  2, 265000.00, '2026-08-19', 'Active'),
(10, 7, 335000.00, '2026-09-02', 'On Hold'),
(1,  3, 295000.00, '2026-10-05', 'Active'),
(11, 5,  95000.00, '2026-03-22', 'Sold');

INSERT INTO Sale (ListingID, BuyerID, SellerID, AgentID, FinalSalePrice, SaleDate) VALUES
(1,  7, 1,  1, 281500.00, '2026-04-18'),
(5,  3, 4,  4, 305000.00, '2026-04-02'),
(7,  2, 5,  1, 415000.00, '2026-03-10'),
(12, 6, 11, 5,  92000.00, '2026-05-01');

-- Buyers become the new owners (triggers are created after the seed)
UPDATE Property SET OwnerID = 7 WHERE PropertyID = 1;
UPDATE Property SET OwnerID = 3 WHERE PropertyID = 5;
UPDATE Property SET OwnerID = 2 WHERE PropertyID = 7;
UPDATE Property SET OwnerID = 6 WHERE PropertyID = 11;

INSERT INTO Appointment (ClientID, ListingID, ApptDate, StartTime, EndTime) VALUES
(8,  1,  '2026-03-20', '14:00:00', '15:00:00'),
(7,  1,  '2026-04-05', '10:00:00', '11:00:00'),
(3,  5,  '2026-03-15', '11:00:00', '12:00:00'),
(2,  7,  '2026-02-20', '13:00:00', '14:00:00'),
(6,  12, '2026-04-10', '09:30:00', '10:30:00'),
(9,  2,  '2026-05-02', '10:00:00', '11:00:00'),
(12, 3,  '2026-06-01', '15:00:00', '16:00:00'),
(10, 4,  '2026-06-01', '16:30:00', '17:30:00'),
(11, 6,  '2026-06-20', '11:00:00', '12:00:00'),
(1,  8,  '2026-07-25', '14:00:00', '15:00:00'),
(4,  9,  '2026-09-05', '10:00:00', '11:00:00'),
(9,  11, '2026-10-18', '13:00:00', '14:00:00'),
(8,  11, '2026-10-18', '14:30:00', '15:30:00');