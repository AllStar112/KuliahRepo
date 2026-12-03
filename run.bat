@echo off
setlocal enabledelayedexpansion
cd /d "%~dp0"

where javac >nul 2>nul
if errorlevel 1 (
    echo [ERROR] JDK 17+ belum terpasang atau javac tidak ditemukan di PATH.
    pause
    exit /b 1
)

if not exist lib mkdir lib
if not exist bin mkdir bin

echo [1/3] Memeriksa library di folder lib\...
call :download "flatlaf-3.5.4.jar" "https://repo1.maven.org/maven2/com/formdev/flatlaf/3.5.4/flatlaf-3.5.4.jar"
call :download "pdfbox-app-2.0.32.jar" "https://repo1.maven.org/maven2/org/apache/pdfbox/pdfbox-app/2.0.32/pdfbox-app-2.0.32.jar"
call :download "poi-5.2.5.jar" "https://repo1.maven.org/maven2/org/apache/poi/poi/5.2.5/poi-5.2.5.jar"
call :download "poi-ooxml-5.2.5.jar" "https://repo1.maven.org/maven2/org/apache/poi/poi-ooxml/5.2.5/poi-ooxml-5.2.5.jar"
call :download "poi-ooxml-lite-5.2.5.jar" "https://repo1.maven.org/maven2/org/apache/poi/poi-ooxml-lite/5.2.5/poi-ooxml-lite-5.2.5.jar"
call :download "xmlbeans-5.2.0.jar" "https://repo1.maven.org/maven2/org/apache/xmlbeans/xmlbeans/5.2.0/xmlbeans-5.2.0.jar"
call :download "commons-compress-1.26.2.jar" "https://repo1.maven.org/maven2/org/apache/commons/commons-compress/1.26.2/commons-compress-1.26.2.jar"
call :download "commons-collections4-4.4.jar" "https://repo1.maven.org/maven2/org/apache/commons/commons-collections4/4.4/commons-collections4-4.4.jar"
call :download "commons-io-2.15.0.jar" "https://repo1.maven.org/maven2/commons-io/commons-io/2.15.0/commons-io-2.15.0.jar"
call :download "commons-codec-1.16.0.jar" "https://repo1.maven.org/maven2/commons-codec/commons-codec/1.16.0/commons-codec-1.16.0.jar"
call :download "commons-lang3-3.14.0.jar" "https://repo1.maven.org/maven2/org/apache/commons/commons-lang3/3.14.0/commons-lang3-3.14.0.jar"
call :download "commons-math3-3.6.1.jar" "https://repo1.maven.org/maven2/org/apache/commons/commons-math3/3.6.1/commons-math3-3.6.1.jar"
call :download "log4j-api-2.21.1.jar" "https://repo1.maven.org/maven2/org/apache/logging/log4j/log4j-api/2.21.1/log4j-api-2.21.1.jar"
call :download "SparseBitSet-1.3.jar" "https://repo1.maven.org/maven2/com/zaxxer/SparseBitSet/1.3/SparseBitSet-1.3.jar"
call :download "curvesapi-1.08.jar" "https://repo1.maven.org/maven2/com/github/virtuald/curvesapi/1.08/curvesapi-1.08.jar"

echo [2/3] Mengompilasi source code Java...
if exist sources.txt del sources.txt
for /r src %%f in (*.java) do echo "%%f">> sources.txt
javac -encoding UTF-8 -d bin -cp "lib/*" @sources.txt
if errorlevel 1 (
    del sources.txt
    echo [ERROR] Kompilasi gagal.
    pause
    exit /b 1
)
del sources.txt

echo [3/3] Menjalankan KuliahRepo Desktop...
java -cp "bin;lib/*" MainApp
exit /b 0

:download
if not exist "lib\%~1" (
    echo   Mengunduh %~1...
    curl -fL "%~2" -o "lib\%~1"
    if errorlevel 1 (
        echo [ERROR] Gagal mengunduh %~1. Periksa koneksi internet.
        pause
        exit /b 1
    )
)
goto :eof
