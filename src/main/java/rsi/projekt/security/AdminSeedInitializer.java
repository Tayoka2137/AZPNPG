package rsi.projekt.security;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.support.TransactionTemplate;
import rsi.projekt.repositories.UzytkownikRepository;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

@Slf4j
@Component
@RequiredArgsConstructor
public class AdminSeedInitializer implements ApplicationRunner {

    private static final String PENDING_MARKER = "PENDING_ARGON2";

    private final UzytkownikRepository uzytkownikRepository;
    private final PasswordEncoder passwordEncoder;
    private final TransactionTemplate transactionTemplate;

    @Value("${app.admin-password-file:}")
    private String adminPasswordFile;

    @Override
    public void run(ApplicationArguments args) {
        if (adminPasswordFile == null || adminPasswordFile.isBlank()) {
            return;
        }

        Path path = Path.of(adminPasswordFile);
        if (!Files.isRegularFile(path)) {
            return;
        }

        String rawPassword = readPassword(path);
        if (rawPassword.isBlank()) {
            return;
        }

        Boolean updated = transactionTemplate.execute(status ->
                uzytkownikRepository.findByLogin("admin")
                        .filter(admin -> PENDING_MARKER.equals(admin.getHasloHash()))
                        .map(admin -> {
                            admin.setHasloHash(passwordEncoder.encode(rawPassword));
                            uzytkownikRepository.save(admin);
                            return true;
                        })
                        .orElse(false)
        );

        if (Boolean.TRUE.equals(updated)) {
            deleteSecretFile(path);
            log.info("Utworzono hash Argon2 dla konta admin i usunięto plik sekretu.");
        }
    }

    private String readPassword(Path path) {
        try {
            return Files.readString(path, StandardCharsets.UTF_8).trim();
        } catch (IOException ex) {
            throw new IllegalStateException("Nie można odczytać pliku hasła admina: " + path, ex);
        }
    }

    private void deleteSecretFile(Path path) {
        try {
            Files.deleteIfExists(path);
        } catch (IOException ex) {
            log.warn("Nie udało się usunąć pliku sekretu {}: {}", path, ex.getMessage());
        }
    }
}