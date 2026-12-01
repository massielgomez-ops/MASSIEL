package hct.gomez.pinto.massiel.service;

import hct.gomez.pinto.massiel.model.Task;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;
import org.apache.pdfbox.pdmodel.PDPageContentStream;
import org.apache.pdfbox.pdmodel.common.PDRectangle;
import org.apache.pdfbox.pdmodel.font.PDType1Font;
import org.apache.pdfbox.pdmodel.font.Standard14Fonts;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.charset.Charset;
import java.nio.charset.CharsetEncoder;
import java.util.ArrayList;
import java.util.List;

@Service
public class TaskPdfService {
    private static final int LINES_PER_PAGE = 47;
    private static final int MAX_LINE_LENGTH = 88;
    private static final Charset WINDOWS_1252 = Charset.forName("windows-1252");

    public byte[] create(List<Task> tasks) {
        List<String> lines = buildLines(tasks);
        int pageCount = Math.max(1, (lines.size() + LINES_PER_PAGE - 1) / LINES_PER_PAGE);

        try (PDDocument document = new PDDocument();
             ByteArrayOutputStream output = new ByteArrayOutputStream()) {
            PDType1Font regular = new PDType1Font(Standard14Fonts.FontName.HELVETICA);
            PDType1Font bold = new PDType1Font(Standard14Fonts.FontName.HELVETICA_BOLD);

            for (int pageIndex = 0; pageIndex < pageCount; pageIndex++) {
                PDPage page = new PDPage(PDRectangle.LETTER);
                document.addPage(page);
                try (PDPageContentStream content = new PDPageContentStream(document, page)) {
                    writeLine(content, bold, 16, 50, 745, "Reporte de tareas");
                    writeLine(content, regular, 9, 50, 727,
                            "Página " + (pageIndex + 1) + " de " + pageCount);

                    int start = pageIndex * LINES_PER_PAGE;
                    int end = Math.min(start + LINES_PER_PAGE, lines.size());
                    float y = 700;
                    for (int lineIndex = start; lineIndex < end; lineIndex++) {
                        writeLine(content, regular, 10, 50, y, lines.get(lineIndex));
                        y -= 14;
                    }
                }
            }

            document.save(output);
            return output.toByteArray();
        } catch (IOException exception) {
            throw new ResponseStatusException(
                    HttpStatus.INTERNAL_SERVER_ERROR,
                    "No se pudo generar el reporte PDF.",
                    exception
            );
        }
    }

    private static List<String> buildLines(List<Task> tasks) {
        List<String> lines = new ArrayList<>();
        if (tasks.isEmpty()) {
            lines.add("No hay tareas registradas.");
            return lines;
        }

        for (Task task : tasks) {
            String status = task.active() ? "Activa" : "Archivada";
            lines.addAll(wrap("#" + task.id() + " [" + status + "] " + task.title()));
            if (task.description() != null && !task.description().isBlank()) {
                lines.addAll(wrap("  Detalles: " + task.description()));
            }
            lines.add("");
        }
        return lines;
    }

    private static List<String> wrap(String value) {
        String safe = toPdfSafe(value.replaceAll("\\s+", " ").trim());
        List<String> lines = new ArrayList<>();
        String remaining = safe;
        while (remaining.length() > MAX_LINE_LENGTH) {
            int breakAt = remaining.lastIndexOf(' ', MAX_LINE_LENGTH);
            if (breakAt <= 0) {
                breakAt = MAX_LINE_LENGTH;
            }
            lines.add(remaining.substring(0, breakAt));
            remaining = remaining.substring(breakAt).stripLeading();
        }
        lines.add(remaining);
        return lines;
    }

    private static String toPdfSafe(String value) {
        StringBuilder safe = new StringBuilder();
        CharsetEncoder encoder = WINDOWS_1252.newEncoder();
        for (int offset = 0; offset < value.length();) {
            int codePoint = value.codePointAt(offset);
            String character = new String(Character.toChars(codePoint));
            safe.append(encoder.canEncode(character) ? character : "?");
            offset += Character.charCount(codePoint);
        }
        return safe.toString();
    }

    private static void writeLine(
            PDPageContentStream content,
            PDType1Font font,
            float fontSize,
            float x,
            float y,
            String text
    ) throws IOException {
        content.beginText();
        content.setFont(font, fontSize);
        content.newLineAtOffset(x, y);
        if (!text.isEmpty()) {
            content.showText(text);
        }
        content.endText();
    }
}
