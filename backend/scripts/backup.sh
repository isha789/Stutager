#!/bin/bash

# Stop execution if a command fails.
set -euo pipefail

# Restrict permissions for newly created files.
umask 077

# Resolve the backend directory from the script location.
SCRIPT_DIR="$(cd -- "$(dirname -- "${BASH_SOURCE[0]}")" && pwd)"
BASE_DIR="$(cd -- "$SCRIPT_DIR/.." && pwd)"

# Project directories.
DATA_FILE="$BASE_DIR/data/db.json"
BACKUP_DIR="$BASE_DIR/backups"

# Create the backup directory if it does not exist.
mkdir -p "$BACKUP_DIR"

# Generate a filename using the current date and time.
DATE=$(date +"%Y-%m-%d_%H-%M-%S")
BACKUP_FILE="$BACKUP_DIR/db_$DATE.json"

# Check that the database exists and is not empty.
if [ ! -s "$DATA_FILE" ]; then
    echo "ERROR: Database file missing or empty."
    exit 1
fi

# Create a temporary backup.
TEMP_FILE=$(mktemp "$BACKUP_DIR/.backup_XXXXXX")
trap 'rm -f "$TEMP_FILE"' EXIT

cp "$DATA_FILE" "$TEMP_FILE"

# Validate the JSON before saving the backup.
if ! python3 -m json.tool "$TEMP_FILE" > /dev/null; then
    echo "ERROR: Invalid JSON."
    exit 1
fi

# Save the validated backup.
mv "$TEMP_FILE" "$BACKUP_FILE"

# Keep only the seven most recent backups.
mapfile -t BACKUPS < <(
    find "$BACKUP_DIR" -maxdepth 1 -type f \
        -name 'db_????-??-??_??-??-??.json' | sort -r
)

for OLD_BACKUP in "${BACKUPS[@]:7}"; do
    rm -- "$OLD_BACKUP"
done

echo "Backup completed successfully: $BACKUP_FILE"
