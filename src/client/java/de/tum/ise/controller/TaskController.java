package de.tum.ise.controller;

import de.tum.ise.model.Task;
import javafx.application.Platform;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;
import org.springframework.web.reactive.function.client.WebClient;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.function.Consumer;

public class TaskController {

    private final WebClient webClient = WebClient.builder()
            .baseUrl("http://localhost:8080")
            .build();

    private final List<Task> tasks = new ArrayList<>();

    public List<Task> getLocalTasks() {
        return tasks;
    }

    // GET /tasks
    public void getAllTasks(Consumer<List<Task>> onUpdated) {
        webClient.get()
                .uri("/tasks")
                .retrieve()
                .bodyToFlux(Task.class)
                .collectList()
                .onErrorResume(err -> Mono.just(List.of()))
                .subscribe(fetched -> {
                    Platform.runLater(() -> {
                        tasks.clear();
                        tasks.addAll(fetched);
                        onUpdated.accept(new ArrayList<>(tasks));
                    });
                });
    }

    // POST /tasks
    public void createTask(Task newTask, Consumer<List<Task>> onUpdated) {
        webClient.post()
                .uri("/tasks")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(newTask)
                .retrieve()
                .bodyToMono(Task.class)
                .onErrorResume(err -> Mono.empty())
                .subscribe(created -> {
                    if (created != null) {
                        Platform.runLater(() -> {
                            tasks.add(created);
                            onUpdated.accept(new ArrayList<>(tasks));
                        });
                    }
                });
    }

    // PUT /tasks/{taskId}
    public void updateTask(UUID taskId, Task updatedTask, Consumer<List<Task>> onUpdated) {
        webClient.put()
                .uri("/tasks/{id}", taskId)
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(updatedTask)
                .retrieve()
                .bodyToMono(Task.class)
                .onErrorResume(err -> Mono.empty())
                .subscribe(saved -> {
                    if (saved != null) {
                        Platform.runLater(() -> {
                            tasks.removeIf(t -> t.getId().equals(taskId));
                            tasks.add(saved);
                            onUpdated.accept(new ArrayList<>(tasks));
                        });
                    }
                });
    }

    // DELETE /tasks/{taskId}
    public void deleteTask(UUID taskId, Consumer<List<Task>> onUpdated) {
        webClient.delete()
                .uri("/tasks/{id}", taskId)
                .retrieve()
                .bodyToMono(Void.class)
                .onErrorResume(err -> Mono.empty())
                .subscribe(v -> Platform.runLater(() -> {
                    tasks.removeIf(t -> t.getId().equals(taskId));
                    onUpdated.accept(new ArrayList<>(tasks));
                }));
    }
}