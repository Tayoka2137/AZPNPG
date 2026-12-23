#!/usr/bin/env sh
set -eu

SERVICE_NAME="mariadb"

docker compose up -d --build


i=0
found=0
while [ "$i" -lt 60 ]; do
  logs="$(docker compose logs --no-color "$SERVICE_NAME" 2>&1 || true)"
  if printf '%s\n' "$logs" | grep -q "KONTO ADMIN:"; then
    printf '\n'
    printf '%s\n' "$logs" | grep -C 2 "KONTO ADMIN:" | tail -n 5
    printf '\n'
    found=1
    break
  fi
  i=$((i + 1))
  sleep 1
done

if [ "$found" -eq 0 ]; then
  printf 'Uwaga: nie wykryto nowego hasla admina w logach %s (baza uprzednio zainicjalizowana).\n' "$SERVICE_NAME" >&2
fi