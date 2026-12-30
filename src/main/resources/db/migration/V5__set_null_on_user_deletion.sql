-- 1. Remove the existing foreign key constraint
ALTER TABLE tasks
DROP CONSTRAINT fk_task_user;

-- 2. Add a foreign key constraint with the same name
ALTER TABLE tasks
ADD CONSTRAINT fk_task_user

-- 3. Reference users(id) from tasks(user_id)
FOREIGN KEY (user_id) REFERENCES users(id)

-- 4. Apply ON DELETE SET NULL
ON DELETE SET NULL;

