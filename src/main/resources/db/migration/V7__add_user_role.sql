-- Modify the existing users table
ALTER TABLE users
-- Add a column named role
ADD COLUMN role VARCHAR(20)
-- Cannot be null
NOT NULL 
-- Default value 'USER'
DEFAULT 'USER'
-- Add a CHECK constraint only 'USER' and 'ADMIN'
CONSTRAINT valid_role CHECK(role IN('USER', 'ADMIN'))