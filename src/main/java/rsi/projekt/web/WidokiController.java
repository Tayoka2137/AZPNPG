package rsi.projekt.web;

import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import rsi.projekt.entities.Sprzet;
import rsi.projekt.entities.TypSprzetu;
import rsi.projekt.records.RezerwacjaWidok;
import rsi.projekt.repositories.SprzetRepository;
import rsi.projekt.repositories.TypSprzetuRepository;
import rsi.projekt.repositories.RezerwacjaRepository;
import java.time.LocalDate;
import java.util.List;
import rsi.projekt.entities.Rezerwacja;
import rsi.projekt.repositories.UzytkownikRepository;

@Controller
@RequiredArgsConstructor
public class WidokiController {

    private final RezerwacjaRepository rezerwacjaRepository;
    private final SprzetRepository sprzetRepository;
    private final TypSprzetuRepository typSprzetuRepository;

    private RezerwacjaWidok toWidok(Rezerwacja r){
        int dni = r.getCzasRez() != null ? r.getCzasRez().intValue() : 0;
        LocalDate terminZwrotu = r.getDataPocz().plusDays(dni);
        LocalDate odniesienie = r.getDataZwrotu() != null ? r.getDataZwrotu() : LocalDate.now();
        long diff = java.time.temporal.ChronoUnit.DAYS.between(terminZwrotu, odniesienie);
        Integer dniPrzetrzymania = ("zwrocona".equals(r.getStatusRez()) ||
                "wydana".equals(r.getStatusRez()) && diff > 0)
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
        model.addAttribute("rezerwacje", lista);
        return "rezerwacje";
    }

}