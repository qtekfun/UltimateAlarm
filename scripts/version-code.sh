#!/usr/bin/env bash
# Prints the version code of a version (default: appVersion from gradle.properties). Same formula as app/build.gradle.kts:
# (MAJOR*10000 + MINOR*100 + PATCH) * 100 + 99.
set -euo pipefail
cd "$(dirname "$0")/.."

version="${1:-$(grep '^appVersion=' gradle.properties | cut -d= -f2)}"
if [[ ! "$version" =~ ^([0-9]+)\.([0-9]+)\.([0-9]+)$ ]]; then
  echo "error: '$version' is not MAJOR.MINOR.PATCH" >&2
  exit 1
fi
echo $(( (BASH_REMATCH[1] * 10000 + BASH_REMATCH[2] * 100 + BASH_REMATCH[3]) * 100 + 99 ))
