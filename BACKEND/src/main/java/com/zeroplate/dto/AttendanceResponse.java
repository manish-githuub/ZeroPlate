
package com.zeroplate.dto;

import com.zeroplate.entity.MealAttendance;
import com.zeroplate.entity.AttendanceStatus;
import java.time.LocalDateTime;

public class AttendanceResponse {

    private Long id;
    private Long mealId;
    private Long studentId;
    private AttendanceStatus status;
    private Long markedBy;
    private LocalDateTime markedAt;

    public AttendanceResponse(MealAttendance attendance) {
        this.id = attendance.getId();
        this.mealId = attendance.getMeal().getId();
        this.studentId = attendance.getStudent().getId();
        this.status = attendance.getStatus();
        this.markedBy = attendance.getMarkedBy().getId();
        this.markedAt = attendance.getMarkedAt();
    }

    public Long getId() { return id; }
    public Long getMealId() { return mealId; }
    public Long getStudentId() { return studentId; }
    public AttendanceStatus getStatus() { return status; }
    public Long getMarkedBy() { return markedBy; }
    public LocalDateTime getMarkedAt() { return markedAt; }
}
