package hct.gomez.pinto.massiel.service;

import hct.gomez.pinto.massiel.model.Task;
import org.apache.pdfbox.Loader;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.text.PDFTextStripper;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.util.List;
import java.util.stream.IntStream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class TaskPdfServiceTest {
    private final TaskPdfService service = new TaskPdfService();

    @Test
    void createsReadablePdfWithSpanishTextAndMultilineDescription() throws IOException {
        byte[] pdf = service.create(List.of(
                new Task(1, "Preparar presentación", "Primera línea\nsegunda línea 😊", true),
                new Task(2, "Tarea archivada", null, false)
        ));

        try (PDDocument document = Loader.loadPDF(pdf)) {
            String text = new PDFTextStripper().getText(document);

            assertEquals(1, document.getNumberOfPages());
            assertTrue(text.contains("Preparar presentación"));
            assertTrue(text.contains("Primera línea segunda línea ?"));
            assertTrue(text.contains("Archivada"));
        }
    }

    @Test
    void createsMultiplePagesForLongReports() throws IOException {
        List<Task> tasks = IntStream.rangeClosed(1, 60)
                .mapToObj(id -> new Task(id, "Tarea " + id, "Detalles", true))
                .toList();

        try (PDDocument document = Loader.loadPDF(service.create(tasks))) {
            assertTrue(document.getNumberOfPages() > 1);
        }
    }
}
