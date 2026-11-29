-- WARNING: this erases the whole gans_realty database and rebuilds it empty.
DROP DATABASE IF EXISTS gans_realty;
CREATE DATABASE gans_realty;
USE gans_realty;

CREATE TABLE Client (
  ClientID INT AUTO_INCREMENT PRIMARY KEY,
  Name     VARCHAR(100) NOT NULL,
  HomeNo   VARCHAR(20),
  CellNo   VARCHAR(20),
  Email    VARCHAR(100) UNIQUE
);

CREATE TABLE Agent (
  AgentID  INT AUTO_INCREMENT PRIMARY KEY,
  Name     VARCHAR(100) NOT NULL,
  PhoneNo  VARCHAR(20),
  Email    VARCHAR(100) UNIQUE
);

CREATE TABLE Property (
  PropertyID      INT AUTO_INCREMENT PRIMARY KEY,
  OwnerID         INT NOT NULL,
  Street          VARCHAR(100) NOT NULL,
  Unit            VARCHAR(20)  NOT NULL DEFAULT '',
  City            VARCHAR(50)  NOT NULL,
  State           CHAR(2)      NOT NULL,
  Zip             VARCHAR(10)  NOT NULL,
  PropertyType    VARCHAR(30)  NOT NULL,
  Characteristics TEXT,
  FOREIGN KEY (OwnerID) REFERENCES Client(ClientID),
  UNIQUE (Street, Unit, City, State, Zip)
);

CREATE TABLE Listing (
  ListingID      INT AUTO_INCREMENT PRIMARY KEY,
  PropertyID     INT NOT NULL,
  AgentID        INT NOT NULL,
  AskingPrice    DECIMAL(12,2) NOT NULL CHECK (AskingPrice > 0),
  ListingDate    DATE NOT NULL,
  ListingStatus  ENUM('Active','On Hold','Sold') NOT NULL DEFAULT 'Active',
  ActiveProperty INT GENERATED ALWAYS AS
      (IF(ListingStatus = 'Active', PropertyID, NULL)) STORED,
  UNIQUE (ActiveProperty),
  FOREIGN KEY (PropertyID) REFERENCES Property(PropertyID),
  FOREIGN KEY (AgentID)    REFERENCES Agent(AgentID)
);

CREATE TABLE Appointment (
  AppointmentID INT AUTO_INCREMENT PRIMARY KEY,
  ClientID      INT  NOT NULL,
  ListingID     INT  NOT NULL,
  ApptDate      DATE NOT NULL,
  StartTime     TIME NOT NULL,
  EndTime       TIME NOT NULL,
  CHECK (EndTime > StartTime),
  FOREIGN KEY (ClientID)  REFERENCES Client(ClientID),
  FOREIGN KEY (ListingID) REFERENCES Listing(ListingID)
);

CREATE TABLE Sale (
  SaleID         INT AUTO_INCREMENT PRIMARY KEY,
  ListingID      INT NOT NULL UNIQUE,
  BuyerID        INT NOT NULL,
  SellerID       INT NOT NULL,
  AgentID        INT NOT NULL,
  FinalSalePrice DECIMAL(12,2) NOT NULL CHECK (FinalSalePrice > 0),
  SaleDate       DATE NOT NULL,
  CHECK (BuyerID <> SellerID),
  FOREIGN KEY (ListingID) REFERENCES Listing(ListingID),
  FOREIGN KEY (BuyerID)   REFERENCES Client(ClientID),
  FOREIGN KEY (SellerID)  REFERENCES Client(ClientID),
  FOREIGN KEY (AgentID)   REFERENCES Agent(AgentID)
);