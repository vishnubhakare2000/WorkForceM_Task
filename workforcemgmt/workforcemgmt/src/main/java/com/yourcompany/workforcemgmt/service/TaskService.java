package com.yourcompany.workforcemgmt.service;

import com.yourcompany.workforcemgmt.dto.CreateTaskRequest;
import com.yourcompany.workforcemgmt.model.*;
import com.yourcompany.workforcemgmt.repository.TaskRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class TaskService {

    private final TaskRepository repository;

    public TaskService(TaskRepository repository) {
        this.repository = repository;
    }

    public Task createTask(CreateTaskRequest request) {
        Task task = new Task();
        task.setId(UUID.randomUUID().toString());
        task.setTitle(request.title());
        task.setStartDate(request.startDate());
        task.setDueDate(request.dueDate());
        task.setStatus(Status.ACTIVE);

        // Set default priority if null
        task.setPriority(request.priority() != null ? request.priority() : Priority.MEDIUM);

        // Create and assign staff if details are present
        Staff staff = new Staff(
                request.staffId() != null ? request.staffId() : "unknown-id",
                request.staffName() != null ? request.staffName() : "Unknown"
        );
        task.setAssignedStaff(staff);

        task.setComments(new ArrayList<>());
        task.setActivityHistory(new ArrayList<>(List.of("Task created by " + staff.getName())));

        return repository.save(task);
    }

    public List<Task> getTasks(LocalDate from, LocalDate to) {
        return repository.findAll().stream()
                .filter(task -> task.getStatus() != Status.CANCELLED)
                .filter(task ->
                        (task.getStartDate().isEqual(from) || task.getStartDate().isAfter(from)) &&
                        (task.getStartDate().isEqual(to) || task.getStartDate().isBefore(to))
                )
                .collect(Collectors.toList());
    }

    public List<Task> getSmartTasks(LocalDate from, LocalDate to) {
        return repository.findAll().stream()
                .filter(task -> task.getStatus() == Status.ACTIVE)
                .filter(task ->
                        (task.getStartDate().isEqual(from) || task.getStartDate().isAfter(from)) &&
                        (task.getStartDate().isEqual(to) || task.getStartDate().isBefore(to)) ||
                        task.getStartDate().isBefore(from)
                )
                .collect(Collectors.toList());
    }

    public Task reassignTask(String taskId, String newStaffId, String newStaffName) {
        Task oldTask = repository.findById(taskId)
                .orElseThrow(() -> new RuntimeException("Task not found"));

        oldTask.setStatus(Status.CANCELLED);
        oldTask.getActivityHistory().add("Task reassigned from " + oldTask.getAssignedStaff().getName());
        repository.save(oldTask);

        Task newTask = new Task();
        newTask.setId(UUID.randomUUID().toString());
        newTask.setTitle(oldTask.getTitle());
        newTask.setStartDate(LocalDate.now());
        newTask.setDueDate(oldTask.getDueDate());
        newTask.setStatus(Status.ACTIVE);
        newTask.setPriority(oldTask.getPriority());
        newTask.setAssignedStaff(new Staff(newStaffId, newStaffName));
        newTask.setComments(new ArrayList<>());
        newTask.setActivityHistory(new ArrayList<>(List.of("Task reassigned to " + newStaffName)));

        return repository.save(newTask);
    }

    public Task updatePriority(String taskId, Priority priority) {
        Task task = repository.findById(taskId)
                .orElseThrow(() -> new RuntimeException("Task not found"));
        task.setPriority(priority);
        task.getActivityHistory().add("Priority changed to " + priority.name());
        return repository.save(task);
    }

    public List<Task> getTasksByPriority(Priority priority) {
        return repository.findAll().stream()
                .filter(task -> task.getPriority() != null && task.getPriority().equals(priority))
                .collect(Collectors.toList());
    }

    public Task addComment(String taskId, String comment) {
        Task task = repository.findById(taskId)
                .orElseThrow(() -> new RuntimeException("Task not found"));
        task.getComments().add(comment);
        task.getActivityHistory().add("Comment added: " + comment);
        return repository.save(task);
    }

    public Task getTaskDetails(String taskId) {
        return repository.findById(taskId)
                .orElseThrow(() -> new RuntimeException("Task not found"));
    }
}
