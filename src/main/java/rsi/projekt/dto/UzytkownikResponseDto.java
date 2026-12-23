package rsi.projekt.dto;

public record UzytkownikResponseDto(
        Integer idUser,
        String login,
        String nazwa,
        Integer idRoli,
        String nazwaRoli
) {}