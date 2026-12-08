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