package rsi.projekt.services;

import rsi.projekt.dto.*;
import rsi.projekt.entities.Rola;
import rsi.projekt.entities.Uzytkownik;
import rsi.projekt.repositories.RolaRepository;
import rsi.projekt.repositories.UzytkownikRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
@RequiredArgsConstructor
public class AdminUzytkownikService {

    private final UzytkownikRepository uzytkownikRepository;
    private final RolaRepository rolaRepository;
    private final PasswordEncoder passwordEncoder;

    @Transactional(readOnly = true)
    public List<UzytkownikResponseDto> findAll() {
        return uzytkownikRepository.findAll().stream()
                .map(this::toDto)
                .toList();
    }

    @Transactional
    public UzytkownikResponseDto create(UzytkownikCreateRequest req) {
        String login = req.login().trim();
        if (uzytkownikRepository.existsByLogin(login)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Login jest już zajęty");
        }

        Rola rola = findRolaOrThrow(req.idRoli());

        Uzytkownik user = new Uzytkownik();
        user.setLogin(login);
        user.setNazwa(req.nazwa().trim());
        user.setIdRoli(rola);
        user.setHasloHash(passwordEncoder.encode(req.haslo()));

        try {
            return toDto(uzytkownikRepository.save(user));
        } catch (DataIntegrityViolationException ex) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Naruszono ograniczenie bazy danych", ex);
        }
    }

    @Transactional
    public UzytkownikResponseDto update(Integer id, UzytkownikUpdateRequest req) {
        Uzytkownik user = uzytkownikRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Nie znaleziono użytkownika"));

        String login = req.login().trim();
        if (!user.getLogin().equals(login) && uzytkownikRepository.existsByLogin(login)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Login jest już zajęty");
        }

        Rola rola = findRolaOrThrow(req.idRoli());

        user.setLogin(login);
        user.setNazwa(req.nazwa().trim());
        user.setIdRoli(rola);

        if (req.haslo() != null && !req.haslo().isBlank()) {
            user.setHasloHash(passwordEncoder.encode(req.haslo()));
        }

        try {
            return toDto(uzytkownikRepository.save(user));
        } catch (DataIntegrityViolationException ex) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Naruszono ograniczenie bazy danych", ex);
        }
    }

    @Transactional
    public void delete(Integer id) {
        if (!uzytkownikRepository.existsById(id)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Nie znaleziono użytkownika");
        }
        try {
            uzytkownikRepository.deleteById(id);
        } catch (DataIntegrityViolationException ex) {
            // np. ON DELETE RESTRICT w tabeli rezerwacja
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Nie można usunąć użytkownika powiązanego z rezerwacjami",
                    ex
            );
        }
    }

    private Rola findRolaOrThrow(Integer idRoli) {
        return rolaRepository.findById(idRoli)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST, "Nieprawidłowa rola"));
    }

    private UzytkownikResponseDto toDto(Uzytkownik u) {
        Rola r = u.getIdRoli();
        return new UzytkownikResponseDto(
                u.getId(),
                u.getLogin(),
                u.getNazwa(),
                r != null ? r.getIdRoli() : null,
                r != null ? r.getNazwa() : null
        );
    }
}