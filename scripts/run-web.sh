#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")/.."
mkdir -p data
if ! command -v mvn >/dev/null 2>&1; then echo 'Maven 3.9+ is required. Install it from https://maven.apache.org/install.html'; exit 1; fi
mvn spring-boot:run
