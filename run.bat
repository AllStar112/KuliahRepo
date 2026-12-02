@echo off
setlocal EnableDelayedExpansion
chcp 65001 >nul
cd /d "%~dp0"

set "PORT=%1"
if "%PORT%"=="" set "PORT=8080"

set "PYTHON_EXE="

:: 1. Cek runtime portable lokal terlebih dahulu
if exist ".runtime\python\python.exe" (
    ".runtime\python\python.exe" -c "import sys, sqlite3; assert sys.version_info >= (3, 8)" >nul 2>&1
    if !errorlevel! equ 0 set "PYTHON_EXE=%CD%\.runtime\python\python.exe"
)

:: 2. Cek Python sistem (abaikan alias Microsoft Store)
if not defined PYTHON_EXE (
    python -c "import sys, sqlite3; assert sys.version_info >= (3, 8)" >nul 2>&1
    if !errorlevel! equ 0 set "PYTHON_EXE=python"
)

if not defined PYTHON_EXE (
    py -3 -c "import sys, sqlite3; assert sys.version_info >= (3, 8)" >nul 2>&1
    if !errorlevel! equ 0 set "PYTHON_EXE=py -3"
)

:: 3. Jika belum ada Python, unduh otomatis Python Portable (tanpa perlu install manual / admin)
if not defined PYTHON_EXE (
    echo [KuliahRepo] Python belum ditemukan. Mengunduh runtime portable otomatis...
    if not exist ".runtime" mkdir ".runtime"
    set "PY_URL=https://www.python.org/ftp/python/3.12.8/python-3.12.8-embed-amd64.zip"
    set "PY_ZIP=%CD%\.runtime\python-embed.zip"

    powershell -NoProfile -ExecutionPolicy Bypass -Command ^
      "[Net.ServicePointManager]::SecurityProtocol = [Net.SecurityProtocolType]::Tls12; Invoke-WebRequest -Uri '%PY_URL%' -OutFile '!PY_ZIP!'; Expand-Archive -Path '!PY_ZIP!' -DestinationPath '%CD%\.runtime\python' -Force; Remove-Item '!PY_ZIP!' -Force"

    if not exist ".runtime\python\python.exe" (
        echo [ERROR] Gagal mengunduh runtime portable. Pastikan koneksi internet aktif.
        pause
        exit /b 1
    )

    :: Aktifkan import direktori proyek pada Python embeddable
    for %%F in (".runtime\python\python*._pth") do (
        echo .>> "%%F"
        echo ..\..>> "%%F"
    )
    set "PYTHON_EXE=%CD%\.runtime\python\python.exe"
    echo [KuliahRepo] Runtime portable siap digunakan.
)

:: Buka browser secara otomatis setelah server siap
start "" cmd /c "timeout /t 2 /nobreak >nul && start http://localhost:%PORT%"

:: Jalankan aplikasi
%PYTHON_EXE% app.py %PORT%
