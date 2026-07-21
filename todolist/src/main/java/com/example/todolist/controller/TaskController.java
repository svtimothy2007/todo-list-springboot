package com.example.todolist.controller;

import com.example.todolist.model.Task;
import com.example.todolist.service.TaskService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * Controller class handling both:
 * 1. The main Thymeleaf page rendering (GET "/")
 * 2. REST API endpoints used by JavaScript (fetch) for dynamic task operations
 */
@Controller
@RequestMapping("/")
public class TaskController {

    private final TaskService taskService;

    @Autowired
    public TaskController(TaskService taskService) {
        this.taskService = taskService;
    }

    // ---------------------------------------------------
    // Renders the main HTML page with the list of tasks
    // ---------------------------------------------------
    @GetMapping
    public String index(Model model) {
        List<Task> tasks = taskService.getAllTasks();
        model.addAttribute("tasks", tasks);
        model.addAttribute("pendingCount", taskService.getPendingCount());
        model.addAttribute("completedCount", taskService.getCompletedCount());
        model.addAttribute("newTask", new Task());
        return "index"; // resolves to templates/index.html
    }

    // ---------------------------------------------------
    // REST API: Get all tasks (used by JavaScript)
    // ---------------------------------------------------
    @GetMapping("/api/tasks")
    @ResponseBody
    public ResponseEntity<List<Task>> getAllTasks() {
        return ResponseEntity.ok(taskService.getAllTasks());
    }

    // ---------------------------------------------------
    // REST API: Create a new task
    // ---------------------------------------------------
    @PostMapping("/api/tasks")
    @ResponseBody
    public ResponseEntity<Task> createTask(@RequestBody Task task) {
        Task savedTask = taskService.saveTask(task);
        return ResponseEntity.status(HttpStatus.CREATED).body(savedTask);
    }

    // ---------------------------------------------------
    // REST API: Update an existing task (title/description)
    // ---------------------------------------------------
    @PutMapping("/api/tasks/{id}")
    @ResponseBody
    public ResponseEntity<Task> updateTask(@PathVariable Long id, @RequestBody Map<String, String> body) {
        Task updatedTask = taskService.updateTask(id, body.get("title"), body.get("description"));
        return ResponseEntity.ok(updatedTask);
    }

    // ---------------------------------------------------
    // REST API: Toggle task completion status
    // ---------------------------------------------------
    @PatchMapping("/api/tasks/{id}/toggle")
    @ResponseBody
    public ResponseEntity<Task> toggleTask(@PathVariable Long id) {
        Task updatedTask = taskService.toggleTaskCompletion(id);
        return ResponseEntity.ok(updatedTask);
    }

    // ---------------------------------------------------
    // REST API: Delete a task
    // ---------------------------------------------------
    @DeleteMapping("/api/tasks/{id}")
    @ResponseBody
    public ResponseEntity<Void> deleteTask(@PathVariable Long id) {
        taskService.deleteTask(id);
        return ResponseEntity.noContent().build();
    }
}