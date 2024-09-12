CREATE SCHEMA IF NOT EXISTS school_schema;

CREATE TABLE school_schema.students (
    student_id SERIAL PRIMARY KEY,
    group_id INTEGER,
    student_first_name VARCHAR(25) NOT NULL,
    student_last_name VARCHAR(25) NOT NULL
);

CREATE TABLE school_schema.groups (
    group_id SERIAL PRIMARY KEY,
    group_name VARCHAR(5) NOT NULL
);

CREATE TABLE school_schema.courses (
    course_id SERIAL PRIMARY KEY,
    course_name VARCHAR(50) NOT NULL,
    course_description TEXT
);
CREATE TABLE school_schema.student_courses (
    student_id INT,
    course_id INT,
    PRIMARY KEY (student_id, course_id),
    FOREIGN KEY (student_id) REFERENCES school_schema.students(student_id)ON DELETE CASCADE,
    FOREIGN KEY (course_id) REFERENCES school_schema.courses(course_id)ON DELETE CASCADE
);

ALTER TABLE school_schema.students
    ADD CONSTRAINT fk_group
    FOREIGN KEY(group_id) REFERENCES school_schema.groups(group_id);
   
   