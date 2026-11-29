-- Run once on each machine. Creates the app login used by the Java application.
CREATE USER IF NOT EXISTS 'gans_app'@'localhost' IDENTIFIED BY 'group7';
GRANT ALL PRIVILEGES ON gans_realty.* TO 'gans_app'@'localhost';
FLUSH PRIVILEGES; 