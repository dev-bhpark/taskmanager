-- ==========================================
-- V3: Grant application privileges
-- ==========================================

-- Grant SELECT, INSERT, UPDATE, DELETE
-- on the tasks table to taskmanager_app

GRANT SELECT, INSERT, UPDATE, DELETE
ON TABLE public.tasks
TO taskmanager_app;
-- Do not grant privileges on flyway_schema_history

-- Do not grant schema modification privileges
