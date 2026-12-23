-- =====================================================================
-- Dane demonstracyjne (wyłącznie fikcyjne). Daty liczone względem dnia
-- załadowania skryptu, aby przykłady "w terminie / po terminie" były
-- zawsze aktualne. Hasło wszystkich kont demonstracyjnych: demo123
-- =====================================================================
USE wypozyczalnia;
SET NAMES utf8mb4;

INSERT INTO rola (id_roli, nazwa) VALUES
  (1, 'wypozyczajacy'),
  (2, 'pracownik_it');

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
