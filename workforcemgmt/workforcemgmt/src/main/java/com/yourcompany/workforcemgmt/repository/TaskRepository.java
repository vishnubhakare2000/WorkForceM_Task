package com.yourcompany.workforcemgmt.repository;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.springframework.stereotype.Repository;

import com.yourcompany.workforcemgmt.model.Task;

@Repository
public class TaskRepository {
    private final Map<String, Task> tasks = new HashMap<>();
 
    public Task save(Task task) {
        tasks.put(task.getId(), task);
        return task;
    }

    public Optional<Task> findById(String id) {
        return Optional.ofNullable(tasks.get(id));
    }

    public List<Task> findAll() {
        return new ArrayList<>(tasks.values());
    }

    public void deleteById(String id) {
        tasks.remove(id);
    }
}

