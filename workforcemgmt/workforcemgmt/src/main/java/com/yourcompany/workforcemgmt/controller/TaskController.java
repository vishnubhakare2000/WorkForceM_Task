package com.yourcompany.workforcemgmt.controller;

import com.yourcompany.workforcemgmt.dto.CreateTaskRequest;
import com.yourcompany.workforcemgmt.dto.TaskDto;
import com.yourcompany.workforcemgmt.model.Priority;
import com.yourcompany.workforcemgmt.model.Task;
import com.yourcompany.workforcemgmt.service.TaskService;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/tasks")
public class TaskController {

    private final TaskService service;

    public TaskController(TaskService service) {
        this.service = service;
    }

    // Manual DTO Mapper
    private TaskDto mapToDto(Task task) {
        return new TaskDto(
                task.getId(),
                task.getTitle(),
                task.getStatus(),
                task.getPriority(),
                task.getStartDate(),
                task.getDueDate(),
                task.getAssignedStaff() != null ? task.getAssignedStaff().getId() : null,
                task.getAssignedStaff() != null ? task.getAssignedStaff().getName() : null,
                task.getComments(),
                task.getActivityHistory()
        );
    }

    @PostMapping
    public TaskDto createTask(@RequestBody CreateTaskRequest request) {
        return mapToDto(service.createTask(request));
    }

    @GetMapping
    public List<TaskDto> getTasks(
            @RequestParam("from") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @RequestParam("to") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to) {
        return service.getTasks(from, to).stream().map(this::mapToDto).collect(Collectors.toList());
    }

   
    @PatchMapping("/{id}/reassign")
    public TaskDto reassignTask(
            @PathVariable("id") String id,
            @RequestParam("newStaffId") String newStaffId,
            @RequestParam("newStaffName") String newStaffName) {
        return mapToDto(service.reassignTask(id, newStaffId, newStaffName));
    }

    @PatchMapping("/{id}/priority")
    public TaskDto updatePriority(
            @PathVariable("id") String id,
            @RequestParam("priority") Priority priority) {
        return mapToDto(service.updatePriority(id, priority));
    }

    @GetMapping("/priority/{priority}")
    public List<TaskDto> getTasksByPriority(@PathVariable("priority") Priority priority) {
        return service.getTasksByPriority(priority).stream().map(this::mapToDto).collect(Collectors.toList());
    }

    @PostMapping("/{id}/comments")
    public TaskDto addComment(
            @PathVariable("id") String id,
            @RequestParam("comment") String comment) {
        return mapToDto(service.addComment(id, comment));
    }


    @GetMapping("/{id}")
    public TaskDto getTaskDetails(@PathVariable("id") String id) {
        return mapToDto(service.getTaskDetails(id));
    }
}
