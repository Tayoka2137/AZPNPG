# System wypożyczeń sprzętu komputerowego MUP

Aplikacja webowa do obsługi wypożyczeń sprzętu komputerowego w Małopolskiej Uczelni Państwowej (projekt semestralny RSI, dane fikcyjne). Zastępuje zgłoszenia e-mailowe i telefoniczne oraz arkusz kalkulacyjny: wypożyczający rezerwuje sprzęt online, a pracownik IT rejestruje wydania i zwroty w jednym miejscu.

## Funkcje

| Rola | Możliwości |
|---|---|
| Wypożyczający (`USER`) | lista sprzętu z filtrem typu, rezerwacja na 1–30 dni, własne rezerwacje, anulowanie przed dniem rozpoczęcia, zmiana danych konta i hasła |
| Pracownik IT (`ADMIN`) | wszystkie rezerwacje, wydanie i przyjęcie zwrotu, liczba dni przetrzymania, zarządzanie użytkownikami, dodawanie typów i egzemplarzy sprzętu, zmiana danych konta i hasła |

Rezerwacja ma status `aktywna`, `wydana`, `zwrocona` albo `anulowana`. Egzemplarz może mieć najwyżej jedną rezerwację aktywną lub wydaną, bez względu na termin; pilnuje tego baza danych. Lista sprzętu nie pokazuje dostępności – system sprawdza ją przy zapisie rezerwacji.

## Technologie

- Java 25 (obrazy Docker używają JDK/JRE 27), Spring Boot 4.2: Spring MVC, Spring Security, Spring Data JPA / Hibernate
- Thymeleaf, HTML, CSS, JavaScript
- MariaDB 11.4
- Maven Wrapper, Docker Compose

## Uruchomienie (Docker)

Wymagania: Git oraz Docker z Docker Compose (np. uruchomiony Docker Desktop). Porty 8080 i 3306 muszą być wolne.

1. Sklonuj repozytorium. Opcja `core.autocrlf=input` jest ważna w systemie Windows: bez niej skrypt tworzący konto `admin` nie zadziała.

   ```bash
   git clone -c core.autocrlf=input https://github.com/Tayoka2137/AZPNPG.git
   cd AZPNPG
   ```

2. Uruchom aplikację i bazę. Pierwsze uruchomienie pobiera obrazy i buduje aplikację, więc trwa dłużej.

   ```bash
   docker compose up -d --build
   ```

   Zamiast tego można użyć skryptu, który dodatkowo wyświetli hasło konta `admin`:

   - Windows: `powershell -ExecutionPolicy Bypass -File .\start-windows.ps1`
   - Linux / macOS: `sh start-linux.sh`

3. Otwórz <http://localhost:8080> i zaloguj się na jedno z kont poniżej.

Plik `.env` z przykładową konfiguracją bazy jest w repozytorium, bo to projekt dydaktyczny. Przed użyciem poza komputerem lokalnym zmień w nim hasła. Nazwa bazy musi pozostać `wypozyczalnia`, ponieważ używają jej skrypty SQL i encje.

### Konta demonstracyjne

| Login | Hasło | Rola |
|---|---|---|
| `jkowalski`, `anowak`, `twisniewski` | `demo123` | wypożyczający |
| `eserwis` | `demo123` | pracownik IT |
| `admin` | losowe, w logu bazy | pracownik IT |

Hasło konta `admin` powstaje tylko przy pierwszej inicjalizacji bazy:

```bash
docker compose logs mariadb
```

Szukaj wiersza `KONTO ADMIN`. W bazie hasła są przechowywane wyłącznie jako hash Argon2id.

### Zatrzymanie

```bash
docker compose down        # dane zostają w wolumenie
docker compose down -v     # usuwa także bazę; następny start wczyta świeże dane demonstracyjne
```

### Rozwiązywanie problemów

- **Brak wiersza `KONTO ADMIN`, a w logu jest `'sh\r': No such file or directory`** – pliki pobrano z windowsowymi końcami linii. Sklonuj repozytorium ponownie poleceniem z punktu 1, w nowym katalogu, wykonaj `docker compose down -v` (usuwa dane) i uruchom aplikację jeszcze raz. Do tego czasu można używać konta `eserwis`.
- **Port jest zajęty** – zatrzymaj program korzystający z portu 8080 lub 3306.

