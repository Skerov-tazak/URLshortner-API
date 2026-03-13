#!/bin/bash

# 1. Enforce strict execution parameters
set -euo pipefail

# 2. Define target directory and database credentials
# Defaults to a 'migrations' folder in the current directory if no argument is provided
MIGRATIONS_DIR="${1:-./migration}"

DB_HOST="${DB_HOST:-localhost}"
DB_PORT="${DB_PORT:-5432}"
DB_USER="${DB_USER:-xyz}"
DB_NAME="${DB_NAME:-abc}"
export PGPASSWORD="${DB_PASSWORD:-ccc}"

# 3. Validate directory existence
if [[ ! -d "$MIGRATIONS_DIR" ]]; then
    echo "CRITICAL ERROR: Migration directory '$MIGRATIONS_DIR' does not exist." >&2
    exit 1
fi

echo "Initiating database migrations from: $MIGRATIONS_DIR"

# 4. Locate, sort, and execute files
# -print0 and read -d '' safely handle filenames with spaces
# sort -z -V enforces Version sorting (treating V2 before V10)
find "$MIGRATIONS_DIR" -maxdepth 1 -name "*.sql" -print0 | sort -z -V | while IFS= read -r -d '' file; do
    
    filename=$(basename "$file")
    echo "Applying migration: $filename..."
    
    # Execute via psql with strict error handling
    psql -h "$DB_HOST" -p "$DB_PORT" -U "$DB_USER" -d "$DB_NAME" \
         --no-password \
         --set ON_ERROR_STOP=1 \
         --file "$file"
         
    echo "Migration $filename applied successfully."
    
done

echo "SUCCESS: All migration scripts executed in strict sequential order."
