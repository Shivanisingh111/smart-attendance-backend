package com.smartattendance.attendancebackend.controller;
import com.smartattendance.attendancebackend.entity.Attendance;
import org.springframework.http.ResponseEntity;

import com.smartattendance.attendancebackend.service.AttendanceService;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/attendance")
public class AttendanceController {

    private final AttendanceService attendanceService;

    public AttendanceController(AttendanceService attendanceService) {
        this.attendanceService = attendanceService;
    }

    @PostMapping("/check-in")
    public String checkIn(Authentication authentication) {
        attendanceService.checkIn(authentication.getName());
        return "Checked in successfully";
    }

    @PostMapping("/check-out")
    public String checkOut(Authentication authentication) {
        attendanceService.checkOut(authentication.getName());
        return "Checked out successfully";
    }

    @GetMapping("/today")
    public ResponseEntity<?> getTodayAttendance(Authentication authentication) {

        String email = authentication.getName();
        Attendance attendance = attendanceService.getTodayAttendance(email);

        if (attendance == null) {
            return ResponseEntity.ok("NOT_CHECKED_IN");
        }

        return ResponseEntity.ok(attendance);
    }

}
