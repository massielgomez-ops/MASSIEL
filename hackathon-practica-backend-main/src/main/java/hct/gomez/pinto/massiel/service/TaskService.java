package hct.gomez.pinto.massiel.service;

import hct.gomez.pinto.massiel.model.Task;
import hct.gomez.pinto.massiel.model.TaskRequest;
import hct.gomez.pinto.massiel.repository.TaskRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class TaskService {
    private final TaskRepository tasks;
    private final TaskPdfService pdfService;

    public TaskService(TaskRepository tasks, TaskPdfService pdfService) {
        this.tasks = tasks;
        this.pdfService = pdfService;
    }

    public List<Task> list(boolean active) {
        return tasks.findByActive(active);
    }

    public Task create(TaskRequest request) {
        return tasks.create(request).orElseThrow(() ->
                new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "No se pudo crear la tarea."));
    }

    public Task update(int id, TaskRequest request) {
        return tasks.update(id, request).orElseThrow(() ->
                new ResponseStatusException(HttpStatus.NOT_FOUND, "No existe la tarea solicitada."));
    }

    public Task setActive(int id, boolean active) {
        return tasks.setActive(id, active).orElseThrow(() ->
                new ResponseStatusException(HttpStatus.NOT_FOUND, "No existe la tarea solicitada."));
    }

    public byte[] exportPdf() {
        return pdfService.create(tasks.findAll());
    }
}
