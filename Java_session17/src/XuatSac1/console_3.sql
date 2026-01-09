CREATE DATABASE company_db;


CREATE TABLE employee (
                          id SERIAL PRIMARY KEY,
                          name VARCHAR(255) NOT NULL,
                          department VARCHAR(255) NOT NULL,
                          salary DECIMAL(10,2) NOT NULL
);

CREATE TABLE project (
                         id SERIAL PRIMARY KEY,
                         name VARCHAR(255) NOT NULL,
                         budget DECIMAL(10,2) NOT NULL
);

CREATE TABLE assignment (
                            employee_id INT REFERENCES employee(id) ON DELETE CASCADE,
                            project_id INT REFERENCES project(id) ON DELETE CASCADE,
                            role VARCHAR(255) NOT NULL,
                            PRIMARY KEY (employee_id, project_id)
);