package com.smartattendance.attendancebackend.repository;

import com.smartattendance.attendancebackend.entity.Attendance;
import com.smartattendance.attendancebackend.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface AttendanceRepository extends JpaRepository<Attendance, Long> {
    
    Optional<Attendance> findByUserAndDate(User user, LocalDate date);
    
    List<Attendance> findByUserOrderByDateDesc(User user);
    
    List<Attendance> findByUserAndDateBetweenOrderByDateDesc(User user, LocalDate startDate, LocalDate endDate);
    
    List<Attendance> findByDateBetween(LocalDate startDate, LocalDate endDate);
}
