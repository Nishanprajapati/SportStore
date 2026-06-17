#!/usr/bin/env bash
set -euo pipefail

SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"

echo "Creating MySQL database and user for the ecommerce app..."
sudo mysql < "${SCRIPT_DIR}/setup-mysql.sql"
echo "Done. Start the app with: ./mvnw spring-boot:run"
