-- ==========================================
-- V1: Create initial database tables
-- ==========================================

-- 1. Create the users table
--    id: generated always as identity
--    username: maximum 50 characters
--    email: maximum 255 characters
--    Apply the appropriate constraints
CREATE TABLE users(
	id INTEGER GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
	username VARCHAR(50) NOT NULL UNIQUE,
	email VARCHAR(255) UNIQUE
);

-- 2. Create the tasks table
--    id: generated always as identity
--    title: maximum 255 characters
--    description: unlimited text
--    completed: default false
--    user_id: nullable foreign key
CREATE TABLE tasks(
	id INTEGER GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
	title VARCHAR(255) NOT NULL,
	description TEXT,
	completed BOOLEAN NOT NULL DEFAULT FALSE,
	user_id INTEGER,

	-- 3. Add the valid_title check constraint
	CONSTRAINT valid_title CHECK(LENGTH(TRIM(title)) > 0),

	-- 4. Reproduce both existing foreign key constraints
	--    We will remove the redundant one in V2
	CONSTRAINT fk_task_user FOREIGN KEY (user_id) REFERENCES users(id),

	CONSTRAINT tasks_user_id_fkey FOREIGN KEY (user_id) REFERENCES users(id)

);

