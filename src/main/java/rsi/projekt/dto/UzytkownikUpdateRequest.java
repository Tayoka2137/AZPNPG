package rsi.projekt.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record UzytkownikUpdateRequest(
        @NotBlank @Size(max = 50) String login,
        @NotBlank @Size(max = 100) String nazwa,
        @NotNull Integer idRoli,
        @Size(min = 8, max = 128) String haslo // opcjonalne – puste/null nie zmienia hasła
) {}