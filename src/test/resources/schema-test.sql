DROP SCHEMA IF EXISTS university CASCADE;
CREATE SCHEMA university;

-- TABLES CREATING
CREATE TABLE university.users
(
    id         bigint                            NOT NULL,
    first_name text COLLATE pg_catalog."default" NOT NULL,
    last_name  text COLLATE pg_catalog."default" NOT NULL,
    email      text COLLATE pg_catalog."default" NOT NULL,
    password   text COLLATE pg_catalog."default" NOT NULL,
    role       text COLLATE pg_catalog."default" NOT NULL,
    CONSTRAINT user_pkey PRIMARY KEY (id),
    CONSTRAINT email_unique UNIQUE (email)
);

CREATE TABLE university.faculties
(
    faculty_id   integer                           NOT NULL GENERATED ALWAYS AS IDENTITY ( INCREMENT 1 START 1 MINVALUE 1 MAXVALUE 2147483647 CACHE 1 ),
    faculty_name text COLLATE pg_catalog."default" NOT NULL,
    CONSTRAINT faculty_pkey PRIMARY KEY (faculty_id)
);

CREATE TABLE university.groups
(
    group_id   integer                           NOT NULL GENERATED ALWAYS AS IDENTITY ( INCREMENT 1 START 1 MINVALUE 1 MAXVALUE 2147483647 CACHE 1 ),
    group_name text COLLATE pg_catalog."default" NOT NULL,
    faculty_id integer                           NOT NULL,
    CONSTRAINT group_pkey PRIMARY KEY (group_id),
    CONSTRAINT faculty_id FOREIGN KEY (faculty_id)
        REFERENCES university.faculties (faculty_id) MATCH SIMPLE
        ON UPDATE NO ACTION
        ON DELETE NO ACTION
);

CREATE TABLE university.departments
(
    department_id   integer                           NOT NULL GENERATED ALWAYS AS IDENTITY ( INCREMENT 1 START 1 MINVALUE 1 MAXVALUE 2147483647 CACHE 1 ),
    department_name text COLLATE pg_catalog."default" NOT NULL,
    faculty_id      integer                           NOT NULL,
    CONSTRAINT department_pkey PRIMARY KEY (department_id),
    CONSTRAINT department_faculty_id_fkey FOREIGN KEY (faculty_id)
        REFERENCES university.faculties (faculty_id) MATCH SIMPLE
        ON UPDATE NO ACTION
        ON DELETE NO ACTION
);

CREATE TABLE university.students
(
    id         bigint  NOT NULL,
    grade_year integer NOT NULL,
    group_id   integer,
    CONSTRAINT student_pkey PRIMARY KEY (id),
    CONSTRAINT student_group_id_fkey FOREIGN KEY (group_id)
        REFERENCES university.groups (group_id) MATCH SIMPLE
        ON UPDATE NO ACTION
        ON DELETE NO ACTION,
    CONSTRAINT student_id_fkey FOREIGN KEY (id)
        REFERENCES university.users (id) MATCH SIMPLE
        ON UPDATE CASCADE
        ON DELETE CASCADE
);

CREATE TABLE university.teachers
(
    id            bigint NOT NULL,
    position      text COLLATE pg_catalog."default",
    department_id integer,
    CONSTRAINT teacher_pkey PRIMARY KEY (id),
    CONSTRAINT teacher_department_id_fkey FOREIGN KEY (department_id)
        REFERENCES university.departments (department_id) MATCH SIMPLE
        ON UPDATE NO ACTION
        ON DELETE NO ACTION,
    CONSTRAINT teacher_id_fkey FOREIGN KEY (id)
        REFERENCES university.users (id) MATCH SIMPLE
        ON UPDATE CASCADE
        ON DELETE CASCADE
);

CREATE TABLE university.rooms
(
    room_id     integer NOT NULL GENERATED ALWAYS AS IDENTITY ( INCREMENT 1 START 1 MINVALUE 1 MAXVALUE 2147483647 CACHE 1 ),
    room_number integer NOT NULL,
    capacity    integer NOT NULL,
    CONSTRAINT room_pkey PRIMARY KEY (room_id)
);

CREATE TABLE university.subjects
(
    subject_id   integer                           NOT NULL GENERATED ALWAYS AS IDENTITY ( INCREMENT 1 START 1 MINVALUE 1 MAXVALUE 2147483647 CACHE 1 ),
    subject_name text COLLATE pg_catalog."default" NOT NULL,
    credits      integer                           NOT NULL,
    CONSTRAINT subject_pkey PRIMARY KEY (subject_id)
);

