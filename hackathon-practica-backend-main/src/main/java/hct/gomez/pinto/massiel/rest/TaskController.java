package hct.gomez.pinto.massiel.rest;

import hct.gomez.pinto.massiel.model.Task;
import hct.gomez.pinto.massiel.model.TaskRequest;
import hct.gomez.pinto.massiel.service.TaskService;
import jakarta.validation.Valid;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/tasks")
public class TaskController {
    private final TaskService tasks;

    public TaskController(TaskService tasks) {
        this.tasks = tasks;
    }

    @GetMapping
    public List<Task> list(@RequestParam(defaultValue = "true") boolean active) {
        return tasks.list(active);
    }

    @PostMapping
    public ResponseEntity<Task> create(@Valid @RequestBody TaskRequest request) {
        Task created = tasks.create(request);
        return ResponseEntity.created(URI.create("/api/tasks/" + created.id())).body(created);
    }

    @PutMapping("/{id}")
    public Task update(@PathVariable int id, @Valid @RequestBody TaskRequest request) {
        return tasks.update(id, request);
    }

    @PatchMapping("/{id}/deactivate")
    public Task deactivate(@PathVariable int id) {
        return tasks.setActive(id, false);
    }

    @PatchMapping("/{id}/restore")
    public Task restore(@PathVariable int id) {
        return tasks.setActive(id, true);
    }

    @GetMapping("/export/pdf")
    public ResponseEntity<byte[]> exportPdf() {
        byte[] pdf = tasks.exportPdf();
        return ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_PDF)
                .header(HttpHeaders.CONTENT_DISPOSITION,
                        ContentDisposition.attachment()
                                .filename("tareas.pdf")
                                .build()
                                .toString())
                .body(pdf);
    }
}
