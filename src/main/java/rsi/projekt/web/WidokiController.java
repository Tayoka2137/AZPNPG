package rsi.projekt.web;

import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import rsi.projekt.entities.Sprzet;
import rsi.projekt.entities.TypSprzetu;
import rsi.projekt.entities.Uzytkownik;
import rsi.projekt.records.RezerwacjaWidok;
import rsi.projekt.repositories.SprzetRepository;
import rsi.projekt.repositories.TypSprzetuRepository;
import rsi.projekt.repositories.RezerwacjaRepository;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;
import rsi.projekt.entities.Rezerwacja;
import rsi.projekt.repositories.UzytkownikRepository;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;

@Controller
@RequiredArgsConstructor
public class WidokiController {

    private final RezerwacjaRepository rezerwacjaRepository;
    private final SprzetRepository sprzetRepository;
    private final TypSprzetuRepository typSprzetuRepository;
    private final UzytkownikRepository uzytkownikRepository;
    private final PasswordEncoder passwordEncoder;

    private RezerwacjaWidok toWidok(Rezerwacja r){
        int dni = r.getCzasRez() != null ? r.getCzasRez().intValue() : 0;
        LocalDate terminZwrotu = r.getDataPocz().plusDays(dni);
        LocalDate odniesienie = r.getDataZwrotu() != null ? r.getDataZwrotu() : LocalDate.now();
        long diff = java.time.temporal.ChronoUnit.DAYS.between(terminZwrotu, odniesienie);
        Integer dniPrzetrzymania = (("zwrocona".equals(r.getStatusRez()) ||
                "wydana".equals(r.getStatusRez())) && diff > 0)
                ? (int) diff
                : null;
        return new RezerwacjaWidok(
                r.getId(),
                r.getUzytkownik().getNazwa(),
                r.getSprzet().getNazwa(),
                r.getDataPocz(),
                dni, terminZwrotu,
                r.getStatusRez(),
                r.getDataZwrotu(),
                dniPrzetrzymania);
    }

    @GetMapping("/")
    public String glowna() {
        return "redirect:/rezerwacje";
    }

    @GetMapping("/login")
    public String logowanie() {
        return "login";
    }

    @GetMapping("/rezerwacje")
    public String rezerwacje(Authentication auth, Model model) {
        List<RezerwacjaWidok> lista = rezerwacjaRepository
                .findAllByUzytkownik_LoginOrderByIdDesc(auth.getName())
                .stream()
                .map(this::toWidok)
                .toList();
        model.addAttribute("tytul", "Rezerwacje");
        model.addAttribute("widokIT", false);
        model.addAttribute("rezerwacje", lista);
        return "rezerwacje";
    }

    @GetMapping("/sprzet")
    public String sprzet(Model model, Authentication auth, @RequestParam(name = "typSprzetu", required = false) Integer wybranyTyp) {
        List<Sprzet> wszystkie = sprzetRepository.findAllByOrderByIdDesc();
        List<Sprzet> filtrowane = (wybranyTyp == null)
                ? wszystkie
                : wszystkie
                .stream()
                .filter(
                        s -> s.getTypSprzetu()
                                != null
                                && wybranyTyp
                                .equals(
                                        s.getTypSprzetu()
                                                .getId()))
                .toList();
        boolean widokIT = auth != null && auth.getAuthorities().stream()
                        .anyMatch(a -> "ROLE_ADMIN".equals(a.getAuthority()));
        model.addAttribute("sprzetList", filtrowane);
        model.addAttribute("typySprzetu", typSprzetuRepository.findAllByOrderByNazwaAsc());
        model.addAttribute("wybranyTyp", wybranyTyp);
        model.addAttribute("widokIT", widokIT);
        model.addAttribute("tytul", "Sprzęt");
        return "sprzet";
    }

    @PostMapping("/admin/sprzet/typy")
    public String dodajTypSprzetu(@RequestParam String nazwa, RedirectAttributes redirectAttributes) {
        String nazwaOczyszczona = nazwa == null ? "" : nazwa.trim();
        if(nazwaOczyszczona.isEmpty()){
            redirectAttributes.addFlashAttribute("blad", "Podaj nazwę typu sprzętu.");
            return "redirect:/sprzet";
        }
        if(typSprzetuRepository.existsByNazwaIgnoreCase(nazwaOczyszczona)) {
            redirectAttributes.addFlashAttribute("blad", "Taki typ sprzętu już istnieje.");
            return "redirect:/sprzet";
        }
        TypSprzetu typ = new TypSprzetu();
        typ.setNazwa(nazwaOczyszczona);
        typSprzetuRepository.save(typ);
        redirectAttributes.addFlashAttribute("komunikat", "Dodano typ sprzętu: " + nazwaOczyszczona);
        return "redirect:/sprzet";
    }

