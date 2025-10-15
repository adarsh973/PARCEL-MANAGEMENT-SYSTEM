-- Add cancelled_date column to bookings table
ALTER TABLE bookings ADD COLUMN cancelled_date TIMESTAMP NULL;