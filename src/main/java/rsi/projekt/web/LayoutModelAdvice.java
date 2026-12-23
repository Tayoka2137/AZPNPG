package rsi.projekt.web;

import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;
import rsi.projekt.entities.Uzytkownik;
import rsi.projekt.repositories.UzytkownikRepository;

@ControllerAdvice
@RequiredArgsConstructor
public class LayoutModelAdvice {

    private final UzytkownikRepository uzytkownikRepository;

    @ModelAttribute("nazwaUzytkownika")
    public String nazwaUzytkownika(Authentication auth) {
        if (auth == null || !auth.isAuthenticated() || "anonymousUser".equals(auth.getPrincipal())) {
            return null;
        }
        return uzytkownikRepository.findByLogin(auth.getName())
                .map(Uzytkownik::getNazwa)
                .orElse(auth.getName());
    }

    @ModelAttribute("widokIT")
    public boolean widokIT(Authentication auth) {
        if (auth == null) {
            return false;
        }
        return auth.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .anyMatch("ROLE_ADMIN"::equals);
    }
}