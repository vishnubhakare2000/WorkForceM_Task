package com.yourcompany.workforcemgmt.dto;

import java.time.LocalDate;
import java.util.List;

import com.yourcompany.workforcemgmt.model.Priority;
import com.yourcompany.workforcemgmt.model.Status; // ✅ Correct status import

public record TaskDto(
    String id,
    String title,
    Status status,
    Priority priority,
    LocalDate startDate,
    LocalDate dueDate,
    String assignedStaffId,
    String assignedStaffName,
    List<String> comments,
    List<String> activityHistory
) {}
