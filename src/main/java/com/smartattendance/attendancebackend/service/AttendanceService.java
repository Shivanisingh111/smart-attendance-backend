package com.smartattendance.attendancebackend.service;

import com.smartattendance.attendancebackend.dto.AttendanceResponse;
import com.smartattendance.attendancebackend.dto.CheckInRequest;
import com.smartattendance.attendancebackend.dto.CheckOutRequest;
import com.smartattendance.attendancebackend.entity.Attendance;
import com.smartattendance.attendancebackend.entity.User;
import com.smartattendance.attendancebackend.repository.AttendanceRepository;
import com.smartattendance.attendancebackend.repository.UserRepository;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class AttendanceService {

    private final AttendanceRepository attendanceRepository;
    private final UserRepository userRepository;

    // Define office start time for late detection (9:30 AM)
    private static final LocalTime OFFICE_START_TIME = LocalTime.of(9, 30);

    public AttendanceService(AttendanceRepository attendanceRepository, UserRepository userRepository) {
        this.attendanceRepository = attendanceRepository;
        this.userRepository = userRepository;
    }

    public AttendanceResponse checkIn(CheckInRequest request) {
        User currentUser = getCurrentUser();
        LocalDate today = LocalDate.now();

        // Check if already checked in today
        if (attendanceRepository.findByUserAndDate(currentUser, today).isPresent()) {
            throw new RuntimeException("Already checked in today");
        }

        LocalDateTime checkInTime = LocalDateTime.now();
        boolean isLate = checkInTime.toLocalTime().isAfter(OFFICE_START_TIME);

        Attendance attendance = new Attendance();
        attendance.setUser(currentUser);
        attendance.setDate(today);
        attendance.setCheckInTime(checkInTime);
        attendance.setIsLate(isLate);
        attendance.setStatus("CHECKED_IN");
        attendance.setNotes(request.getNotes());

        Attendance saved = attendanceRepository.save(attendance);
        return mapToResponse(saved);
    }

    public AttendanceResponse checkOut(CheckOutRequest request) {
        User currentUser = getCurrentUser();
        LocalDate today = LocalDate.now();

        Attendance attendance = attendanceRepository.findByUserAndDate(currentUser, today)
                .orElseThrow(() -> new RuntimeException("No check-in found for today"));

        if (attendance.getCheckOutTime() != null) {
            throw new RuntimeException("Already checked out today");
        }

        LocalDateTime checkOutTime = LocalDateTime.now();
        attendance.setCheckOutTime(checkOutTime);

        // Calculate hours worked
        Duration duration = Duration.between(attendance.getCheckInTime(), checkOutTime);
        double hoursWorked = duration.toMinutes() / 60.0;
        attendance.setHoursWorked(Math.round(hoursWorked * 100.0) / 100.0);

        // Update status based on hours worked
        if (hoursWorked >= 8) {
            attendance.setStatus("PRESENT");
        } else if (hoursWorked >= 4) {
            attendance.setStatus("HALF_DAY");
        } else {
            attendance.setStatus("INCOMPLETE");
        }

        if (request.getNotes() != null && !request.getNotes().isEmpty()) {
            attendance.setNotes(attendance.getNotes() + " | " + request.getNotes());
        }

        Attendance saved = attendanceRepository.save(attendance);
        return mapToResponse(saved);
    }

    public AttendanceResponse getTodayAttendance() {
        User currentUser = getCurrentUser();
        LocalDate today = LocalDate.now();

        Attendance attendance = attendanceRepository.findByUserAndDate(currentUser, today)
                .orElse(null);

        return attendance != null ? mapToResponse(attendance) : null;
    }

    public List<AttendanceResponse> getAttendanceHistory(Integer days) {
        User currentUser = getCurrentUser();
        LocalDate endDate = LocalDate.now();
        LocalDate startDate = days != null ? endDate.minusDays(days) : endDate.minusDays(30);

        List<Attendance> attendances = attendanceRepository
                .findByUserAndDateBetweenOrderByDateDesc(currentUser, startDate, endDate);

        return attendances.stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    private User getCurrentUser() {
        String username = SecurityContextHolder.getContext().getAuthentication().getName();
        return userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found"));
    }

    private AttendanceResponse mapToResponse(Attendance attendance) {
        return new AttendanceResponse(
                attendance.getId(),
                attendance.getDate(),
                attendance.getCheckInTime(),
                attendance.getCheckOutTime(),
                attendance.getHoursWorked(),
                attendance.getStatus(),
                attendance.getIsLate(),
                attendance.getNotes(),
                attendance.getUser().getUsername()
        );
    }
}
