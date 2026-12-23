-- =====================================================================
-- System wypożyczeń sprzętu komputerowego MUP – schemat bazy danych
-- MariaDB 10.5+ / 11.4, silnik InnoDB, utf8mb4
-- =====================================================================

SET NAMES utf8mb4;

CREATE DATABASE IF NOT EXISTS wypozyczalnia
  CHARACTER SET utf8mb4 COLLATE utf8mb4_polish_ci;
USE wypozyczalnia;

-- Słownik ról użytkowników
CREATE TABLE IF NOT EXISTS rola (
                                    id_roli  INT AUTO_INCREMENT PRIMARY KEY,
                                    nazwa    VARCHAR(30) NOT NULL UNIQUE                       -- RB7a
    ) ENGINE=InnoDB;
INSERT INTO rola (nazwa) VALUES ('USER'), ('ADMIN')
ON DUPLICATE KEY UPDATE nazwa = VALUES(nazwa);

CREATE TABLE IF NOT EXISTS uzytkownik (
                                          id_user    INT AUTO_INCREMENT PRIMARY KEY,
                                          login      VARCHAR(50)  NOT NULL UNIQUE,                   -- RB7
    haslo_hash VARCHAR(255) NOT NULL,                          -- bcrypt (NFR-01)
    nazwa      VARCHAR(100) NOT NULL,
    id_roli    INT NOT NULL,
    CONSTRAINT fk_uzytkownik_rola FOREIGN KEY (id_roli)
    REFERENCES rola(id_roli) ON DELETE RESTRICT              -- RB8
    ) ENGINE=InnoDB;

-- Słownik typów sprzętu (zasila filtr na liście sprzętu)
CREATE TABLE IF NOT EXISTS typ_sprzetu (
                                           id_typu INT AUTO_INCREMENT PRIMARY KEY,
                                           nazwa   VARCHAR(50) NOT NULL UNIQUE
    ) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS sprzet (
                                      id_sprzetu INT AUTO_INCREMENT PRIMARY KEY,
                                      nazwa      VARCHAR(100) NOT NULL,
    model      VARCHAR(100) NOT NULL,
    id_typu    INT NOT NULL,
    CONSTRAINT fk_sprzet_typ FOREIGN KEY (id_typu)
    REFERENCES typ_sprzetu(id_typu) ON DELETE RESTRICT       -- RB8
    ) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS rezerwacja (
                                          id_rezerwacji INT AUTO_INCREMENT PRIMARY KEY,
                                          id_user       INT NOT NULL,
                                          id_sprzetu    INT NOT NULL,
                                          data_pocz     DATE NOT NULL,                               -- planowany początek
                                          czas_rez      TINYINT UNSIGNED NOT NULL,                   -- liczba dni (1–30)
                                          data_zwrotu   DATE NULL,                                   -- faktyczny zwrot (wpisuje serwer)
                                          status_rez    ENUM('aktywna','wydana','zwrocona','anulowana')
    NOT NULL DEFAULT 'aktywna',                  -- RB5
-- RB4 / NFR-03: kolumna ma wartość tylko dla rezerwacji "żywych";
-- wartości NULL nie naruszają UNIQUE, więc historia jest dozwolona
    sprzet_zajety INT AS (CASE WHEN status_rez IN ('aktywna','wydana')
    THEN id_sprzetu END) STORED,
    CONSTRAINT ux_sprzet_zajety UNIQUE (sprzet_zajety),
    CONSTRAINT ck_czas_rez   CHECK (czas_rez BETWEEN 1 AND 30),                  -- RB2
    CONSTRAINT ck_data_zwrotu CHECK ((status_rez = 'zwrocona') = (data_zwrotu IS NOT NULL)), -- RB9
    CONSTRAINT fk_rezerwacja_uzytkownik FOREIGN KEY (id_user)
    REFERENCES uzytkownik(id_user) ON DELETE RESTRICT,       -- RB1, RB8
    CONSTRAINT fk_rezerwacja_sprzet FOREIGN KEY (id_sprzetu)
    REFERENCES sprzet(id_sprzetu) ON DELETE RESTRICT         -- RB1, RB8
    ) ENGINE=InnoDB;

