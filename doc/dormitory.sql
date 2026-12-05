CREATE DATABASE IF NOT EXISTS dormitory DEFAULT CHARSET utf8mb4;

USE dormitory;

CREATE TABLE admin (
    username VARCHAR(50) NOT NULL PRIMARY KEY,
    password VARCHAR(255) NOT NULL,
    name VARCHAR(50),
    gender VARCHAR(10),
    age INT NOT NULL DEFAULT 0,
    phone_num VARCHAR(20),
    email VARCHAR(100),
    avatar VARCHAR(255)
);

CREATE TABLE student (
    username VARCHAR(50) NOT NULL PRIMARY KEY,
    password VARCHAR(255) NOT NULL,
    name VARCHAR(50),
    age INT NOT NULL DEFAULT 0,
    gender VARCHAR(10),
    phone_num VARCHAR(20),
    email VARCHAR(100),
    avatar VARCHAR(255)
);

CREATE TABLE dorm_build (
    id INT NOT NULL AUTO_INCREMENT PRIMARY KEY,
    dormbuild_id INT NOT NULL,
    dormbuild_name VARCHAR(100),
    dormbuild_detail VARCHAR(500)
);

CREATE TABLE dorm_room (
    dormroom_id INT NOT NULL PRIMARY KEY,
    dormbuild_id INT NOT NULL,
    floor_num INT NOT NULL DEFAULT 0,
    max_capacity INT NOT NULL DEFAULT 4,
    current_capacity INT NOT NULL DEFAULT 0,
    first_bed VARCHAR(50) DEFAULT NULL,
    second_bed VARCHAR(50) DEFAULT NULL,
    third_bed VARCHAR(50) DEFAULT NULL,
    fourth_bed VARCHAR(50) DEFAULT NULL
);

CREATE TABLE dorm_manager (
    username VARCHAR(50) NOT NULL PRIMARY KEY,
    password VARCHAR(255) NOT NULL,
    dormbuild_id INT NOT NULL DEFAULT 0,
    name VARCHAR(50),
    gender VARCHAR(10),
    age INT NOT NULL DEFAULT 0,
    phone_num VARCHAR(20),
    email VARCHAR(100),
    avatar VARCHAR(255)
);

CREATE TABLE adjust_room (
    id INT NOT NULL AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(50) NOT NULL,
    name VARCHAR(50),
    currentroom_id INT NOT NULL DEFAULT 0,
    currentbed_id INT NOT NULL DEFAULT 0,
    towardsroom_id INT NOT NULL DEFAULT 0,
    towardsbed_id INT NOT NULL DEFAULT 0,
    state VARCHAR(20),
    apply_time VARCHAR(50),
    finish_time VARCHAR(50)
);

CREATE TABLE notice (
    id INT NOT NULL AUTO_INCREMENT PRIMARY KEY,
    title VARCHAR(200) NOT NULL,
    content TEXT,
    author VARCHAR(50),
    release_time VARCHAR(50)
);

CREATE TABLE forum_post (
    id INT NOT NULL AUTO_INCREMENT PRIMARY KEY,
    title VARCHAR(200) NOT NULL,
    content TEXT NOT NULL,
    category VARCHAR(20) NOT NULL,
    image VARCHAR(255),
    author_username VARCHAR(50) NOT NULL,
    author_name VARCHAR(50),
    create_time VARCHAR(50),
    update_time VARCHAR(50),
    deleted INT NOT NULL DEFAULT 0
);

CREATE TABLE forum_comment (
    id INT NOT NULL AUTO_INCREMENT PRIMARY KEY,
    post_id INT NOT NULL,
    content TEXT NOT NULL,
    author_username VARCHAR(50) NOT NULL,
    author_name VARCHAR(50),
    create_time VARCHAR(50),
    deleted INT NOT NULL DEFAULT 0
);

CREATE TABLE repair (
    id INT NOT NULL PRIMARY KEY,
    repairer VARCHAR(50) NOT NULL,
    dormbuild_id INT NOT NULL DEFAULT 0,
    dormroom_id INT NOT NULL DEFAULT 0,
    title VARCHAR(200) NOT NULL,
    content TEXT,
    state VARCHAR(20),
    order_buildtime VARCHAR(50),
    order_finishtime VARCHAR(50),
    ai_request_id VARCHAR(64),
    ai_assisted TINYINT NOT NULL DEFAULT 0,
    ai_category VARCHAR(32),
    ai_urgency VARCHAR(32),
    ai_department VARCHAR(32),
    human_confirmed_by VARCHAR(50),
    human_confirmed_at VARCHAR(50),
    UNIQUE KEY uk_repair_ai_request_id (ai_request_id)
);

