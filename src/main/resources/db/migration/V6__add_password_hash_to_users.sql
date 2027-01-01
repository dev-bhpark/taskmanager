-- Modify the existing users table
ALTER TABLE users
-- Add a column named password_hash
ADD password_hash
-- Use VARCHAR(255)
-- Temporarily allow NULL values
VARCHAR(255)
