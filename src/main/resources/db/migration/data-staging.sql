-- PERSONS (With BCrypt)
INSERT INTO university.users (id, first_name, last_name, email, password, role)
VALUES (1, 'John', 'Doe', 'john.doe@university.ua', '$2a$12$aHj0GI9q9nAtMJkMDRtBJuKrm7f/3Dk6Ef/s0qYhV4HAHBIXc3FMe',
        'TEACHER'),
       (2, 'Jane', 'Smith', 'jane.smith@university.ua', '$2a$12$25ljRhuinyIvR1u2MMs4KOqpbgYbPmcY5MlbZsW96NOpk9z0BZ3Wa',
        'TEACHER'),
       (3, 'Bob', 'Johnson', 'bob.johnson@university.ua',
        '$2a$12$v1TAt34ukhrg7k9YCqtgg..iGOa7uu6Nn6XoHGDY475mW0y8bHW/G', 'TEACHER'),
       (4, 'Alice', 'Brown', 'alice.brown@university.ua',
        '$2a$12$AUkJheaeHxF6k.IWtg76YebAa6iiDwb12d7eEkm9D3aGd1YAjYM2W', 'STUDENT'),
       (5, 'Charlie', 'Wilson', 'charlie.wilson@university.ua',
        '$2a$12$AmVBaTQWJfgawR7niIReheKWBFqhWbm.PpRRwX8mC0TsHe7btsLbq', 'STUDENT'),
       (6, 'Michael', 'Duglas', 'michael.duglas@university.ua',
        '$2a$12$14a2bw5xuG9gv7aDyUKzBu/slyYs8lYDuKKLAskSx0dRY2H99/37i', 'ADMIN');

-- password123
-- password456
-- password789
-- passwordabc
-- passworddef
-- password000

-- FACULTIES
INSERT INTO university.faculties (faculty_name)
VALUES ('IT Faculty'),
       ('Engineering Faculty'),
       ('Business Faculty');

-- DEPARTMENTS
INSERT INTO university.departments (department_name, faculty_id)
VALUES ('Computer Science', 1),
       ('Information Systems', 1),
       ('Mechanical Engineering', 2),
       ('Civil Engineering', 2),
       ('Management', 3),
       ('Finance', 3);

-- TEACHERS
INSERT INTO university.teachers (id, position, department_id)
VALUES (1, 'Professor', 1),
       (2, 'Associate Professor', 1),
       (3, 'Assistant Professor', 2);

-- GROUPS
INSERT INTO university.groups (group_name, faculty_id)
VALUES ('CS-101', 1),
       ('CS-102', 1),
       ('IS-201', 1),
       ('ME-301', 2),
       ('CE-401', 2);

-- STUDENTS
INSERT INTO university.students (id, grade_year, group_id)
VALUES (4, 1, 1),
       (5, 1, 1);

-- SUBJECTS
INSERT INTO university.subjects (subject_name, credits)
VALUES ('Mathematics', 5),
       ('Physics', 4),
       ('Programming', 6),
       ('Database Systems', 5),
       ('Data Structures', 4),
       ('Software Engineering', 6);

-- ROOMS
INSERT INTO university.rooms (room_number, capacity)
VALUES (101, 30),
       (102, 25),
       (201, 40),
       (202, 35),
       (301, 50);

-- SCHEDULES
INSERT INTO university.schedules (semester, academic_year)
VALUES (1, 2025),
       (2, 2025);

-- TIME SLOTS
INSERT INTO university.time_slots (day_of_week, start_time, end_time, date, is_recurring, recurrence_type,
                                   recurrence_interval, end_date, schedule_id)
VALUES ('MONDAY', '09:00:00', '10:30:00', '2025-06-25', true, 'WEEKLY', 1, '2025-12-25', 1),
       ('TUESDAY', '10:45:00', '12:15:00', '2025-06-26', true, 'WEEKLY', 1, '2025-12-26', 1),
       ('WEDNESDAY', '14:00:00', '15:30:00', '2025-06-27', true, 'WEEKLY', 1, '2025-12-27', 1),
       ('THURSDAY', '09:00:00', '10:30:00', '2025-06-28', true, 'WEEKLY', 1, '2025-12-28', 1),
       ('FRIDAY', '15:45:00', '17:15:00', '2025-06-29', true, 'WEEKLY', 1, '2025-12-29', 1);

-- MANY-TO-MANY RELATIONSHIPS

-- GROUPS-SUBJECTS
INSERT INTO university.groups_subjects (group_id, subject_id)
VALUES (1, 1),
       (1, 2),
       (1, 3),
       (2, 1),
       (2, 3),
       (2, 4),
       (3, 2),
       (3, 4),
       (3, 5);

-- TEACHERS-SUBJECTS
INSERT INTO university.teachers_subjects (teacher_id, subject_id)
VALUES (1, 1),
       (1, 3),
       (2, 2),
       (2, 4),
       (3, 5),
       (3, 6);

-- STUDENTS-SUBJECTS
INSERT INTO university.students_subjects (student_id, subject_id)
VALUES (4, 1),
       (4, 2),
       (4, 3),
       (5, 1),
       (5, 3),
       (5, 4);

-- CLASS SESSIONS
INSERT INTO university.class_sessions (session_type, subject_id, teacher_id, group_id, room_id, time_slot_id)
VALUES ('LECTURE', 1, 1, 1, 1, 1), -- Mathematics, Teacher 1, Group 1, Room 1, Monday
       ('SEMINAR', 2, 2, 1, 2, 2), -- Physics, Teacher 2, Group 1, Room 2, Tuesday
       ('LAB', 3, 1, 1, 3, 3),     -- Programming, Teacher 1, Group 1, Room 3, Wednesday
       ('LECTURE', 3, 1, 2, 4, 4), -- Programming, Teacher 1, Group 2, Room 4, Thursday
       ('LECTURE', 4, 2, 3, 5, 5); -- Database Systems, Teacher 2, Group 3, Room 5, Friday