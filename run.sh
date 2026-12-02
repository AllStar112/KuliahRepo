#!/usr/bin/env bash
set -e

cd "$(dirname "$0")"
PORT="${1:-${PORT:-8080}}"
PYTHON_EXE=""

check_python() {
  "$1" -c "import sys, sqlite3; assert sys.version_info >= (3, 8)" >/dev/null 2>&1
}

# 1. Cek runtime portable lokal
if [ -x ".runtime/python/bin/python3" ] && check_python ".runtime/python/bin/python3"; then
  PYTHON_EXE=".runtime/python/bin/python3"
fi

# 2. Cek Python3 bawaan Linux
if [ -z "$PYTHON_EXE" ] && command -v python3 >/dev/null 2>&1 && check_python "python3"; then
  PYTHON_EXE="python3"
fi

# 3. Jika belum ada, unduh Python standalone portable otomatis (tanpa sudo/apt)
if [ -z "$PYTHON_EXE" ]; then
  echo "[KuliahRepo] Python 3.8+ (dengan sqlite3) belum ditemukan. Mengunduh runtime portable..."
  ARCH="$(uname -m)"
  case "$ARCH" in
    x86_64|amd64)  ARCH_TAG="x86_64" ;;
    aarch64|arm64) ARCH_TAG="aarch64" ;;
    *)
      echo "[ERROR] Arsitektur CPU tidak didukung untuk unduh otomatis: $ARCH"
      exit 1
      ;;
  esac

  mkdir -p .runtime
  PY_URL="https://github.com/indygreg/python-build-standalone/releases/download/20241206/cpython-3.12.8+20241206-${ARCH_TAG}-unknown-linux-gnu-install_only_stripped.tar.gz"
  PY_TAR=".runtime/python.tar.gz"

  if command -v curl >/dev/null 2>&1; then
    curl -fsSL "$PY_URL" -o "$PY_TAR"
  elif command -v wget >/dev/null 2>&1; then
    wget -qO "$PY_TAR" "$PY_URL"
  else
    echo "[ERROR] Diperlukan curl atau wget untuk mengunduh runtime portable."
    exit 1
  fi

  tar -xzf "$PY_TAR" -C .runtime
  rm -f "$PY_TAR"

  if [ ! -x ".runtime/python/bin/python3" ]; then
    echo "[ERROR] Ekstraksi runtime portable gagal."
    exit 1
  fi

  PYTHON_EXE=".runtime/python/bin/python3"
  echo "[KuliahRepo] Runtime portable siap digunakan."
fi

exec "$PYTHON_EXE" app.py "$PORT"
