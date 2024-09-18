INSERT INTO school_schema.groups (group_name) VALUES ('AA-11');
INSERT INTO school_schema.groups (group_name) VALUES ('BB-22');

INSERT INTO school_schema.courses (course_name, course_description) VALUES ('Computer Science','IT course');
INSERT INTO school_schema.courses (course_name, course_description) VALUES ('Mathematics','algebra course');

INSERT INTO school_schema.students (student_first_name, student_last_name, group_id) VALUES ('Ivan','Ivanov',1);
INSERT INTO school_schema.students (student_first_name, student_last_name, group_id) VALUES ('Mykyta','Zemlianyi',2);
INSERT INTO school_schema.students (student_first_name, student_last_name, group_id) VALUES ('Maksym','Priymak',2);

INSERT INTO school_schema.student_courses (student_id,course_id) VALUES (1,1);
INSERT INTO school_schema.student_courses (student_id,course_id) VALUES (1,2);
INSERT INTO school_schema.student_courses (student_id,course_id) VALUES (2,1);