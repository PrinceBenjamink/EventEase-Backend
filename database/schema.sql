-- EventEase 2.0 - MySQL 8.0 Schema Reference (For AWS RDS Initialization)
CREATE DATABASE IF NOT EXISTS eventease_db CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE eventease_db;

CREATE TABLE IF NOT EXISTS users (
    id VARCHAR(64) PRIMARY KEY,
    name VARCHAR(120) NOT NULL,
    email VARCHAR(150) NOT NULL UNIQUE,
    password VARCHAR(255) NOT NULL,
    role VARCHAR(40) NOT NULL,
    designation VARCHAR(120),
    department VARCHAR(120),
    year VARCHAR(30),
    register_number VARCHAR(20),
    staff_id VARCHAR(50),
    assigned_gate VARCHAR(120),
    assigned_station VARCHAR(120),
    phone VARCHAR(30),
    experience VARCHAR(500),
    status VARCHAR(30) NOT NULL,
    rejection_reason VARCHAR(500),
    registered_at VARCHAR(30),
    avatar VARCHAR(500),
    INDEX idx_user_role (role)
);

CREATE TABLE IF NOT EXISTS user_assigned_main_events (
    user_id VARCHAR(64) NOT NULL,
    main_event_id VARCHAR(255),
    CONSTRAINT fk_uame_user FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
);

CREATE TABLE IF NOT EXISTS venues (
    id VARCHAR(64) PRIMARY KEY,
    name VARCHAR(150) NOT NULL,
    type VARCHAR(60) NOT NULL,
    building VARCHAR(120) NOT NULL,
    floor VARCHAR(50),
    capacity INT NOT NULL,
    description TEXT,
    image VARCHAR(500),
    status VARCHAR(30) NOT NULL
);

CREATE TABLE IF NOT EXISTS venue_facilities (
    venue_id VARCHAR(64) NOT NULL,
    facility VARCHAR(255),
    CONSTRAINT fk_vf_venue FOREIGN KEY (venue_id) REFERENCES venues(id) ON DELETE CASCADE
);

CREATE TABLE IF NOT EXISTS main_events (
    id VARCHAR(64) PRIMARY KEY,
    name VARCHAR(200) NOT NULL,
    category VARCHAR(80) NOT NULL,
    description TEXT,
    banner VARCHAR(500),
    start_date VARCHAR(20) NOT NULL,
    end_date VARCHAR(20) NOT NULL,
    registration_start_date VARCHAR(20),
    registration_deadline VARCHAR(20),
    location VARCHAR(250),
    contact_email VARCHAR(120),
    contact_phone VARCHAR(30),
    capacity INT NOT NULL,
    registered_count INT NOT NULL DEFAULT 0,
    rules TEXT,
    status VARCHAR(30) NOT NULL,
    food_distribution_eligible BOOLEAN NOT NULL DEFAULT TRUE,
    created_at VARCHAR(20)
);

CREATE TABLE IF NOT EXISTS main_event_managers (
    main_event_id VARCHAR(64) NOT NULL,
    manager_id VARCHAR(255),
    CONSTRAINT fk_mem_event FOREIGN KEY (main_event_id) REFERENCES main_events(id) ON DELETE CASCADE
);

CREATE TABLE IF NOT EXISTS sub_events (
    id VARCHAR(64) PRIMARY KEY,
    parent_main_event_id VARCHAR(64) NOT NULL,
    parent_main_event_name VARCHAR(200),
    name VARCHAR(200) NOT NULL,
    category VARCHAR(80) NOT NULL,
    description TEXT,
    banner VARCHAR(500),
    event_date VARCHAR(20),
    start_time VARCHAR(10),
    end_time VARCHAR(10),
    venue_id VARCHAR(64),
    venue_name VARCHAR(150),
    venue_status VARCHAR(30) NOT NULL,
    assigned_manager_id VARCHAR(64),
    assigned_manager_name VARCHAR(120),
    participation_type VARCHAR(30),
    team_size VARCHAR(50),
    max_participants INT NOT NULL,
    registered_count INT NOT NULL DEFAULT 0,
    rules TEXT,
    registration_deadline VARCHAR(20),
    status VARCHAR(30) NOT NULL,
    attendance_session_code VARCHAR(50),
    INDEX idx_subevent_main (parent_main_event_id)
);

