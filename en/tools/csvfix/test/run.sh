#!/bin/sh
# Converts a few sample files and compares the results with what Excel and
# other tools expect. Run from the csvfix folder: sh test/run.sh
set -eu
cd "$(dirname "$0")/.."
tmp=$(mktemp -d)
trap 'rm -rf "$tmp"' EXIT

fail() { echo "FAIL: $1"; exit 1; }

# Windows-1254 with semicolons, as Turkish Excel saves it (octal escapes,
# because printf in some shells does not understand \x).
printf 'Ad;Soyad;\336ehir\r\n\335smail;I\376\375k;\335zmir\r\nG\374l;\307elik;"Mu\376, Bitlis"\r\n' > "$tmp/excel.csv"
java CsvFix.java --standard -o "$tmp/out.csv" "$tmp/excel.csv" 2>/dev/null
expected='Ad,Soyad,Şehir
İsmail,Işık,İzmir
Gül,Çelik,"Muş, Bitlis"'
[ "$(cat "$tmp/out.csv")" = "$expected" ] || fail "Windows-1254 to UTF-8"

# UTF-8 with commas, a quoted line break and doubled quotes, to Excel.
printf 'name,note\n"Ayşe","line one\nline two"\nÖmer,"say ""merhaba"""\n' > "$tmp/utf8.csv"
java CsvFix.java -o "$tmp/excel-out.csv" "$tmp/utf8.csv" 2>/dev/null
head -c 3 "$tmp/excel-out.csv" | od -An -tx1 | grep -q 'ef bb bf' || fail "BOM missing"
grep -q 'Ömer;"say ""merhaba"""' "$tmp/excel-out.csv" || fail "quotes not kept"

# --info reports and writes nothing.
info=$(java CsvFix.java --info "$tmp/excel.csv")
echo "$info" | grep -q 'Windows-1254' || fail "--info encoding"
echo "$info" | grep -q '3 rows, 3 columns' || fail "--info size"

# A broken file is reported with a non-zero exit status.
printf 'a,"never closed\n' > "$tmp/bad.csv"
if java CsvFix.java -o - "$tmp/bad.csv" >/dev/null 2>&1; then fail "broken file accepted"; fi

echo "csvfix: all tests passed"
