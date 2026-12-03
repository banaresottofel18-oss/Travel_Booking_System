-- =====================================================================
--  Travel Booking System - database setup
--  Import this whole file. It creates the database itself, so nothing has
--  to be created first. App connection: localhost:3306/travelbookingsystem,
--  user root, empty password (see MysqlConnect.java).
--  Uses InnoDB so the foreign keys are actually enforced.
-- =====================================================================

CREATE DATABASE IF NOT EXISTS `travelbookingsystem`
  DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE `travelbookingsystem`;

-- Drop child table first, then parents
DROP TABLE IF EXISTS `bookings`;
DROP TABLE IF EXISTS `packagesdb`;
DROP TABLE IF EXISTS `hotelsdb`;
DROP TABLE IF EXISTS `flightsdb`;
DROP TABLE IF EXISTS `logindb`;

CREATE TABLE `logindb` (
  `username` varchar(50)  NOT NULL,
  `password` varchar(100) NOT NULL,
  PRIMARY KEY (`username`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE `flightsdb` (
  `FlightId`      varchar(20)   NOT NULL,
  `Departure`     varchar(50)   NOT NULL,
  `Arrival`       varchar(50)   NOT NULL,
  `Price`         decimal(10,2) NOT NULL,
  `DepartureDate` date          NOT NULL,
  `DepartureTime` varchar(8)    NOT NULL,
  PRIMARY KEY (`FlightId`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE `hotelsdb` (
  `HotelId`       varchar(20)   NOT NULL,
  `Name`          varchar(100)  NOT NULL,
  `Location`      varchar(50)   NOT NULL,
  `Rating`        decimal(2,1)  NOT NULL,
  `PricePerNight` decimal(10,2) NOT NULL,
  PRIMARY KEY (`HotelId`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE `packagesdb` (
  `PackageId`   varchar(20)   NOT NULL,
  `Name`        varchar(100)  NOT NULL,
  `Origin`      varchar(50)   NOT NULL,
  `Destination` varchar(50)   NOT NULL,
  `Price`       decimal(10,2) NOT NULL,
  `Features`    varchar(255)  DEFAULT NULL,
  PRIMARY KEY (`PackageId`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE `bookings` (
  `booking_id`   int           NOT NULL AUTO_INCREMENT,
  `user_id`      varchar(50)   NOT NULL,
  `flight_id`    varchar(20)   DEFAULT NULL,
  `hotel_id`     varchar(20)   DEFAULT NULL,
  `package_id`   varchar(20)   DEFAULT NULL,
  `total_price`  decimal(10,2) NOT NULL,
  `description`  varchar(500)  DEFAULT NULL,
  `booking_date` timestamp     NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`booking_id`),
  CONSTRAINT `fk_booking_user`    FOREIGN KEY (`user_id`)    REFERENCES `logindb`(`username`),
  CONSTRAINT `fk_booking_flight`  FOREIGN KEY (`flight_id`)  REFERENCES `flightsdb`(`FlightId`),
  CONSTRAINT `fk_booking_hotel`   FOREIGN KEY (`hotel_id`)   REFERENCES `hotelsdb`(`HotelId`),
  CONSTRAINT `fk_booking_package` FOREIGN KEY (`package_id`) REFERENCES `packagesdb`(`PackageId`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Starting data
INSERT INTO `logindb` (`username`, `password`) VALUES ('admin', 'admin123');
