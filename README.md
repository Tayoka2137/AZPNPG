# 🚀 Nazwa Twojego Projektu

> Krótki opis projektu w 1–2 zdaniach. Wyjaśnij, czym jest aplikacja i jaki problem rozwiązuje.

---

## 📋 Spis treści

- [O projekcie](#ℹ-o-projekcie)
- [Stos technologiczny](#-stos-technologiczny)
- [Funkcjonalności](#-funkcjonalności)
- [Wymagania wstępne](#-wymagania-wstępne)
- [Konfiguracja i uruchomienie](#-konfiguracja-i-uruchomienie)
- [Struktura projektu](#-struktura-projektu)
- [Zrzuty ekranu](#-zrzuty-ekranu)
- [Autorzy](#-autorzy)
- [Licencja](#-licencja)

---

## ℹ️ O projekcie
Przedstaw tutaj szerszy opis projektu. Możesz opisać motywację do jego stworzenia, cel biznesowy lub dydaktyczny oraz odbiorców końcowych.

---

## 🛠️ Stos technologiczny

### Backend
- **Java 27**
- **Spring Boot**


### Frontend
- **Thymeleaf**
- **HTML5 & CSS3**


### Baza danych & Inne
- **MySQL**
- **Hibernate / JPA**

---

## ✨ Funkcjonalności

- 🔐 **Autentykacja i autoryzacja** – logowanie, rejestracja, podział na role (np. USER, ADMIN).
- 📝 **Operacje CRUD** – zarządzanie zasobami w systemie.
- 🎨 **Dynamiczny widok** – renderowanie stron po stronie serwera dzięki silnikowi Thymeleaf.
- ⚡ **Interaktywność UI** – dynamiczne formularze i walidacja w JavaScript.
- 📊 **Obsługa bazy danych** – trwałość danych realizowana przez MySQL i Spring Data JPA.

---

## ⚙️ Wymagania wstępne

Zanim uruchomisz projekt lokalnie, upewnij się, że posiadasz zainstalowane poniższe narzędzia:

1. **JDK 27** (lub nowszy) – [Pobierz OpenJDK](https://adoptium.net/)
2. **MySQL Server** (wersja 8.0+) – [Pobierz MySQL](https://dev.mysql.com/downloads/installer/)
3. **Maven**
4. **IDE** IntelliJ Idea
5. **Docker / Docker Desktop**
---

## 🚀 Konfiguracja i uruchomienie

### 1. Klonowanie repozytorium
```bash
git clone https://github.com/twój-login/nazwa-projektu.git
cd nazwa-projektu
```

### 2. Konfiguracja bazy danych MySQL
Baza danych tworzona jest automatycznie w środowisku Docker

### 3. Konfiguracja `application.properties` / `application.yml`
Utwórz plik `.env` i ustaw następujące zmienne:

```properties
# Baza Danych
MARIADB_ROOT_PASSWORD= HASŁO ROOT
MARIADB_DATABASE= NAZWA BAZY DANYCH
MARIADB_USER= NAZWA UŻYTKOWNIKA BAZY DANYCH
MARIADB_PASSWORD= HASŁO UŻYTKOWNIKA BAZY DANYCH

# Spring Boot
SPRING_DATASOURCE_URL=jdbc:mariadb://mariadb:3306/NAZWA BAZY DANYCH
SPRING_DATASOURCE_USERNAME= NAZWA UŻYTKOWNIKA BAZY DANYCH
SPRING_DATASOURCE_PASSWORD= HASŁO UŻYTKOWNIKA BAZY DANYCH

```
### 4. Uruchomienie aplikacji

Z poziomu katalogu głównego projektu wykonaj polecenie:

**Linux / macOS / Windows:**
```bash
docker compose up -d
```

Lub przy starszej wersji Dockera

```bash
docker-compose up -d
```


Po pomyślnym uruchomieniu aplikacja będzie dostępna pod adresem:
👉 `http://localhost:8080`

---

## 📂 Struktura projektu

```text
nazwa-projektu/
├── src/
│   ├── main/
│   │   ├── java/com/example/demo/
│   │   │   ├── config/          # Konfiguracje (np. Security, MVC)
│   │   │   ├── controller/      # Kontrolery Spring MVC
│   │   │   ├── dto/             # Obiekty DTO
│   │   │   ├── model/           # Encje JPA
│   │   │   ├── repository/     # Interfejsy Spring Data JPA
│   │   │   └── service/        # Logika biznesowa
│   │   └── resources/
│   │       ├── static/          # Pliki statyczne (css/, js/, images/)
│   │       │   ├── css/
│   │       │   └── js/
│   │       ├── templates/       # Szablony Thymeleaf (.html)
│   │       └── application.properties
│   └── test/                    # Testy jednostkowe i integracyjne
├── .gitignore
├── pom.xml
└── README.md
```

---

## 🖼️ Zrzuty ekranu

|                              Strona główna                               |                          Formularz / Panel                           |
|:------------------------------------------------------------------------:|:--------------------------------------------------------------------:|
| ![Strona Główna](https://via.placeholder.com/400x220?text=Strona+Główna) | ![Panel](https://via.placeholder.com/400x220?text=Panel+Użytkownika) |

---

## 👤 Autorzy

- **Adrian Zygmunt** – *Twórca / Maintainer* – [GitHub Profile](https://github.com/Tayoka2137)
- **Przemysław Nikliborc** – *Twórca / Maintainer* – [GitHub Profile](https://github.com/Rinox01)
- **Piotr Grygiel** – *Twórca / Maintainer* – [GitHub Profile](https://github.com/Piniu5)

---

## 📜 Licencja

Ten projekt jest objęty licencją MIT – zobacz plik [LICENSE](LICENSE), aby uzyskać więcej szczegółów.