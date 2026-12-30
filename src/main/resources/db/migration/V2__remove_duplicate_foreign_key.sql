-- ==========================================
-- V2: Remove redundant foreign key constraint
-- ==========================================

-- Modify the existing tasks table
ALTER TABLE tasks
-- Remove only the tasks_user_id_fkey constraint
DROP CONSTRAINT tasks_user_id_fkey;
