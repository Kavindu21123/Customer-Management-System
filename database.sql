-- DDL for Customer Management System

CREATE TABLE IF NOT EXISTS country (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(100) NOT NULL UNIQUE
);

CREATE TABLE IF NOT EXISTS city (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    country_id BIGINT NOT NULL,
    FOREIGN KEY (country_id) REFERENCES country(id)
);

CREATE TABLE IF NOT EXISTS customer (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(150) NOT NULL,
    date_of_birth DATE NOT NULL,
    nic VARCHAR(20) NOT NULL UNIQUE
);

CREATE TABLE IF NOT EXISTS phone_number (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    number VARCHAR(20) NOT NULL,
    customer_id BIGINT NOT NULL,
    FOREIGN KEY (customer_id) REFERENCES customer(id)
);

CREATE TABLE IF NOT EXISTS address (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    address_line1 VARCHAR(200),
    address_line2 VARCHAR(200),
    city_id BIGINT,
    country_id BIGINT,
    customer_id BIGINT NOT NULL,
    FOREIGN KEY (city_id) REFERENCES city(id),
    FOREIGN KEY (country_id) REFERENCES country(id),
    FOREIGN KEY (customer_id) REFERENCES customer(id)
);

CREATE TABLE IF NOT EXISTS customer_family (
    customer_id BIGINT NOT NULL,
    family_member_id BIGINT NOT NULL,
    PRIMARY KEY (customer_id, family_member_id),
    FOREIGN KEY (customer_id) REFERENCES customer(id),
    FOREIGN KEY (family_member_id) REFERENCES customer(id)
);

-- DML for Master Data (Countries and Cities)

INSERT IGNORE INTO country (id, name) VALUES 
(1, 'Sri Lanka'),
(2, 'United States'),
(3, 'United Kingdom'),
(4, 'Australia');

INSERT IGNORE INTO city (id, name, country_id) VALUES 
(1, 'Colombo', 1),
(2, 'Kandy', 1),
(3, 'Galle', 1),
(4, 'New York', 2),
(5, 'Los Angeles', 2),
(6, 'London', 3),
(7, 'Manchester', 3),
(8, 'Sydney', 4),
(9, 'Melbourne', 4);
