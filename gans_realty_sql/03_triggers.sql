USE gans_realty;

-- Drop first so this file can be re-run safely
DROP TRIGGER IF EXISTS trg_appt_no_double_book_ins;
DROP TRIGGER IF EXISTS trg_appt_no_double_book_upd;
DROP TRIGGER IF EXISTS trg_sale_validate;
DROP TRIGGER IF EXISTS trg_sale_complete;

DELIMITER $$

-- Rule: an agent can't have overlapping appointments (new appointment)
CREATE TRIGGER trg_appt_no_double_book_ins
BEFORE INSERT ON Appointment
FOR EACH ROW
BEGIN
  IF EXISTS (
    SELECT 1
    FROM Appointment ap
    JOIN Listing l_old ON ap.ListingID = l_old.ListingID
    JOIN Listing l_new ON l_new.ListingID = NEW.ListingID
    WHERE l_old.AgentID = l_new.AgentID
      AND ap.ApptDate = NEW.ApptDate
      AND ap.StartTime < NEW.EndTime
      AND ap.EndTime   > NEW.StartTime
  ) THEN
    SIGNAL SQLSTATE '45000'
      SET MESSAGE_TEXT = 'Agent already has an appointment that overlaps this time';
  END IF;
END$$

-- Rule: an agent can't have overlapping appointments (edited appointment)
CREATE TRIGGER trg_appt_no_double_book_upd
BEFORE UPDATE ON Appointment
FOR EACH ROW
BEGIN
  IF EXISTS (
    SELECT 1
    FROM Appointment ap
    JOIN Listing l_old ON ap.ListingID = l_old.ListingID
    JOIN Listing l_new ON l_new.ListingID = NEW.ListingID
    WHERE l_old.AgentID = l_new.AgentID
      AND ap.AppointmentID <> NEW.AppointmentID
      AND ap.ApptDate = NEW.ApptDate
      AND ap.StartTime < NEW.EndTime
      AND ap.EndTime   > NEW.StartTime
  ) THEN
    SIGNAL SQLSTATE '45000'
      SET MESSAGE_TEXT = 'Agent already has an appointment that overlaps this time';
  END IF;
END$$

-- Rule: only an Active listing can be sold, and the seller must be the current owner
CREATE TRIGGER trg_sale_validate
BEFORE INSERT ON Sale
FOR EACH ROW
BEGIN
  DECLARE v_status VARCHAR(10);
  DECLARE v_owner  INT;

  SELECT l.ListingStatus, p.OwnerID
    INTO v_status, v_owner
    FROM Listing l
    JOIN Property p ON l.PropertyID = p.PropertyID
   WHERE l.ListingID = NEW.ListingID;

  IF v_status <> 'Active' THEN
    SIGNAL SQLSTATE '45000'
      SET MESSAGE_TEXT = 'Only an Active listing can be sold';
  END IF;

  IF NEW.SellerID <> v_owner THEN
    SIGNAL SQLSTATE '45000'
      SET MESSAGE_TEXT = 'Seller must be the property''s current owner';
  END IF;
END$$

-- Rule: a completed sale marks the listing Sold and makes the buyer the new owner
CREATE TRIGGER trg_sale_complete
AFTER INSERT ON Sale
FOR EACH ROW
BEGIN
  UPDATE Property p
    JOIN Listing l ON l.PropertyID = p.PropertyID
     SET p.OwnerID = NEW.BuyerID
   WHERE l.ListingID = NEW.ListingID;

  UPDATE Listing
     SET ListingStatus = 'Sold'
   WHERE ListingID = NEW.ListingID;
END$$

DELIMITER ;

SHOW TRIGGERS;