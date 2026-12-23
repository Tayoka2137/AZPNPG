// System wypożyczeń sprzętu MUP – zachowanie widoków (rola A).
// Walidacja w przeglądarce jest tylko wygodą dla użytkownika; serwer sprawdza dane ponownie (FR-07, NFR-02).
'use strict';

document.addEventListener('DOMContentLoaded', function () {

  // FR-04: zmiana filtra typu od razu przeładowuje listę
  document.querySelectorAll('select[data-auto-submit]').forEach(function (pole) {
    pole.addEventListener('change', function () {
      var formId = pole.getAttribute('form');
      var form = formId ? document.getElementById(formId) : pole.form;
      if (!form) { return; }
      if (typeof form.requestSubmit === 'function') {
        form.requestSubmit();
      } else {
        form.submit();
      }
    });
  });

  // UC-05 krok 3 / UC-07: potwierdzenie przed wysłaniem formularza
  document.querySelectorAll('form.js-potwierdz').forEach(function (form) {
    form.addEventListener('submit', function (e) {
      if (!window.confirm(form.dataset.pytanie || 'Czy na pewno?')) { e.preventDefault(); }
    });
  });

  // M2 / UC-03: panel rezerwacji
  var panel = document.getElementById('panel-rezerwacji');
  if (!panel) { return; }

  var form = document.getElementById('form-rezerwacji');
  var idSprzetu = document.getElementById('rez-id');
  var nazwa = document.getElementById('rez-nazwa');
  var dataPocz = document.getElementById('data_pocz');
  var czasRez = document.getElementById('czas_rez');
  var blad = document.getElementById('rez-blad');

  function dzisiaj() {
    var d = new Date();
    var mm = String(d.getMonth() + 1).padStart(2, '0');
    var dd = String(d.getDate()).padStart(2, '0');
    return d.getFullYear() + '-' + mm + '-' + dd;
  }

  function pokazBlad(tekst, pole) {
    blad.textContent = tekst;
    blad.hidden = false;
    [dataPocz, czasRez].forEach(function (p) { p.removeAttribute('aria-invalid'); });
    if (pole) { pole.setAttribute('aria-invalid', 'true'); pole.focus(); }
  }

  function ukryjBlad() {
    blad.hidden = true;
    blad.textContent = '';
    [dataPocz, czasRez].forEach(function (p) { p.removeAttribute('aria-invalid'); });
  }

  // RB3: data początku nie wcześniejsza niż dziś; RB2: czas rezerwacji 1–30 dni
  function waliduj() {
    if (!idSprzetu.value) { pokazBlad('Wybierz sprzęt z listy.', null); return false; }
    if (!dataPocz.value) { pokazBlad('Podaj datę początku rezerwacji.', dataPocz); return false; }
    if (dataPocz.value < dzisiaj()) { pokazBlad('Data początku nie może być wcześniejsza niż dziś.', dataPocz); return false; }
    var dni = Number(czasRez.value);
    if (czasRez.value === '' || !Number.isInteger(dni) || dni < 1 || dni > 30) {
      pokazBlad('Czas rezerwacji musi wynosić od 1 do 30 dni', czasRez);
      return false;
    }
    ukryjBlad();
    return true;
  }

  document.querySelectorAll('.js-rezerwuj').forEach(function (przycisk) {
    przycisk.addEventListener('click', function () {
      form.reset();
      ukryjBlad();
      idSprzetu.value = przycisk.dataset.id;
      nazwa.textContent = przycisk.dataset.nazwa;
      dataPocz.min = dzisiaj();
      dataPocz.value = dzisiaj();
      panel.hidden = false;
      panel.scrollIntoView({ behavior: 'smooth', block: 'nearest' });
      dataPocz.focus();
    });
  });

  document.getElementById('rez-anuluj').addEventListener('click', function () {
    form.reset();
    ukryjBlad();
    panel.hidden = true;
  });

  form.addEventListener('submit', function (e) {
    if (!waliduj()) { e.preventDefault(); }
  });
});
