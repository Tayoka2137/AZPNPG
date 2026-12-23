package rsi.projekt.services;

import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import rsi.projekt.dto.KontoZmianaRequest;
import rsi.projekt.entities.Uzytkownik;
import rsi.projekt.repositories.UzytkownikRepository;

@Service
@RequiredArgsConstructor
public class KontoService {

    private final UzytkownikRepository uzytkownikRepository;
    private final PasswordEncoder passwordEncoder;

    @Transactional(readOnly = true)
    public Uzytkownik pobierzPoLoginie(String login) {
        return uzytkownikRepository.findByLogin(login)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Nie znaleziono użytkownika."));
    }

    @Transactional
    public Uzytkownik aktualizujKonto(String obecnyLogin, KontoZmianaRequest req) {
        Uzytkownik user = pobierzPoLoginie(obecnyLogin);

        if (!passwordEncoder.matches(req.obecneHaslo(), user.getHasloHash())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Obecne hasło jest nieprawidłowe.");
        }

        String nowyLogin = req.login().trim();
        String nowaNazwa = req.nazwa().trim();

        if (!user.getLogin().equals(nowyLogin) && uzytkownikRepository.existsByLogin(nowyLogin)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Wybrany login jest już zajęty.");
        }

        boolean zmienionoHaslo = req.noweHaslo() != null && !req.noweHaslo().isBlank();
        if (zmienionoHaslo) {
            if (req.noweHaslo().length() < 8) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Nowe hasło musi mieć co najmniej 8 znaków.");
            }
            if (!req.noweHaslo().equals(req.noweHasloPowtorz())) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Nowe hasła nie są identyczne.");
            }
            user.setHasloHash(passwordEncoder.encode(req.noweHaslo()));
        }

        user.setLogin(nowyLogin);
        user.setNazwa(nowaNazwa);

        try {
            return uzytkownikRepository.save(user);
        } catch (DataIntegrityViolationException ex) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Nie udało się zapisać zmian (duplikat loginu).", ex);
        }
    }
}