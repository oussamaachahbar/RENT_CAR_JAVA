-- =====================================================
-- 1. CRÉATION DE LA BASE DE DONNÉES
-- =====================================================
DROP DATABASE IF EXISTS `rentwheels`;
CREATE DATABASE `rentwheels` CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE `rentwheels`;

-- =====================================================
-- 2. CRÉATION DES TABLES
-- =====================================================

CREATE TABLE `agencies` (
                            `agency_id` int NOT NULL AUTO_INCREMENT,
                            `name` varchar(150) NOT NULL,
                            `address` varchar(255) DEFAULT NULL,
                            `email` varchar(150) DEFAULT NULL,
                            `phone` varchar(30) DEFAULT NULL,
                            PRIMARY KEY (`agency_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE `users` (
                         `user_id` int NOT NULL AUTO_INCREMENT,
                         `agency_id` int DEFAULT NULL,
                         `full_name` varchar(140) NOT NULL,
                         `email` varchar(160) NOT NULL,
                         `phone` varchar(30) DEFAULT NULL,
                         `password_hash` varchar(100) NOT NULL,
                         `role` varchar(20) NOT NULL DEFAULT 'CUSTOMER',
                         `damage_count` int NOT NULL DEFAULT '0',
                         `blocked` tinyint(1) NOT NULL DEFAULT '0',
                         `created_at` datetime DEFAULT CURRENT_TIMESTAMP,
                         PRIMARY KEY (`user_id`),
                         UNIQUE KEY `email` (`email`),
                         KEY `agency_id` (`agency_id`),
                         CONSTRAINT `users_ibfk_1` FOREIGN KEY (`agency_id`) REFERENCES `agencies` (`agency_id`) ON DELETE SET NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE `brands` (
                          `brand_id` int NOT NULL AUTO_INCREMENT,
                          `agency_id` int DEFAULT NULL,
                          `name` varchar(100) NOT NULL,
                          `country` varchar(100) DEFAULT NULL,
                          `logo` varchar(500) DEFAULT NULL,
                          `description` text,
                          PRIMARY KEY (`brand_id`),
                          KEY `agency_id` (`agency_id`),
                          CONSTRAINT `brands_ibfk_1` FOREIGN KEY (`agency_id`) REFERENCES `agencies` (`agency_id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE `vehicles` (
                            `vehicle_id` int NOT NULL AUTO_INCREMENT,
                            `agency_id` int NOT NULL,
                            `brand_id` int NOT NULL,
                            `model` varchar(100) NOT NULL,
                            `vehicle_type` varchar(30) NOT NULL,
                            `registration_plate` varchar(30) NOT NULL,
                            `daily_price` decimal(10,2) NOT NULL,
                            `availability` varchar(30) NOT NULL DEFAULT 'Available',
                            `vehicle_image` varchar(500) DEFAULT NULL,
                            `maintenance_status` varchar(30) DEFAULT 'OK',
                            `last_maintenance_date` date DEFAULT NULL,
                            `insurance_start_date` date DEFAULT NULL,
                            `insurance_end_date` date DEFAULT NULL,
                            `required_license_category` varchar(10) DEFAULT 'B',
                            PRIMARY KEY (`vehicle_id`),
                            UNIQUE KEY `registration_plate` (`registration_plate`),
                            KEY `agency_id` (`agency_id`),
                            KEY `brand_id` (`brand_id`),
                            CONSTRAINT `vehicles_ibfk_1` FOREIGN KEY (`agency_id`) REFERENCES `agencies` (`agency_id`) ON DELETE CASCADE,
                            CONSTRAINT `vehicles_ibfk_2` FOREIGN KEY (`brand_id`) REFERENCES `brands` (`brand_id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE `reservations` (
                                `reservation_id` int NOT NULL AUTO_INCREMENT,
                                `customer_id` int NOT NULL,
                                `agency_id` int NOT NULL,
                                `vehicle_id` int NOT NULL,
                                `reservation_date` datetime DEFAULT CURRENT_TIMESTAMP,
                                `start_date` date NOT NULL,
                                `end_date` date NOT NULL,
                                `advance_payment` decimal(10,2) NOT NULL DEFAULT '0.00',
                                `total_price` decimal(10,2) NOT NULL DEFAULT '0.00',
                                `rejection_reason` varchar(500) DEFAULT NULL,
                                `status` varchar(30) NOT NULL DEFAULT 'Pending',
                                `verified` tinyint(1) NOT NULL DEFAULT '0',
                                `direct_booking` tinyint(1) NOT NULL DEFAULT '0',
                                `is_paid` tinyint(1) NOT NULL DEFAULT '0',
                                PRIMARY KEY (`reservation_id`),
                                KEY `customer_id` (`customer_id`),
                                KEY `agency_id` (`agency_id`),
                                KEY `vehicle_id` (`vehicle_id`),
                                CONSTRAINT `reservations_ibfk_1` FOREIGN KEY (`customer_id`) REFERENCES `users` (`user_id`) ON DELETE CASCADE,
                                CONSTRAINT `reservations_ibfk_2` FOREIGN KEY (`agency_id`) REFERENCES `agencies` (`agency_id`) ON DELETE CASCADE,
                                CONSTRAINT `reservations_ibfk_3` FOREIGN KEY (`vehicle_id`) REFERENCES `vehicles` (`vehicle_id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE `damages` (
                           `damage_id` int NOT NULL AUTO_INCREMENT,
                           `reservation_id` int DEFAULT NULL,
                           `customer_id` int NOT NULL,
                           `vehicle_id` int NOT NULL,
                           `description` text NOT NULL,
                           `amount` decimal(10,2) NOT NULL,
                           `damage_date` date NOT NULL,
                           `payment_status` varchar(30) NOT NULL DEFAULT 'Unpaid',
                           PRIMARY KEY (`damage_id`),
                           KEY `reservation_id` (`reservation_id`),
                           KEY `customer_id` (`customer_id`),
                           KEY `vehicle_id` (`vehicle_id`),
                           CONSTRAINT `damages_ibfk_1` FOREIGN KEY (`reservation_id`) REFERENCES `reservations` (`reservation_id`) ON DELETE CASCADE,
                           CONSTRAINT `damages_ibfk_2` FOREIGN KEY (`customer_id`) REFERENCES `users` (`user_id`) ON DELETE CASCADE,
                           CONSTRAINT `damages_ibfk_3` FOREIGN KEY (`vehicle_id`) REFERENCES `vehicles` (`vehicle_id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE `documents` (
                             `document_id` int NOT NULL AUTO_INCREMENT,
                             `user_id` int NOT NULL,
                             `document_type` varchar(30) NOT NULL,
                             `file_path` varchar(500) NOT NULL,
                             `license_category` varchar(10) DEFAULT NULL,
                             `expiry_date` date DEFAULT NULL,
                             `verified` tinyint(1) NOT NULL DEFAULT '0',
                             `upload_date` datetime DEFAULT CURRENT_TIMESTAMP,
                             PRIMARY KEY (`document_id`),
                             KEY `user_id` (`user_id`),
                             CONSTRAINT `documents_ibfk_1` FOREIGN KEY (`user_id`) REFERENCES `users` (`user_id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- =====================================================
-- 3. INSERTION DES DONNÉES
-- =====================================================

INSERT INTO `agencies` (`agency_id`, `name`, `address`, `email`, `phone`) VALUES
                                                                              (1, 'Casablanca Rent', 'Boulevard Zerktouni, Casablanca', 'contact@casablancarent.ma', '0522334455'),
                                                                              (2, 'Rabat Auto', 'Avenue Mohammed V, Rabat', 'info@rabatauto.ma', '0537778899'),
                                                                              (3, 'Marrakech Wheels', 'Rue de la Koutoubia, Marrakech', 'hello@marrakechwheels.ma', '0524433221'),
                                                                              (4, 'Tanger Cars', 'Boulevard Pasteur, Tanger', 'contact@tangercars.ma', '0539944556'),
                                                                              (5, 'Agadir Rent', 'Avenue Hassan II, Agadir', 'info@agadirrent.ma', '0528822110');

INSERT INTO `users` (`agency_id`, `full_name`, `email`, `phone`, `password_hash`, `role`, `damage_count`, `blocked`) VALUES
                                                                                                                         (1, 'Admin Casablanca', 'admin.casa@rentwheels.ma', '0611223344', '$2a$10$Ycc7c8yzq1xWfYHKyWQ6tuI64Mi0rjHF4LjU8CiDGBz0FTdLGTowa', 'ADMIN', 0, 0),
                                                                                                                         (2, 'Youssef Alami', 'youssef.alami@rabatauto.ma', '0611223345', '$2a$10$Ycc7c8yzq1xWfYHKyWQ6tuI64Mi0rjHF4LjU8CiDGBz0FTdLGTowa', 'ADMIN', 0, 0),
                                                                                                                         (3, 'Fatima Zahra', 'fatima.zahra@marrakechwheels.ma', '0622334455', '$2a$10$Ycc7c8yzq1xWfYHKyWQ6tuI64Mi0rjHF4LjU8CiDGBz0FTdLGTowa', 'ADMIN', 0, 0),
                                                                                                                         (4, 'Karim Benani', 'karim.benani@tangercars.ma', '0633445566', '$2a$10$Ycc7c8yzq1xWfYHKyWQ6tuI64Mi0rjHF4LjU8CiDGBz0FTdLGTowa', 'ADMIN', 0, 0),
                                                                                                                         (5, 'Nadia Chraibi', 'nadia.chraibi@agadirrent.ma', '0644556677', '$2a$10$Ycc7c8yzq1xWfYHKyWQ6tuI64Mi0rjHF4LjU8CiDGBz0FTdLGTowa', 'ADMIN', 0, 0);

INSERT INTO `users` (`agency_id`, `full_name`, `email`, `phone`, `password_hash`, `role`, `damage_count`, `blocked`) VALUES
                                                                                                                         (1, 'Amine Tazi', 'amine.tazi@gmail.com', '0655667788', '$2a$10$Ycc7c8yzq1xWfYHKyWQ6tuI64Mi0rjHF4LjU8CiDGBz0FTdLGTowa', 'CUSTOMER', 0, 0),
                                                                                                                         (1, 'Sara El Idrissi', 'sara.idrissi@gmail.com', '0666778899', '$2a$10$Ycc7c8yzq1xWfYHKyWQ6tuI64Mi0rjHF4LjU8CiDGBz0FTdLGTowa', 'CUSTOMER', 2, 0),
                                                                                                                         (2, 'Omar Benjelloun', 'omar.benjelloun@gmail.com', '0677889900', '$2a$10$Ycc7c8yzq1xWfYHKyWQ6tuI64Mi0rjHF4LjU8CiDGBz0FTdLGTowa', 'CUSTOMER', 1, 0),
                                                                                                                         (2, 'Khadija Mansouri', 'khadija.mansouri@gmail.com', '0688990011', '$2a$10$Ycc7c8yzq1xWfYHKyWQ6tuI64Mi0rjHF4LjU8CiDGBz0FTdLGTowa', 'CUSTOMER', 0, 0),
                                                                                                                         (3, 'Reda Lamrani', 'reda.lamrani@gmail.com', '0699001122', '$2a$10$Ycc7c8yzq1xWfYHKyWQ6tuI64Mi0rjHF4LjU8CiDGBz0FTdLGTowa', 'CUSTOMER', 5, 0),
                                                                                                                         (3, 'Leila Bennani', 'leila.bennani@gmail.com', '0610112233', '$2a$10$Ycc7c8yzq1xWfYHKyWQ6tuI64Mi0rjHF4LjU8CiDGBz0FTdLGTowa', 'CUSTOMER', 0, 0),
                                                                                                                         (4, 'Hamza Berrada', 'hamza.berrada@gmail.com', '0621223344', '$2a$10$Ycc7c8yzq1xWfYHKyWQ6tuI64Mi0rjHF4LjU8CiDGBz0FTdLGTowa', 'CUSTOMER', 10, 1),
                                                                                                                         (4, 'Aya Fassi', 'aya.fassi@gmail.com', '0632334455', '$2a$10$Ycc7c8yzq1xWfYHKyWQ6tuI64Mi0rjHF4LjU8CiDGBz0FTdLGTowa', 'CUSTOMER', 3, 0),
                                                                                                                         (5, 'Mehdi Ouazzani', 'mehdi.ouazzani@gmail.com', '0643445566', '$2a$10$Ycc7c8yzq1xWfYHKyWQ6tuI64Mi0rjHF4LjU8CiDGBz0FTdLGTowa', 'CUSTOMER', 0, 0),
                                                                                                                         (5, 'Nour El Houda', 'nour.elhouda@gmail.com', '0654556677', '$2a$10$Ycc7c8yzq1xWfYHKyWQ6tuI64Mi0rjHF4LjU8CiDGBz0FTdLGTowa', 'CUSTOMER', 0, 0);

INSERT INTO `brands` (`agency_id`, `name`, `country`, `logo`, `description`) VALUES
                                                                                 (1, 'BMW', 'Allemagne', 'https://upload.wikimedia.org/wikipedia/commons/4/44/BMW.svg', 'Constructeur automobile haut de gamme'),
                                                                                 (1, 'Mercedes', 'Allemagne', 'https://upload.wikimedia.org/wikipedia/commons/9/90/Mercedes-Benz_Logo_2010.svg', 'Voitures de luxe et utilitaires'),
                                                                                 (1, 'Renault', 'France', 'https://upload.wikimedia.org/wikipedia/commons/4/4d/Renault_2021_Logo.svg', 'Constructeur français polyvalent'),
                                                                                 (2, 'Toyota', 'Japon', 'https://upload.wikimedia.org/wikipedia/commons/9/9d/Toyota_carlogo.svg', 'Fiabilité et innovation'),
                                                                                 (2, 'Volkswagen', 'Allemagne', 'https://upload.wikimedia.org/wikipedia/commons/6/6d/Volkswagen_logo_2019.svg', 'Voitures populaires et robustes'),
                                                                                 (3, 'Audi', 'Allemagne', 'https://upload.wikimedia.org/wikipedia/commons/9/92/Audi-Logo_2016.svg', 'Technologie et design'),
                                                                                 (3, 'Peugeot', 'France', 'https://upload.wikimedia.org/wikipedia/commons/2/2e/Peugeot_Logo.svg', 'Élégance à la française'),
                                                                                 (4, 'Ford', 'États-Unis', 'https://upload.wikimedia.org/wikipedia/commons/3/3e/Ford_logo_flat.svg', 'Pick-up et véhicules robustes'),
                                                                                 (4, 'Volvo', 'Suède', 'https://upload.wikimedia.org/wikipedia/commons/8/8f/Volvo_logo.svg', 'Sécurité et confort'),
                                                                                 (5, 'Dacia', 'Roumanie', 'https://upload.wikimedia.org/wikipedia/commons/8/8e/Dacia_Logo.svg', 'Voitures économiques et fiables');

INSERT INTO `vehicles` (`agency_id`, `brand_id`, `model`, `vehicle_type`, `registration_plate`, `daily_price`, `availability`, `maintenance_status`, `last_maintenance_date`, `insurance_start_date`, `insurance_end_date`, `required_license_category`) VALUES
                                                                                                                                                                                                                                                             (1, 1, 'BMW Série 3', 'Car', '1234-A-1', 800.00, 'Available', 'OK', '2026-10-01', '2026-01-01', '2027-01-01', 'B'),
                                                                                                                                                                                                                                                             (1, 1, 'BMW X5', 'Car', '5678-B-1', 1200.00, 'Available', 'OK', '2026-09-15', '2026-02-01', '2027-02-01', 'B'),
                                                                                                                                                                                                                                                             (1, 2, 'Mercedes Classe C', 'Car', '9012-C-1', 900.00, 'Available', 'OK', '2026-10-10', '2026-03-01', '2027-03-01', 'B'),
                                                                                                                                                                                                                                                             (1, 3, 'Renault Clio', 'Car', '3456-D-1', 350.00, 'Available', 'DAMAGE', '2026-11-01', '2026-04-01', '2027-04-01', 'B'),
                                                                                                                                                                                                                                                             (2, 4, 'Toyota Corolla', 'Car', '7890-E-2', 400.00, 'Available', 'OK', '2026-10-05', '2026-01-15', '2027-01-15', 'B'),
                                                                                                                                                                                                                                                             (2, 4, 'Toyota Hilux', 'Truck', '2345-F-2', 950.00, 'Available', 'OK', '2026-09-20', '2026-02-15', '2027-02-15', 'C'),
                                                                                                                                                                                                                                                             (2, 5, 'Volkswagen Golf', 'Car', '6789-G-2', 450.00, 'Available', 'OK', '2026-10-12', '2026-03-15', '2027-03-15', 'B'),
                                                                                                                                                                                                                                                             (3, 6, 'Audi A4', 'Car', '1122-H-3', 850.00, 'Available', 'OK', '2026-10-08', '2026-01-20', '2027-01-20', 'B'),
                                                                                                                                                                                                                                                             (3, 6, 'Audi Q7', 'Car', '3344-I-3', 1500.00, 'Available', 'OK', '2026-09-25', '2026-02-20', '2027-02-20', 'B'),
                                                                                                                                                                                                                                                             (3, 7, 'Peugeot 208', 'Car', '5566-J-3', 300.00, 'Available', 'OK', '2026-10-15', '2026-03-20', '2027-03-20', 'B'),
                                                                                                                                                                                                                                                             (4, 8, 'Ford Ranger', 'Truck', '7788-K-4', 1100.00, 'Available', 'OK', '2026-10-02', '2026-01-25', '2027-01-25', 'C'),
                                                                                                                                                                                                                                                             (4, 8, 'Ford Focus', 'Car', '9900-L-4', 420.00, 'Available', 'OK', '2026-09-30', '2026-02-25', '2027-02-25', 'B'),
                                                                                                                                                                                                                                                             (4, 9, 'Volvo XC60', 'Car', '2233-M-4', 1300.00, 'Available', 'OK', '2026-10-20', '2026-03-25', '2027-03-25', 'B'),
                                                                                                                                                                                                                                                             (5, 10, 'Dacia Sandero', 'Car', '4455-N-5', 250.00, 'Available', 'OK', '2026-10-18', '2026-01-30', '2027-01-30', 'B'),
                                                                                                                                                                                                                                                             (5, 10, 'Dacia Duster', 'Car', '6677-O-5', 350.00, 'Available', 'OK', '2026-09-28', '2026-02-28', '2027-02-28', 'B'),
                                                                                                                                                                                                                                                             (5, 10, 'Dacia Dokker', 'Truck', '8899-P-5', 400.00, 'Available', 'OK', '2026-11-02', '2026-03-30', '2027-03-30', 'C');