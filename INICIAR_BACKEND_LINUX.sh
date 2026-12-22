#!/usr/bin/env bash
set -euo pipefail
# Sin argumentos: migración normal, sin datos de demostración.
if [[ $# -gt 1 ]] || [[ $# -eq 1 && "$1" != "--demo" ]]; then
    echo "Uso: ./INICIAR_BACKEND_LINUX.sh [--demo]" >&2
    exit 2
fi
cd "$(dirname "$0")/backend"
if [[ ! -x .venv/bin/python ]]; then python3 -m venv .venv; fi
py=.venv/bin/python
if ! cmp -s requirements.txt .venv/installed.txt; then
    "$py" -m pip install -r requirements.txt
    cp requirements.txt .venv/installed.txt
fi
if [[ ! -e .env ]]; then "$py" configure.py; fi
"$py" setup_db.py "$@"
exec "$py" main.py
