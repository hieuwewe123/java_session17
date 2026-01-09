
CREATE DATABASE school_db;


CREATE TABLE student (
                         id SERIAL PRIMARY KEY,
                         name VARCHAR(255) NOT NULL,
                         email VARCHAR(255) UNIQUE
);

CREATE TABLE course (
                        id SERIAL PRIMARY KEY,
                        title VARCHAR(255) NOT NULL,
                        credits INT NOT NULL
);

CREATE TABLE enrollment (
                            student_id INT REFERENCES student(id) ON DELETE CASCADE,
                            course_id INT REFERENCES course(id) ON DELETE CASCADE,
                            grade DECIMAL(5,2),
                            PRIMARY KEY (student_id, course_id)
);