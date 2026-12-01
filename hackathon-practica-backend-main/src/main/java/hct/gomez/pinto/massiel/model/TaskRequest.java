package hct.gomez.pinto.massiel.model;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record TaskRequest(
        @NotBlank(message = "El título es obligatorio.")
        @Size(max = 120, message = "El título no puede superar 120 caracteres.")
        String title,

        @Size(max = 300, message = "La descripción no puede superar 300 caracteres.")
        String description
) {
}