CREATE TABLE ai_repair_request (
    request_id VARCHAR(64) NOT NULL PRIMARY KEY,
    applicant_username VARCHAR(50) NOT NULL,
    applicant_name VARCHAR(50) NOT NULL,
    dormbuild_id INT NOT NULL,
    dormroom_id INT NOT NULL,
    title VARCHAR(200) NOT NULL,
    content TEXT NOT NULL,
    category VARCHAR(32),
    urgency VARCHAR(32),
    confidence DOUBLE,
    department VARCHAR(32),
    department_name VARCHAR(50),
    recommended_actions TEXT,
    review_reasons TEXT,
    sources TEXT,
    ai_status VARCHAR(32),
    status VARCHAR(32) NOT NULL,
    created_at VARCHAR(50) NOT NULL,
    reviewed_by VARCHAR(50),
    reviewed_at VARCHAR(50),
    operator_comment VARCHAR(500),
    repair_id INT,
    INDEX idx_ai_repair_pending (status, dormbuild_id, created_at),
    INDEX idx_ai_repair_applicant (applicant_username, created_at)
);

CREATE TABLE visitor (
    id INT NOT NULL AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(50) NOT NULL,
    gender VARCHAR(10),
    phone_num VARCHAR(20),
    origin_city VARCHAR(100),
    visit_time VARCHAR(50),
    content VARCHAR(500),
    dormbuild_id INT,
    dormroom_id INT,
    registrar VARCHAR(50),
    INDEX idx_visitor_build_time (dormbuild_id, visit_time)
);

CREATE TABLE utility_usage (
    id INT NOT NULL AUTO_INCREMENT PRIMARY KEY,
    dormroom_id INT NOT NULL,
    dormbuild_id INT NOT NULL,
    electric_usage DECIMAL(10, 2) NOT NULL DEFAULT 0.00,
    water_usage DECIMAL(10, 2) NOT NULL DEFAULT 0.00,
    collect_time VARCHAR(50),
    collect_source VARCHAR(20)
);

CREATE TABLE utility_alert (
    id INT NOT NULL AUTO_INCREMENT PRIMARY KEY,
    dormroom_id INT NOT NULL,
    dormbuild_id INT NOT NULL,
    alert_type VARCHAR(20) NOT NULL,
    trigger_value DECIMAL(10, 2) NOT NULL DEFAULT 0.00,
    limit_value DECIMAL(10, 2) NOT NULL DEFAULT 0.00,
    status VARCHAR(20) NOT NULL,
    create_time VARCHAR(50),
    handle_time VARCHAR(50)
);

CREATE TABLE utility_config (
    id INT NOT NULL PRIMARY KEY,
    electric_limit DECIMAL(10, 2) NOT NULL DEFAULT 80.00,
    water_limit DECIMAL(10, 2) NOT NULL DEFAULT 20.00,
    update_time VARCHAR(50)
);

CREATE TABLE student_return_record (
    id INT NOT NULL AUTO_INCREMENT PRIMARY KEY,
    student_username VARCHAR(50) NOT NULL,
    student_name VARCHAR(50),
    dormbuild_id INT NOT NULL,
    dormroom_id INT NOT NULL,
    return_time VARCHAR(50) NOT NULL,
    is_late INT NOT NULL DEFAULT 0,
    registrar VARCHAR(50),
    remark VARCHAR(500)
);

CREATE TABLE late_return_alert (
    id INT NOT NULL AUTO_INCREMENT PRIMARY KEY,
    return_record_id INT NOT NULL,
    student_username VARCHAR(50) NOT NULL,
    student_name VARCHAR(50),
    dormbuild_id INT NOT NULL,
    dormroom_id INT NOT NULL,
    return_time VARCHAR(50) NOT NULL,
    status VARCHAR(20) NOT NULL,
    create_time VARCHAR(50),
    handle_time VARCHAR(50)
);

CREATE TABLE large_item_record (
    id INT NOT NULL AUTO_INCREMENT PRIMARY KEY,
    student_username VARCHAR(50) NOT NULL,
    student_name VARCHAR(50),
    dormbuild_id INT NOT NULL,
    dormroom_id INT NOT NULL,
    item_name VARCHAR(100) NOT NULL,
    direction VARCHAR(10) NOT NULL,
    register_time VARCHAR(50) NOT NULL,
    registrar VARCHAR(50),
    remark VARCHAR(500)
);

SOURCE Dormitory_business/src/main/resources/seed.sql;
