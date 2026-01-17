package com.smartattendance.attendancebackend.repository;

import com.smartattendance.attendancebackend.entity.Attendance;
import com.smartattendance.attendancebackend.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.Optional;

public interface AttendanceRepository extends JpaRepository<Attendance, Long> {

    Optional<Attendance> findByUserAndDate(User user, LocalDate date);
}