    @PostMapping("/admin/sprzet")
        public String dodajSprzet(
                @RequestParam String nazwa,
                @RequestParam String modelSprzetu,
                @RequestParam("idTypu") Integer idTypu,
                RedirectAttributes redirectAttributes
                ){
        String nazwaOczyszczona = nazwa == null ? "" : nazwa.trim();
        String modelOczyszczony = modelSprzetu == null ? "" : modelSprzetu.trim();

        if(nazwaOczyszczona.isEmpty() || modelOczyszczony.isEmpty()){
            redirectAttributes.addFlashAttribute("blad", "Nazwa lub model sprzętu nie mogą być puste.");
            return "redirect:/sprzet";
        }
        TypSprzetu typ = typSprzetuRepository.findById(idTypu)
                .orElseThrow(
                        () -> new IllegalArgumentException("Nie znaleziono typu sprzętu o ID:" + idTypu));
        Sprzet sprzet = new Sprzet();
        sprzet.setNazwa(nazwaOczyszczona);
        sprzet.setModel(modelOczyszczony);
        sprzet.setTypSprzetu(typ);
        sprzetRepository.save(sprzet);
        redirectAttributes.addFlashAttribute("komunikat", "Dodano sprzęt: " + nazwaOczyszczona + " " + modelOczyszczony);
        return "redirect:/sprzet";
    }

@GetMapping("/admin/rezerwacje")
public String rezerwacjeAdmin(Model model) {
    List<RezerwacjaWidok> lista = rezerwacjaRepository
            .findAllByOrderByIdDesc()
            .stream()
            .map(this::toWidok)
            .toList();
    model.addAttribute("tytul", "Rezerwacje (IT)");
    model.addAttribute("widokIT", true);
    model.addAttribute("rezerwacje", lista);
    return "rezerwacje";
}
    @GetMapping("/admin/uzytkownicy")
        public String panelUzytkownikow(Authentication auth, Model model){
        boolean widokIT = auth != null && auth.getAuthorities().stream()
                .anyMatch(a -> "ROLE_ADMIN".equals(a.getAuthority()));
        model.addAttribute("widokIT", widokIT);
        return "admin-uzytkownicy";
    }

    @GetMapping("/konto")
    public String konto(Authentication auth, Model model) {
        Uzytkownik user = uzytkownikRepository.findByLogin(auth.getName()).orElseThrow();
        model.addAttribute("login", user.getLogin());
        model.addAttribute("nazwa", user.getNazwa());
        model.addAttribute("tytul", "Moje Konto");
        return "konto";
    }

    @PostMapping("/konto")
    public String zapiszKonto(Authentication auth, HttpSession session,
                              @RequestParam String obecneHaslo, @RequestParam String login,
                              @RequestParam String nazwa, @RequestParam(required = false) String noweHaslo,
                              RedirectAttributes ra) {
        Uzytkownik user = uzytkownikRepository.findByLogin(auth.getName()).orElseThrow();
        if (!passwordEncoder.matches(obecneHaslo, user.getHasloHash())) {
            ra.addFlashAttribute("blad", "Złe obecne hasło.");
            return "redirect:/konto";
        }

        String nowyLogin = login.trim();
        boolean zmienionoLogin = !user.getLogin().equals(nowyLogin);
        if (zmienionoLogin && uzytkownikRepository.existsByLogin(nowyLogin)) {
            ra.addFlashAttribute("blad", "Login zajęty.");
            return "redirect:/konto";
        }

        user.setLogin(nowyLogin);
        user.setNazwa(nazwa.trim());
        if (noweHaslo != null && !noweHaslo.isBlank()) {
            user.setHasloHash(passwordEncoder.encode(noweHaslo));
        }
        uzytkownikRepository.save(user);

        if (zmienionoLogin) {
            session.invalidate();
            return "redirect:/login";
        }
        ra.addFlashAttribute("komunikat", "Zapisano.");
        return "redirect:/konto";
    }

    @PostMapping("/rezerwacje")
    public String utworzRezerwacje(
            Authentication auth,
            @RequestParam("id_sprzetu") Integer idSprzetu,
            @RequestParam("data_pocz") LocalDate dataPocz,
            @RequestParam("czas_rez") Byte czasRez,
            RedirectAttributes ra
    ) {
        if (dataPocz.isBefore(LocalDate.now())) {
            ra.addFlashAttribute("blad", "Data rozpoczęcia nie może być z przeszłości.");
            return "redirect:/sprzet";
        }
        if (czasRez < 1) {
            ra.addFlashAttribute("blad", "Czas wynajmu musi wynosić co najmniej 1 dzień.");
            return "redirect:/sprzet";
        }

        LocalDate koniecNowej = dataPocz.plusDays(czasRez);
        List<Rezerwacja> aktywne = rezerwacjaRepository.findAllBySprzet_IdAndStatusRezIn(
                idSprzetu, List.of("oczekujaca", "aktywna", "wydana")
        );

        boolean zajety = aktywne.stream().anyMatch(r -> {
            int dni = r.getCzasRez() != null ? r.getCzasRez().intValue() : 0;
            LocalDate koniecIstniejacej = r.getDataPocz().plusDays(dni);
            return dataPocz.isBefore(koniecIstniejacej) && koniecNowej.isAfter(r.getDataPocz());
        });

        if (zajety) {
            ra.addFlashAttribute("blad", "Ten sprzęt jest już zajęty w wybranym terminie.");
            return "redirect:/sprzet";
        }

        Uzytkownik user = uzytkownikRepository.findByLogin(auth.getName()).orElseThrow();
        Sprzet sprzet = sprzetRepository.findById(idSprzetu).orElseThrow();

        Rezerwacja r = new Rezerwacja();
        r.setUzytkownik(user);
        r.setSprzet(sprzet);
        r.setDataPocz(dataPocz);
        r.setCzasRez(czasRez);
        r.setStatusRez("aktywna");
        rezerwacjaRepository.save(r);

        ra.addFlashAttribute("komunikat", "Zarezerwowano sprzęt.");
        return "redirect:/rezerwacje";
    }

