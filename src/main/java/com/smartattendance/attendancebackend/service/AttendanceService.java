package com.smartattendance.attendancebackend.service;

import com.smartattendance.attendancebackend.entity.Attendance;
import com.smartattendance.attendancebackend.entity.User;
import com.smartattendance.attendancebackend.repository.AttendanceRepository;
import com.smartattendance.attendancebackend.repository.UserRepository;
import org.springframework.stereotype.Service;
import java.time.Duration;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Service
public class AttendanceService {

    private final AttendanceRepository attendanceRepository;
    private final UserRepository userRepository;

    public AttendanceService(
            AttendanceRepository attendanceRepository,
            UserRepository userRepository
    ) {
        this.attendanceRepository = attendanceRepository;
        this.userRepository = userRepository;
    }

    public void checkIn(String email) {

        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));

        LocalDate today = LocalDate.now();

        boolean alreadyCheckedIn = attendanceRepository
                .findByUserAndDate(user, today)
                .isPresent();

        if (alreadyCheckedIn) {
            throw new RuntimeException("Already checked in today");
        }

        Attendance attendance = new Attendance();
        attendance.setUser(user);
        attendance.setDate(today);
        attendance.setCheckInTime(LocalDateTime.now());

        attendanceRepository.save(attendance);
    }

    public void checkOut(String email) {

        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));

        LocalDate today = LocalDate.now();

        Attendance attendance = attendanceRepository
                .findByUserAndDate(user, today)
                .orElseThrow(() -> new RuntimeException("No check-in found for today"));

        if (attendance.getCheckOutTime() != null) {
            throw new RuntimeException("Already checked out today");
        }

        LocalDateTime checkOutTime = LocalDateTime.now();
        attendance.setCheckOutTime(checkOutTime);

        long workingMinutes = Duration.between(
                attendance.getCheckInTime(),
                checkOutTime
        ).toMinutes();

        attendance.setWorkingMinutes(workingMinutes);

        attendanceRepository.save(attendance);
    }

    public Attendance getTodayAttendance(String email) {

        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));

        LocalDate today = LocalDate.now();

        return attendanceRepository
                .findByUserAndDate(user, today)
                .orElse(null);
    }
}
