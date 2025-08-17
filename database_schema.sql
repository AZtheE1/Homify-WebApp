-- Homify Database Schema
-- Student Room Rental Platform

-- Create database
CREATE DATABASE IF NOT EXISTS home_finder;
USE home_finder;

-- Users table for authentication and user management
CREATE TABLE IF NOT EXISTS users (
    id INT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    email VARCHAR(100) UNIQUE NOT NULL,
    password VARCHAR(255) NOT NULL, -- SHA-256 hashed password
    role ENUM('owner', 'customer') NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_email (email),
    INDEX idx_role (role)
);

-- Rooms table for room listings
CREATE TABLE IF NOT EXISTS rooms (
    id INT AUTO_INCREMENT PRIMARY KEY,
    owner_email VARCHAR(100) NOT NULL,
    room_name VARCHAR(100) NOT NULL,
    location VARCHAR(200) NOT NULL,
    features TEXT, -- Comma-separated features
    description TEXT NOT NULL,
    price DECIMAL(10,2) NOT NULL,
    distance_university DECIMAL(5,2) NOT NULL, -- Distance in km
    image_path VARCHAR(255), -- Path to uploaded image
    booked_by VARCHAR(100), -- Email of customer who booked
    booking_duration INT, -- Duration in months
    booking_time TIMESTAMP NULL, -- When the room was booked
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (owner_email) REFERENCES users(email) ON DELETE CASCADE,
    FOREIGN KEY (booked_by) REFERENCES users(email) ON DELETE SET NULL,
    INDEX idx_owner_email (owner_email),
    INDEX idx_location (location),
    INDEX idx_price (price),
    INDEX idx_booked_by (booked_by),
    INDEX idx_booking_time (booking_time)
);

-- Create indexes for better performance
CREATE INDEX idx_rooms_price_range ON rooms(price, location);
CREATE INDEX idx_rooms_distance ON rooms(distance_university, location); 