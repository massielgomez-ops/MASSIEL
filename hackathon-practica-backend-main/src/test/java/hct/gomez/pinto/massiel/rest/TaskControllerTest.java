package hct.gomez.pinto.massiel.rest;

import hct.gomez.pinto.massiel.model.Task;
import hct.gomez.pinto.massiel.model.TaskRequest;
import hct.gomez.pinto.massiel.service.TaskService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(TaskController.class)
class TaskControllerTest {
    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private TaskService tasks;

    @Test
    void listUsesTheActiveFilterAndReturnsTheFrontendShape() throws Exception {
        when(tasks.list(false)).thenReturn(List.of(new Task(7, "Leer", null, false)));

        mockMvc.perform(get("/api/tasks").param("active", "false"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(7))
                .andExpect(jsonPath("$[0].title").value("Leer"))
                .andExpect(jsonPath("$[0].description").doesNotExist())
                .andExpect(jsonPath("$[0].active").value(false));

        verify(tasks).list(false);
    }

    @Test
    void createReturnsCreatedTask() throws Exception {
        when(tasks.create(any(TaskRequest.class))).thenReturn(new Task(8, "Comprar", null, true));

        mockMvc.perform(post("/api/tasks")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"title":"Comprar","description":""}
                                """))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", "/api/tasks/8"))
                .andExpect(jsonPath("$.id").value(8))
                .andExpect(jsonPath("$.active").value(true));
    }

    @Test
    void exportReturnsPdfAttachment() throws Exception {
        when(tasks.exportPdf()).thenReturn(new byte[]{37, 80, 68, 70});

        mockMvc.perform(get("/api/tasks/export/pdf"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_PDF))
                .andExpect(header().string("Content-Disposition", "attachment; filename=\"tareas.pdf\""));
    }
}
