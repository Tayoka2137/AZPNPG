#!/usr/bin/env sh
set -eu

SEED_FILE="/run/seed/admin_password"
mkdir -p /run/seed

if [ ! -s "$SEED_FILE" ]; then
  ADMIN_PASS="$(tr -dc 'A-Za-z0-9' </dev/urandom | head -c 24)"
  printf '%s' "$ADMIN_PASS" > "$SEED_FILE"
  chmod 600 "$SEED_FILE"
else
  ADMIN_PASS="$(cat "$SEED_FILE")"
fi

echo "============================================================"
echo "KONTO ADMIN: login=admin, haslo=${ADMIN_PASS}"
echo "============================================================"

mariadb -u root -p"${MARIADB_ROOT_PASSWORD}" "${MARIADB_DATABASE:-wypozyczalnia}" <<SQL

INSERT INTO uzytkownik (login, haslo_hash, nazwa, id_roli)
SELECT 'admin', 'PENDING_ARGON2', 'Administrator', r.id_roli
FROM rola r
WHERE r.nazwa = 'ADMIN'
ON DUPLICATE KEY UPDATE nazwa = VALUES(nazwa);
SQL