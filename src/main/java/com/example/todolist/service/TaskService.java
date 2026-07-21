
package com.example.todolist.service;

import com.example.todolist.model.Task;
import com.example.todolist.repository.TaskRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

/**
 * Service layer for Task-related business logic.
 * Acts as a bridge between the Controller and the Repository.
 */
@Service
public class TaskService {

    private final TaskRepository taskRepository;

    @Autowired
    public TaskService(TaskRepository taskRepository) {
        this.taskRepository = taskRepository;
    }

    // Get all tasks, newest first
    public List<Task> getAllTasks() {
        return taskRepository.findAllByOrderByCreatedAtDesc();
    }

    // Get a single task by its ID
    public Optional<Task> getTaskById(Long id) {
        return taskRepository.findById(id);
    }

    // Save a new task or update an existing one
    public Task saveTask(Task task) {
        return taskRepository.save(task);
    }

    // Delete a task by its ID
    public void deleteTask(Long id) {
        taskRepository.deleteById(id);
    }

    // Toggle the completed status of a task
    public Task toggleTaskCompletion(Long id) {
        Task task = taskRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Task not found with id: " + id));
        task.setCompleted(!task.isCompleted());
        return taskRepository.save(task);
    }

    // Update an existing task's title and description
    public Task updateTask(Long id, String title, String description) {
        Task task = taskRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Task not found with id: " + id));
        task.setTitle(title);
        task.setDescription(description);
        return taskRepository.save(task);
    }

    // Get count of pending (not completed) tasks
    public long getPendingCount() {
        return taskRepository.findByCompleted(false).size();
    }

    // Get count of completed tasks
    public long getCompletedCount() {
        return taskRepository.findByCompleted(true).size();
    }
}