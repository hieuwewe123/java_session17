CREATE DATABASE cinema_db;

CREATE TABLE movies (
                        id SERIAL PRIMARY KEY,
                        title VARCHAR(255) NOT NULL,
                        director VARCHAR(255) NOT NULL,
                        year INT NOT NULL CHECK (year >= 1888 AND year <= 2100)
);

INSERT INTO movies (title, director, year) VALUES
                                               ('The Shawshank Redemption', 'Frank Darabont', 1994),
                                               ('Inception', 'Christopher Nolan', 2010),
                                               ('Parasite', 'Bong Joon-ho', 2019);

-- 1. add_movie: Thêm phim mới, trả về ID mới
CREATE OR REPLACE FUNCTION add_movie(p_title VARCHAR, p_director VARCHAR, p_year INT)
    RETURNS INTEGER AS $$
DECLARE
    new_id INTEGER;
BEGIN
    INSERT INTO movies (title, director, year)
    VALUES (p_title, p_director, p_year)
    RETURNING id INTO new_id;

    RETURN new_id;
END;
$$ LANGUAGE plpgsql;

-- 2. list_movies: Trả về danh sách phim qua REFCURSOR
CREATE OR REPLACE FUNCTION list_movies()
    RETURNS REFCURSOR AS $$
DECLARE
    cur REFCURSOR := 'movie_cursor';
BEGIN
    OPEN cur FOR
        SELECT id, title, director, year
        FROM movies
        ORDER BY year DESC, title;
    RETURN cur;
END;
$$ LANGUAGE plpgsql;

-- 3. update_movie: Cập nhật phim theo ID, trả về TRUE nếu thành công
CREATE OR REPLACE FUNCTION update_movie(p_id INT, p_title VARCHAR, p_director VARCHAR, p_year INT)
    RETURNS BOOLEAN AS $$
BEGIN
    UPDATE movies
    SET title = p_title, director = p_director, year = p_year
    WHERE id = p_id;

    RETURN FOUND;  -- TRUE nếu có ít nhất 1 dòng bị ảnh hưởng
END;
$$ LANGUAGE plpgsql;

-- 4. delete_movie: Xóa phim theo ID, trả về TRUE nếu thành công
CREATE OR REPLACE FUNCTION delete_movie(p_id INT)
    RETURNS BOOLEAN AS $$
BEGIN
    DELETE FROM movies WHERE id = p_id;
    RETURN FOUND;
END;
$$ LANGUAGE plpgsql;