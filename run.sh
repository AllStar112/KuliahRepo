#!/usr/bin/env bash
set -e

cd "$(dirname "$0")"

if ! command -v javac >/dev/null 2>&1 || ! command -v java >/dev/null 2>&1; then
    echo "[ERROR] JDK 17+ belum terpasang atau javac/java tidak ditemukan di PATH."
    exit 1
fi

mkdir -p lib bin

download_jar() {
    local filename="$1"
    local url="$2"
    if [ ! -f "lib/$filename" ]; then
        echo "  Mengunduh $filename..."
        curl -fL "$url" -o "lib/$filename"
    fi
}

echo "[1/3] Memeriksa library di folder lib/..."
download_jar "flatlaf-3.5.4.jar" "https://repo1.maven.org/maven2/com/formdev/flatlaf/3.5.4/flatlaf-3.5.4.jar"
download_jar "pdfbox-app-2.0.32.jar" "https://repo1.maven.org/maven2/org/apache/pdfbox/pdfbox-app/2.0.32/pdfbox-app-2.0.32.jar"
download_jar "poi-5.2.5.jar" "https://repo1.maven.org/maven2/org/apache/poi/poi/5.2.5/poi-5.2.5.jar"
download_jar "poi-ooxml-5.2.5.jar" "https://repo1.maven.org/maven2/org/apache/poi/poi-ooxml/5.2.5/poi-ooxml-5.2.5.jar"
download_jar "poi-ooxml-lite-5.2.5.jar" "https://repo1.maven.org/maven2/org/apache/poi/poi-ooxml-lite/5.2.5/poi-ooxml-lite-5.2.5.jar"
download_jar "xmlbeans-5.2.0.jar" "https://repo1.maven.org/maven2/org/apache/xmlbeans/xmlbeans/5.2.0/xmlbeans-5.2.0.jar"
download_jar "commons-compress-1.26.2.jar" "https://repo1.maven.org/maven2/org/apache/commons/commons-compress/1.26.2/commons-compress-1.26.2.jar"
download_jar "commons-collections4-4.4.jar" "https://repo1.maven.org/maven2/org/apache/commons/commons-collections4/4.4/commons-collections4-4.4.jar"
download_jar "commons-io-2.15.0.jar" "https://repo1.maven.org/maven2/commons-io/commons-io/2.15.0/commons-io-2.15.0.jar"
download_jar "commons-codec-1.16.0.jar" "https://repo1.maven.org/maven2/commons-codec/commons-codec/1.16.0/commons-codec-1.16.0.jar"
download_jar "commons-lang3-3.14.0.jar" "https://repo1.maven.org/maven2/org/apache/commons/commons-lang3/3.14.0/commons-lang3-3.14.0.jar"
download_jar "commons-math3-3.6.1.jar" "https://repo1.maven.org/maven2/org/apache/commons/commons-math3/3.6.1/commons-math3-3.6.1.jar"
download_jar "log4j-api-2.21.1.jar" "https://repo1.maven.org/maven2/org/apache/logging/log4j/log4j-api/2.21.1/log4j-api-2.21.1.jar"
download_jar "SparseBitSet-1.3.jar" "https://repo1.maven.org/maven2/com/zaxxer/SparseBitSet/1.3/SparseBitSet-1.3.jar"
download_jar "curvesapi-1.08.jar" "https://repo1.maven.org/maven2/com/github/virtuald/curvesapi/1.08/curvesapi-1.08.jar"

echo "[2/3] Mengompilasi source code Java..."
find src -name "*.java" -exec printf '"%s"
' {} + > sources.txt
javac -encoding UTF-8 -d bin -cp "lib/*" @sources.txt
rm -f sources.txt

echo "[3/3] Menjalankan KuliahRepo Desktop..."
java -cp "bin:lib/*" MainApp