    @PostMapping("/rezerwacje/{id}/anuluj")
    public String anulujRezerwacje(Authentication auth, @PathVariable Integer id, RedirectAttributes ra) {
        Rezerwacja r = rezerwacjaRepository.findById(id).orElseThrow();
        Uzytkownik user = uzytkownikRepository.findByLogin(auth.getName()).orElseThrow();
        if (!r.getUzytkownik().getId().equals(user.getId())) {
            ra.addFlashAttribute("blad", "To nie Twoja rezerwacja.");
            return "redirect:/rezerwacje";
        }
        if (!LocalDate.now().isBefore(r.getDataPocz())) {
            ra.addFlashAttribute("blad", "Nie można anulować rezerwacji, która już się rozpoczęła.");
            return "redirect:/rezerwacje";
        }

        r.setStatusRez("anulowana");
        rezerwacjaRepository.save(r);
        ra.addFlashAttribute("komunikat", "Anulowano rezerwację.");
        return "redirect:/rezerwacje";
    }

    @PostMapping("/rezerwacje/{id}/zwroc")
    public String zwrocSprzet(Authentication auth, @PathVariable Integer id, RedirectAttributes ra) {
        Rezerwacja r = rezerwacjaRepository.findById(id).orElseThrow();
        Uzytkownik user = uzytkownikRepository.findByLogin(auth.getName()).orElseThrow();
        if (!r.getUzytkownik().getId().equals(user.getId())) {
            ra.addFlashAttribute("blad", "To nie Twoja rezerwacja.");
            return "redirect:/rezerwacje";
        }
        if ("zwrocona".equals(r.getStatusRez()) || "anulowana".equals(r.getStatusRez())) {
            ra.addFlashAttribute("blad", "Ta rezerwacja jest już zamknięta.");
            return "redirect:/rezerwacje";
        }

        LocalDate dzis = LocalDate.now();
        int dni = r.getCzasRez() != null ? r.getCzasRez().intValue() : 0;
        LocalDate terminZwrotu = r.getDataPocz().plusDays(dni);

        r.setDataZwrotu(dzis);
        r.setStatusRez("zwrocona");
        rezerwacjaRepository.save(r);

        long przetrzymanie = java.time.temporal.ChronoUnit.DAYS.between(terminZwrotu, dzis);
        if (przetrzymanie > 0) {
            ra.addFlashAttribute("komunikat", "Zwrócono po terminie. Przetrzymanie: " + przetrzymanie + " dni.");
        } else {
            ra.addFlashAttribute("komunikat", "Zwrócono sprzęt w terminie.");
        }
        return "redirect:/rezerwacje";
    }


    @PostMapping("/admin/rezerwacje/{id}/wydaj")
    public String wydajSprzetAdmin(@PathVariable Integer id, RedirectAttributes ra) {
        Rezerwacja r = rezerwacjaRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Nie znaleziono rezerwacji."));

        if (!"aktywna".equals(r.getStatusRez())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Wydać można tylko rezerwację w statusie aktywna.");
        }

        r.setStatusRez("wydana");
        rezerwacjaRepository.save(r);

        ra.addFlashAttribute("komunikat", "Wydano sprzęt (rezerwacja #" + r.getId() + ").");
        return "redirect:/admin/rezerwacje";
    }

    @PostMapping("/admin/rezerwacje/{id}/zwrot")
    public String przyjmijZwrotAdmin(@PathVariable Integer id, RedirectAttributes ra) {
        Rezerwacja r = rezerwacjaRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Nie znaleziono rezerwacji."));

        if (!"wydana".equals(r.getStatusRez())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Przyjąć zwrot można tylko dla rezerwacji w statusie wydana.");
        }

        LocalDate dzis = LocalDate.now();
        int dni = r.getCzasRez() != null ? r.getCzasRez().intValue() : 0;
        LocalDate terminZwrotu = r.getDataPocz().plusDays(dni);

        r.setDataZwrotu(dzis);
        r.setStatusRez("zwrocona");
        rezerwacjaRepository.save(r);

        long diff = ChronoUnit.DAYS.between(terminZwrotu, dzis);
        if (diff > 0) {
            ra.addFlashAttribute("komunikat", "Przyjęto zwrot po terminie. Przetrzymanie: " + diff + " dni.");
        } else {
            ra.addFlashAttribute("komunikat", "Przyjęto zwrot w terminie.");
        }
        return "redirect:/admin/rezerwacje";
    }

}