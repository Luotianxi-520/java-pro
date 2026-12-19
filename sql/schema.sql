-- Run once in an empty MySQL 8 database.
CREATE TABLE users (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    username VARCHAR(64) NOT NULL UNIQUE,
    password_hash VARCHAR(255) NOT NULL,
    role ENUM('STUDENT', 'WORKER') NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE repair_orders (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    student_id BIGINT NOT NULL,
    building VARCHAR(100) NOT NULL,
    room VARCHAR(100) NOT NULL,
    description VARCHAR(500) NOT NULL,
    status ENUM('PENDING', 'IN_PROGRESS', 'COMPLETED') NOT NULL DEFAULT 'PENDING',
    worker_id BIGINT,
    repair_result TEXT,
    created_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    accepted_at DATETIME(6),
    completed_at DATETIME(6),
    FOREIGN KEY (student_id) REFERENCES users(id),
    FOREIGN KEY (worker_id) REFERENCES users(id),
    INDEX (student_id, id),
    INDEX (status, id),
    INDEX (worker_id, id),
    CHECK (
        (status = 'PENDING' AND worker_id IS NULL AND accepted_at IS NULL
            AND completed_at IS NULL AND repair_result IS NULL)
        OR (status = 'IN_PROGRESS' AND worker_id IS NOT NULL AND accepted_at IS NOT NULL
            AND completed_at IS NULL AND repair_result IS NULL)
        OR (status = 'COMPLETED' AND worker_id IS NOT NULL AND accepted_at IS NOT NULL
            AND completed_at IS NOT NULL AND repair_result IS NOT NULL AND CHAR_LENGTH(TRIM(repair_result)) > 0)
    )
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE repair_logs (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    order_id BIGINT NOT NULL,
    operator_id BIGINT NOT NULL,
    old_status ENUM('PENDING', 'IN_PROGRESS', 'COMPLETED'),
    new_status ENUM('PENDING', 'IN_PROGRESS', 'COMPLETED') NOT NULL,
    operated_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    FOREIGN KEY (order_id) REFERENCES repair_orders(id),
    FOREIGN KEY (operator_id) REFERENCES users(id),
    INDEX (order_id, id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
