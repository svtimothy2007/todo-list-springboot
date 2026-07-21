package com.example.todolist.repository;

import com.example.todolist.model.Task;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * Repository interface for Task entity.
 * Extends JpaRepository to inherit standard CRUD operations
 * (save, findById, findAll, deleteById, etc.) without writing any implementation.
 */
@Repository
public interface TaskRepository extends JpaRepository<Task, Long> {

    // Custom query method: find all tasks ordered by creation date (newest first)
    List<Task> findAllByOrderByCreatedAtDesc();

    // Custom query method: find all tasks by completion status
    List<Task> findByCompleted(boolean completed);
}