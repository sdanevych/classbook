#!/bin/bash

set -e

host="$1"
user="$2"
shift 2

echo "Waiting for PostgreSQL at ${host}..."

until pg_isready -h "$host" -U "$user" --timeout=5 --quiet "$@"; do
  echo "PostgreSQL is not ready yet, waiting..."
  sleep 2
done

echo "PostgreSQL is ready!"