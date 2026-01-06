CREATE TABLE attendance (
    id BIGSERIAL PRIMARY KEY,
    user_id BIGINT NOT NULL,
    date DATE NOT NULL,
    check_in_time TIMESTAMP,
    check_out_time TIMESTAMP,
    hours_worked DOUBLE PRECISION,
    status VARCHAR(50),
    is_late BOOLEAN DEFAULT false,
    notes TEXT,
    CONSTRAINT fk_attendance_user FOREIGN KEY (user_id) REFERENCES users(id),
    CONSTRAINT unique_user_date UNIQUE (user_id, date)
);
