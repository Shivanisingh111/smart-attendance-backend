package com.smartattendance.attendancebackend.controller;

import com.smartattendance.attendancebackend.dto.AttendanceResponse;
import com.smartattendance.attendancebackend.dto.CheckInRequest;
import com.smartattendance.attendancebackend.dto.CheckOutRequest;
import com.smartattendance.attendancebackend.service.AttendanceService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/attendance")
@CrossOrigin(origins = "*")
public class AttendanceController {

    private final AttendanceService attendanceService;

    public AttendanceController(AttendanceService attendanceService) {
        this.attendanceService = attendanceService;
    }

    @PostMapping("/check-in")
    public ResponseEntity<AttendanceResponse> checkIn(@RequestBody(required = false) CheckInRequest request) {
        if (request == null) {
            request = new CheckInRequest();
        }
        AttendanceResponse response = attendanceService.checkIn(request);
        return ResponseEntity.ok(response);
    }

    @PostMapping("/check-out")
    public ResponseEntity<AttendanceResponse> checkOut(@RequestBody(required = false) CheckOutRequest request) {
        if (request == null) {
            request = new CheckOutRequest();
        }
        AttendanceResponse response = attendanceService.checkOut(request);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/today")
    public ResponseEntity<AttendanceResponse> getTodayAttendance() {
        AttendanceResponse response = attendanceService.getTodayAttendance();
        if (response == null) {
            return ResponseEntity.ok(null);
        }
        return ResponseEntity.ok(response);
    }

    @GetMapping("/history")
    public ResponseEntity<List<AttendanceResponse>> getAttendanceHistory(
            @RequestParam(required = false) Integer days) {
        List<AttendanceResponse> history = attendanceService.getAttendanceHistory(days);
        return ResponseEntity.ok(history);
    }
}