CREATE TABLE university.class_sessions
(
    session_id   integer                           NOT NULL GENERATED ALWAYS AS IDENTITY ( INCREMENT 1 START 1 MINVALUE 1 MAXVALUE 2147483647 CACHE 1 ),
    session_type text COLLATE pg_catalog."default" NOT NULL,
    subject_id   integer                           NOT NULL,
    teacher_id   bigint,
    group_id     integer                           NOT NULL,
    room_id      integer                           NOT NULL,
    start_time          time without time zone NOT NULL,
    end_time            time without time zone NOT NULL,
    date                date                              NOT NULL,
    is_recurring        boolean                           NOT NULL,
    recurrence_type     text COLLATE pg_catalog."default" NOT NULL,
    recurrence_interval integer                           NOT NULL,
    end_date            date                              NOT NULL,
    CONSTRAINT class_session_pkey PRIMARY KEY (session_id),
    CONSTRAINT class_session_group_id_fkey FOREIGN KEY (group_id)
        REFERENCES university.groups (group_id) MATCH SIMPLE
        ON UPDATE NO ACTION
        ON DELETE NO ACTION,
    CONSTRAINT class_session_room_id_fkey FOREIGN KEY (room_id)
        REFERENCES university.rooms (room_id) MATCH SIMPLE
        ON UPDATE NO ACTION
        ON DELETE NO ACTION,
    CONSTRAINT class_session_subject_id_fkey FOREIGN KEY (subject_id)
        REFERENCES university.subjects (subject_id) MATCH SIMPLE
        ON UPDATE NO ACTION
        ON DELETE NO ACTION,
    CONSTRAINT class_session_teacher_id_fkey FOREIGN KEY (teacher_id)
        REFERENCES university.teachers (id) MATCH SIMPLE
        ON UPDATE CASCADE
        ON DELETE CASCADE
);

CREATE TABLE university.groups_subjects
(
    group_id   integer NOT NULL,
    subject_id integer NOT NULL,
    CONSTRAINT groups_subjects_group_id_fkey FOREIGN KEY (group_id)
        REFERENCES university.groups (group_id) MATCH SIMPLE
        ON UPDATE NO ACTION
        ON DELETE NO ACTION,
    CONSTRAINT groups_subjects_subject_id_fkey FOREIGN KEY (subject_id)
        REFERENCES university.subjects (subject_id) MATCH SIMPLE
        ON UPDATE NO ACTION
        ON DELETE NO ACTION
);

CREATE TABLE university.students_subjects
(
    student_id bigint  NOT NULL,
    subject_id integer NOT NULL,
    CONSTRAINT students_subjects_student_id_fkey FOREIGN KEY (student_id)
        REFERENCES university.students (id) MATCH SIMPLE
        ON UPDATE CASCADE
        ON DELETE CASCADE,
    CONSTRAINT students_subjects_subject_id_fkey FOREIGN KEY (subject_id)
        REFERENCES university.subjects (subject_id) MATCH SIMPLE
        ON UPDATE NO ACTION
        ON DELETE NO ACTION
);

CREATE TABLE university.teachers_subjects
(
    teacher_id bigint  NOT NULL,
    subject_id integer NOT NULL,
    CONSTRAINT teachers_subjects_subject_id_fkey FOREIGN KEY (subject_id)
        REFERENCES university.subjects (subject_id) MATCH SIMPLE
        ON UPDATE NO ACTION
        ON DELETE NO ACTION,
    CONSTRAINT teachers_subjects_teacher_id_fkey FOREIGN KEY (teacher_id)
        REFERENCES university.teachers (id) MATCH SIMPLE
        ON UPDATE CASCADE
        ON DELETE CASCADE
);

-- THE TABLE OWNER SETTING
ALTER TABLE IF EXISTS university.users OWNER to postgres;
ALTER TABLE IF EXISTS university.faculties OWNER to postgres;
ALTER TABLE IF EXISTS university.groups OWNER to postgres;
ALTER TABLE IF EXISTS university.departments OWNER to postgres;
ALTER TABLE IF EXISTS university.students OWNER to postgres;
ALTER TABLE IF EXISTS university.teachers OWNER to postgres;
ALTER TABLE IF EXISTS university.rooms OWNER to postgres;
ALTER TABLE IF EXISTS university.subjects OWNER to postgres;
ALTER TABLE IF EXISTS university.class_sessions OWNER to postgres;
ALTER TABLE IF EXISTS university.groups_subjects OWNER to postgres;
ALTER TABLE IF EXISTS university.students_subjects OWNER to postgres;
ALTER TABLE IF EXISTS university.teachers_subjects OWNER to postgres;
