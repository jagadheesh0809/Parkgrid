#!/bin/sh
set -eu

if [ -n "${DATABASE_URL:-}" ] && [ -z "${DB_URL:-}" ]; then
  case "$DATABASE_URL" in
    postgresql://*)
      database_address=${DATABASE_URL#postgresql://}
      database_address=${database_address#*@}
      database_address=${database_address%%\?*}
      DB_URL="jdbc:postgresql://${database_address}"
      export DB_URL
      ;;
    *)
      printf '%s\n' "DATABASE_URL must use the postgresql:// scheme" >&2
      exit 1
      ;;
  esac
fi

exec java -jar /app/app.jar
