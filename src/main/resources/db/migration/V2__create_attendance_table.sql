CREATE TABLE attendance (
                            id BIGSERIAL PRIMARY KEY,
                            user_id BIGINT NOT NULL,
                            date DATE NOT NULL,
                            check_in_time TIMESTAMP,
                            check_out_time TIMESTAMP,
                            working_minutes BIGINT,

                            CONSTRAINT fk_attendance_user
                                FOREIGN KEY (user_id)
                                    REFERENCES users(id),

                            CONSTRAINT unique_user_date
                                UNIQUE (user_id, date)
);
