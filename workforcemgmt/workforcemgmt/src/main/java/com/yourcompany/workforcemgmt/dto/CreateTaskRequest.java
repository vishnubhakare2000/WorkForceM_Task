package com.yourcompany.workforcemgmt.dto;

import java.time.LocalDate;

import com.yourcompany.workforcemgmt.model.Priority;

public record CreateTaskRequest(
    String title,
    LocalDate startDate,
    LocalDate dueDate,
    String staffId,
    String staffName,
    Priority priority
) {
    public CreateTaskRequest {
        // Validate title
        if (title == null || title.trim().isEmpty()) {
            throw new IllegalArgumentException("Title is required");
        }

        // Validate dates
        if (startDate == null || dueDate == null) {
            throw new IllegalArgumentException("Start date and due date are required");
        }

        if (dueDate.isBefore(startDate)) {
            throw new IllegalArgumentException("Due date cannot be before start date");
        }

        // staffId and staffName are optional (can be null), defaulting handled in service layer
    }
}
