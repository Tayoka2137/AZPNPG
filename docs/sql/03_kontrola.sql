-- =====================================================================
-- Zapytania kontrolne (Etap 04) – tylko odczyt, nie zmieniają danych.
-- Uruchomienie: opis w README.md, sekcja „Zapytania kontrolne”.
-- =====================================================================
USE wypozyczalnia;
SET NAMES utf8mb4;

-- K1: kontrola RB4 – oczekiwane 0 wierszy
SELECT id_sprzetu, COUNT(*) FROM rezerwacja
WHERE status_rez IN ('aktywna','wydana') GROUP BY id_sprzetu HAVING COUNT(*) > 1;

-- K2: terminowość zwrotów (FR-13)
SELECT r.id_rezerwacji, s.nazwa, r.status_rez,
       r.data_pocz + INTERVAL r.czas_rez DAY AS termin_zwrotu,
       GREATEST(DATEDIFF(COALESCE(r.data_zwrotu, CURDATE()),
                         r.data_pocz + INTERVAL r.czas_rez DAY), 0) AS dni_przetrzymania
FROM rezerwacja r JOIN sprzet s ON s.id_sprzetu = r.id_sprzetu
WHERE r.status_rez IN ('wydana','zwrocona');