-- =====================================================================
-- Dane demonstracyjne (wyłącznie fikcyjne). Daty liczone względem dnia
-- załadowania skryptu, aby przykłady "w terminie / po terminie" były
-- zawsze aktualne. Hasło wszystkich kont demonstracyjnych: demo123
-- =====================================================================
INSERT INTO uzytkownik (id_user, login, haslo_hash, nazwa, id_roli) VALUES
                                                                        (1, 'jkowalski',   '$argon2id$v=19$m=16384,t=2,p=1$bEVkM25yZXlydW1NelRCSw$Gk/hsYMEQtQFY3BcEmu5Nv598r4Dzq8p2Yd/NpxL6u0', 'Jan Kowalski',      1),
                                                                        (2, 'anowak',      '$argon2id$v=19$m=16384,t=2,p=1$bEVkM25yZXlydW1NelRCSw$Gk/hsYMEQtQFY3BcEmu5Nv598r4Dzq8p2Yd/NpxL6u0', 'Anna Nowak',        1),
                                                                        (3, 'twisniewski', '$argon2id$v=19$m=16384,t=2,p=1$bEVkM25yZXlydW1NelRCSw$Gk/hsYMEQtQFY3BcEmu5Nv598r4Dzq8p2Yd/NpxL6u0', 'Tomasz Wiśniewski', 1),
                                                                        (4, 'eserwis',     '$argon2id$v=19$m=16384,t=2,p=1$bEVkM25yZXlydW1NelRCSw$Gk/hsYMEQtQFY3BcEmu5Nv598r4Dzq8p2Yd/NpxL6u0', 'Ewa Serwis',        2);

INSERT INTO typ_sprzetu (id_typu, nazwa) VALUES
                                             (1, 'Laptop'), (2, 'Projektor'), (3, 'Tablet'), (4, 'Kamera');

INSERT INTO sprzet (id_sprzetu, nazwa, model, id_typu) VALUES
                                                           (1, 'Laptop Dell',      'Latitude 5440', 1),
                                                           (2, 'Laptop Lenovo',    'ThinkPad E14',  1),
                                                           (3, 'Laptop HP',        'ProBook 450',   1),
                                                           (4, 'Projektor Epson',  'EB-W51',        2),
                                                           (5, 'Projektor BenQ',   'MW560',         2),
                                                           (6, 'Tablet Samsung',   'Galaxy Tab S9', 3),
                                                           (7, 'Tablet Apple',     'iPad 10',       3),
                                                           (8, 'Kamera Logitech',  'C920',          4);

-- Każdy status reprezentowany; dwa przykłady przetrzymania (bieżące i historyczne)
INSERT INTO rezerwacja (id_rezerwacji, id_user, id_sprzetu, data_pocz, czas_rez, data_zwrotu, status_rez) VALUES
                                                                                                              (1, 1, 1, CURDATE() + INTERVAL 2 DAY,   5, NULL,                        'aktywna'),
                                                                                                              (2, 2, 4, CURDATE() + INTERVAL 1 DAY,   1, NULL,                        'aktywna'),
                                                                                                              (3, 3, 6, CURDATE() - INTERVAL 3 DAY,  14, NULL,                        'wydana'),    -- w terminie
                                                                                                              (4, 1, 2, CURDATE() - INTERVAL 10 DAY,  7, NULL,                        'wydana'),    -- przetrzymana 3 dni
                                                                                                              (5, 2, 5, CURDATE() - INTERVAL 20 DAY,  5, CURDATE() - INTERVAL 15 DAY, 'zwrocona'),  -- zwrot w terminie
                                                                                                              (6, 3, 3, CURDATE() - INTERVAL 30 DAY,  7, CURDATE() - INTERVAL 19 DAY, 'zwrocona'),  -- zwrot 4 dni po terminie
                                                                                                              (7, 3, 8, CURDATE() - INTERVAL 12 DAY,  3, NULL,                        'anulowana');
