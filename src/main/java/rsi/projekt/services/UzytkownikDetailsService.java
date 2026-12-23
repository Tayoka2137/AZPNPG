package rsi.projekt.services;

import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import rsi.projekt.entities.Uzytkownik;
import rsi.projekt.repositories.UzytkownikRepository;

import java.util.List;

@Service
@RequiredArgsConstructor
public class UzytkownikDetailsService implements UserDetailsService {
    private final UzytkownikRepository uzytkownikRepository;

    @Override
    @NonNull
    @Transactional(readOnly = true)
    public UserDetails loadUserByUsername(String login) throws UsernameNotFoundException {
        Uzytkownik user = uzytkownikRepository.findByLogin(login)
                .orElseThrow(() -> new UsernameNotFoundException("User not found"));
        String roleName = user.getIdRoli().getNazwa().toUpperCase();

        //Konwencja spring - role użytkowników zaczynają się od ROLE_
        if(!roleName.startsWith("ROLE_")){
            roleName = "ROLE_" + roleName;
        }
        return new User(
                   user.getLogin(),
                   user.getHasloHash(),
                   List.of(new SimpleGrantedAuthority(roleName))
        );
    }
}
