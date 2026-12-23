package rsi.projekt.records;

import java.time.LocalDate;

public record RezerwacjaWidok(Integer id,
                              String uzytkownik,
                              String sprzet,
                              LocalDate dataPocz,
                              Integer czasRez,
                              LocalDate terminZwrotu,
                              String status,
                              LocalDate dataZwrotu,
                              Integer dniPrzetrzymania) {
}
