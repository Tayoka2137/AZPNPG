package rsi.projekt.web;

import rsi.projekt.dto.UzytkownikCreateRequest;
import rsi.projekt.dto.UzytkownikResponseDto;
import rsi.projekt.dto.UzytkownikUpdateRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import rsi.projekt.services.AdminUzytkownikService;

import java.util.List;

@RestController
@RequestMapping("/api/admin/uzytkownicy")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN')")
public class AdminUzytkownikController {

    private final AdminUzytkownikService service;

    @GetMapping
    public List<UzytkownikResponseDto> list() {
        return service.findAll();
    }

    @PostMapping
    public ResponseEntity<UzytkownikResponseDto> create(@Valid @RequestBody UzytkownikCreateRequest req) {
        UzytkownikResponseDto created = service.create(req);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @PutMapping("/{id}")
    public UzytkownikResponseDto update(
            @PathVariable Integer id,
            @Valid @RequestBody UzytkownikUpdateRequest req
    ) {
        return service.update(id, req);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Integer id) {
        service.delete(id);
    }
}