## Uruchomienie bez Dockera

Potrzebne są JDK 25 lub nowszy oraz MariaDB 11.4 z wczytanym plikiem `init/01-init.sql` (schemat i dane). Hibernate tylko sprawdza schemat (`ddl-auto=validate`), nie tworzy go. Ustaw zmienne środowiskowe:

| Zmienna | Przykład |
|---|---|
| `SPRING_DATASOURCE_URL` | `jdbc:mariadb://localhost:3306/wypozyczalnia` |
| `SPRING_DATASOURCE_USERNAME` | `dbuser` |
| `SPRING_DATASOURCE_PASSWORD` | hasło użytkownika bazy |

Następnie uruchom `./mvnw spring-boot:run` (Linux / macOS) lub `.\mvnw.cmd spring-boot:run` (Windows). Konto `admin` w tym wariancie nie powstaje; użyj `eserwis`.

## Zapytania kontrolne

Plik `docs/sql/03_kontrola.sql` sprawdza, czy żaden egzemplarz nie ma dwóch żywych rezerwacji (oczekiwane 0 wierszy), i wylicza dni przetrzymania.

```bash
# Linux / macOS / Git Bash
docker compose exec -T mariadb sh -c 'mariadb -uroot -p$MARIADB_ROOT_PASSWORD -t' < docs/sql/03_kontrola.sql
```

```powershell
# Windows PowerShell
Get-Content docs/sql/03_kontrola.sql | docker compose exec -T mariadb sh -c 'mariadb -uroot -p$MARIADB_ROOT_PASSWORD -t'
```

## Zrzuty ekranu

| Lista sprzętu i rezerwacja | Rezerwacje (pracownik IT) |
|:---:|:---:|
| ![Lista sprzętu z formularzem rezerwacji](docs/zrzuty/Z2_katalog_rezerwacja.png) | ![Rezerwacje w widoku pracownika IT](docs/zrzuty/Z3_rezerwacje_it.png) |

| Moje rezerwacje | Zarządzanie użytkownikami |
|:---:|:---:|
| ![Rezerwacje wypożyczającego](docs/zrzuty/Z4_moje_rezerwacje.png) | ![Panel użytkowników](docs/zrzuty/Z5_uzytkownicy.png) |

## Struktura repozytorium

```text
init/                         schemat, dane demonstracyjne i konto admin (MariaDB)
src/main/java/rsi/projekt/
  web/                        kontrolery widoków i REST API użytkowników
  services/, security/        logika kont, logowanie i reguły dostępu
  entities/, repositories/    encje JPA i repozytoria
  dto/, records/              obiekty przekazywane do API i widoków
src/main/resources/           konfiguracja, szablony Thymeleaf, CSS, JavaScript
src/test/                     test ładowania kontekstu aplikacji
docs/                         raport (Word, PDF)
  diagramy/, makiety/         źródła draw.io i obrazy PNG
  sql/, zrzuty/               skrypty SQL i zrzuty ekranu
compose.yaml, Dockerfile      kontenery bazy i aplikacji
```

## Znane ograniczenia

- Rezerwacja egzemplarza, który ma już żywą rezerwację w innym terminie, kończy się stroną błędu 500 zamiast komunikatu. Zapis jest odrzucany.
- Usunięcie użytkownika z historią rezerwacji jest odrzucane z błędem 500.
- Filtr roli w panelu użytkowników ma zamienione wartości: „ADMIN” pokazuje konta `USER` i odwrotnie.
- Przycisk „Anuluj” jest widoczny także w dniu rozpoczęcia rezerwacji, ale serwer wtedy odmawia.

Pełna lista ograniczeń i wyniki testów są w raporcie, w Etapie 08: [docs/RSI_Projekt_calosciowy_Karta_studenta.pdf](docs/RSI_Projekt_calosciowy_Karta_studenta.pdf).

## Autorzy

- Przemysław Nikliborc – wymagania i interfejs – [Rinox01](https://github.com/Rinox01)
- Adrian Zygmunt – backend i baza danych – [Tayoka2137](https://github.com/Tayoka2137)
- Piotr Grygiel – testy, integracja, dokumentacja, poprawki – [Piniu5](https://github.com/Piniu5)

## Licencja

Projekt jest objęty licencją MIT – zobacz [LICENSE](LICENSE).