CREATE TABLE IF NOT EXISTS venue_requests (
    id VARCHAR(64) PRIMARY KEY,
    sub_event_id VARCHAR(64),
    sub_event_name VARCHAR(200),
    main_event_id VARCHAR(64),
    venue_id VARCHAR(64) NOT NULL,
    venue_name VARCHAR(150),
    manager_id VARCHAR(64),
    manager_name VARCHAR(120),
    requester_id VARCHAR(64),
    requester_name VARCHAR(120),
    date VARCHAR(20) NOT NULL,
    start_time VARCHAR(10) NOT NULL,
    end_time VARCHAR(10) NOT NULL,
    expected_participants INT,
    purpose TEXT,
    requirements TEXT,
    status VARCHAR(30) NOT NULL,
    approved_by VARCHAR(120),
    approval_date VARCHAR(20),
    rejection_reason VARCHAR(500),
    created_at VARCHAR(20),
    INDEX idx_vr_venue_date (venue_id, date)
);

CREATE TABLE IF NOT EXISTS main_registrations (
    id VARCHAR(64) PRIMARY KEY,
    main_event_id VARCHAR(64) NOT NULL,
    main_event_name VARCHAR(200),
    student_id VARCHAR(64) NOT NULL,
    student_name VARCHAR(120) NOT NULL,
    register_number VARCHAR(20) NOT NULL,
    department VARCHAR(120),
    year VARCHAR(30),
    email VARCHAR(150),
    phone VARCHAR(30),
    entry_ticket_id VARCHAR(64) NOT NULL UNIQUE,
    registration_status VARCHAR(30) NOT NULL,
    entry_status VARCHAR(30) NOT NULL,
    entry_timestamp VARCHAR(40),
    entry_staff_name VARCHAR(120),
    food_status VARCHAR(30) NOT NULL,
    food_collected_at VARCHAR(40),
    food_staff_name VARCHAR(120),
    registration_date VARCHAR(20),
    INDEX idx_mreg_regno (register_number),
    INDEX idx_mreg_student_event (student_id, main_event_id)
);

CREATE TABLE IF NOT EXISTS sub_registrations (
    id VARCHAR(64) PRIMARY KEY,
    parent_main_event_id VARCHAR(64) NOT NULL,
    sub_event_id VARCHAR(64) NOT NULL,
    sub_event_name VARCHAR(200),
    venue_name VARCHAR(150),
    event_date VARCHAR(20),
    student_id VARCHAR(64) NOT NULL,
    student_name VARCHAR(120) NOT NULL,
    register_number VARCHAR(20) NOT NULL,
    department VARCHAR(120),
    email VARCHAR(150),
    ticket_id VARCHAR(64) NOT NULL UNIQUE,
    registration_status VARCHAR(30) NOT NULL,
    attendance_status VARCHAR(30) NOT NULL,
    attended_at VARCHAR(40),
    registered_date VARCHAR(20),
    INDEX idx_sreg_sub_student (sub_event_id, student_id)
);

CREATE TABLE IF NOT EXISTS entry_logs (
    id VARCHAR(64) PRIMARY KEY,
    ticket_id VARCHAR(64) NOT NULL,
    student_name VARCHAR(120) NOT NULL,
    register_number VARCHAR(20) NOT NULL,
    main_event VARCHAR(200),
    timestamp VARCHAR(40),
    status VARCHAR(40),
    staff_name VARCHAR(120)
);

CREATE TABLE IF NOT EXISTS food_logs (
    id VARCHAR(64) PRIMARY KEY,
    ticket_id VARCHAR(64) NOT NULL,
    student_name VARCHAR(120) NOT NULL,
    register_number VARCHAR(20) NOT NULL,
    timestamp VARCHAR(40),
    status VARCHAR(40),
    staff_name VARCHAR(120)
);

CREATE TABLE IF NOT EXISTS notifications (
    id VARCHAR(64) PRIMARY KEY,
    title VARCHAR(180) NOT NULL,
    message TEXT,
    time VARCHAR(40),
    type VARCHAR(30),
    role VARCHAR(40),
    is_read BOOLEAN NOT NULL DEFAULT FALSE
);
