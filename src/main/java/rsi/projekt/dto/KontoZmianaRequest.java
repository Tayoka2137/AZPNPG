package rsi.projekt.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record KontoZmianaRequest(
        @NotBlank(message = "Podaj obecne hasło.")
        String obecneHaslo,

        @NotBlank(message = "Podaj login.")
        @Size(min = 3, max = 50, message = "Login musi mieć od 3 do 50 znaków.")
        String login,

        @NotBlank(message = "Podaj wyświetlaną nazwę.")
        @Size(min = 2, max = 100, message = "Nazwa musi mieć od 2 do 100 znaków.")
        String nazwa,

        @Size(min = 8, max = 128, message = "Nowe hasło musi mieć co najmniej 8 znaków.")
        String noweHaslo,

        String noweHasloPowtorz
) {}