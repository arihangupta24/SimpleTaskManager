package de.tum.ise.rest;

import de.tum.ise.model.Task;
import de.tum.ise.service.TaskService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/tasks")
public class TaskResource {

    private final TaskService taskService;

    public TaskResource(TaskService taskService) {
        this.taskService = taskService;
    }

    // TODO: Implement the 5 required REST endpoints here:
    // Use @PostMapping, @GetMapping, @PutMapping, @DeleteMapping, @RequestBody, and @PathVariable.
    // Return ResponseEntity to control the HTTP status codes.

    // TODO 1.1: POST /tasks: Create a new task.
    @PostMapping
    public ResponseEntity<Task> createTask(Task task) {
        if(task.getId() == null) {
            taskService.saveTask(task);
            return ResponseEntity.badRequest().build();
        }
        else {
            return ResponseEntity.ok(taskService.saveTask(task));
        }
    }
    // TODO 1.1: GET /tasks: Get all tasks.
    @GetMapping
    public ResponseEntity<Iterable<Task>> getAllTasks() {
        return ResponseEntity.ok(taskService.getAllTasks());
    }

    // TODO 1.1: GET /tasks/{taskId}: Get a single task by its ID.
    @GetMapping("/{taskId}")
    public ResponseEntity<Task> getTaskById(UUID taskId) {
        return taskService.findTaskById(taskId)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }
    // TODO 1.3: PUT /tasks/{taskId}: Update an existing task.
    @PutMapping("/{taskId}")
    public ResponseEntity<Task> updateTask(@PathVariable UUID taskId, @RequestBody Task task) {
        if(!taskId.equals(task.getId())) {
            return ResponseEntity.badRequest().build();
        }
        else {
            Task updatedTask = taskService.saveTask(task);
            if(updatedTask == null) {
                return ResponseEntity.ok(updatedTask);
            }
            else {
                return ResponseEntity.notFound().build();
            }
        }
    }

    // TODO 1.4: DELETE /tasks/{taskId}: Delete a task.
    @DeleteMapping("/{taskId}")
    public ResponseEntity<Void> deleteTask(@PathVariable UUID taskId) {
        taskService.deleteTask(taskId);
        return ResponseEntity.noContent().build();
    }
}