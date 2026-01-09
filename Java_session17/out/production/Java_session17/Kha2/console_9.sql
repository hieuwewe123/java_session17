CREATE DATABASE todo_db;

CREATE TABLE tasks (
                       id SERIAL PRIMARY KEY,
                       task_name VARCHAR(255) NOT NULL,
                       status VARCHAR(20) NOT NULL CHECK (status IN ('chưa hoàn thành', 'đã hoàn thành'))
);

INSERT INTO tasks (task_name, status) VALUES
                                          ('Học Java', 'chưa hoàn thành'),
                                          ('Làm bài tập JDBC', 'đã hoàn thành'),
                                          ('Ôn thi', 'chưa hoàn thành');

-- 1. add_task
CREATE OR REPLACE FUNCTION add_task(p_task_name VARCHAR, p_status VARCHAR)
    RETURNS INTEGER AS $$
DECLARE
    new_id INTEGER;
BEGIN
    INSERT INTO tasks (task_name, status)
    VALUES (p_task_name, p_status)
    RETURNING id INTO new_id;

    RETURN new_id;
END;
$$ LANGUAGE plpgsql;

-- 2. list_tasks - trả về refcursor
CREATE OR REPLACE FUNCTION list_tasks()
    RETURNS REFCURSOR AS $$
DECLARE
    cur REFCURSOR := 'task_cursor';
BEGIN
    OPEN cur FOR SELECT id, task_name, status FROM tasks ORDER BY id;
    RETURN cur;
END;
$$ LANGUAGE plpgsql;

-- 3. update_task_status
CREATE OR REPLACE FUNCTION update_task_status(p_id INTEGER, p_status VARCHAR)
    RETURNS BOOLEAN AS $$
BEGIN
    UPDATE tasks SET status = p_status WHERE id = p_id;
    RETURN FOUND;
END;
$$ LANGUAGE plpgsql;

-- 4. delete_task
CREATE OR REPLACE FUNCTION delete_task(p_id INTEGER)
    RETURNS BOOLEAN AS $$
BEGIN
    DELETE FROM tasks WHERE id = p_id;
    RETURN FOUND;
END;
$$ LANGUAGE plpgsql;

-- 5. search_task_by_name
CREATE OR REPLACE FUNCTION search_task_by_name(p_keyword VARCHAR)
    RETURNS REFCURSOR AS $$
DECLARE
    cur REFCURSOR := 'search_cursor';
BEGIN
    OPEN cur FOR
        SELECT id, task_name, status
        FROM tasks
        WHERE task_name ILIKE '%' || p_keyword || '%'
        ORDER BY id;
    RETURN cur;
END;
$$ LANGUAGE plpgsql;

-- 6. task_statistics
CREATE OR REPLACE FUNCTION task_statistics(
    OUT total INTEGER,
    OUT completed INTEGER,
    OUT pending INTEGER
) AS $$
BEGIN
    SELECT COUNT(*) INTO total FROM tasks;

    SELECT COUNT(*) INTO completed
    FROM tasks
    WHERE status = 'đã hoàn thành';

    pending := total - completed;
END;
$$ LANGUAGE plpgsql;