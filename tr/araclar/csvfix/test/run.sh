#!/bin/sh
# Birkaç örnek dosyayı çevirir ve sonuçları Excel'in ve diğer araçların
# beklediğiyle karşılaştırır. csvfix klasöründen çalıştırın: sh test/run.sh
set -eu
cd "$(dirname "$0")/.."
tmp=$(mktemp -d)
trap 'rm -rf "$tmp"' EXIT

fail() { echo "FAIL: $1"; exit 1; }

# Türkçe Excel'in kaydettiği gibi noktalı virgüllü Windows-1254 (bazı
# kabuklardaki printf \x anlamadığı için sekizlik kaçışlar kullanılıyor).
printf 'Ad;Soyad;\336ehir\r\n\335smail;I\376\375k;\335zmir\r\nG\374l;\307elik;"Mu\376, Bitlis"\r\n' > "$tmp/excel.csv"
java CsvFix.java --standard -o "$tmp/out.csv" "$tmp/excel.csv" 2>/dev/null
expected='Ad,Soyad,Şehir
İsmail,Işık,İzmir
Gül,Çelik,"Muş, Bitlis"'
[ "$(cat "$tmp/out.csv")" = "$expected" ] || fail "Windows-1254'ten UTF-8'e"

# Virgüllü, tırnak içinde satır sonu ve ikilenmiş tırnak içeren UTF-8, Excel'e.
printf 'name,note\n"Ayşe","line one\nline two"\nÖmer,"say ""merhaba"""\n' > "$tmp/utf8.csv"
java CsvFix.java -o "$tmp/excel-out.csv" "$tmp/utf8.csv" 2>/dev/null
head -c 3 "$tmp/excel-out.csv" | od -An -tx1 | grep -q 'ef bb bf' || fail "BOM eksik"
grep -q 'Ömer;"say ""merhaba"""' "$tmp/excel-out.csv" || fail "tırnaklar korunmadı"

# --info yalnızca raporlar, dosya yazmaz.
info=$(java CsvFix.java --info "$tmp/excel.csv")
echo "$info" | grep -q 'Windows-1254' || fail "--info kodlama"
echo "$info" | grep -q '3 sat.\{1,2\}r, 3 s.\{1,2\}tun' || fail "--info boyut"

# Bozuk bir dosya sıfırdan farklı çıkış koduyla bildirilir.
printf 'a,"never closed\n' > "$tmp/bad.csv"
if java CsvFix.java -o - "$tmp/bad.csv" >/dev/null 2>&1; then fail "bozuk dosya kabul edildi"; fi

echo "csvfix: tüm testler geçti"
