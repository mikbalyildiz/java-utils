# json-arac

[Türkçe](#türkçe) | [English](#english)

---

## Türkçe

### Nedir?

`json-arac`, komut satırı için küçük bir JSON çakısıdır. Hiçbir harici kütüphane kullanmaz;
RFC 8259'a uygun, elle yazılmış bir ayrıştırıcı içerir. Hatalı bir belgede sorunun yerini
**satır:sütun** ve bir **şapka (^)** işaretiyle gösterir. Sayılar kaynakta nasıl yazıldıysa
öyle korunur (`92.50` hâlâ `92.50`), anahtar sırası değişmez.

### Gereksinimler

- Java 17 veya üzeri
- Maven 3.8+

### Çalıştırma

```bash
mvn -q compile exec:java -Dexec.args="bicimle ornek/veri.json"
```

Ya da jar oluşturup doğrudan çalıştırın:

```bash
mvn -q package -DskipTests
java -jar target/json-arac.jar sorgu '.ogrenciler[0].ad' ornek/veri.json
cat ornek/veri.json | java -jar target/json-arac.jar sikistir
```

Dosya verilmezse (ya da `-` verilirse) standart girdi okunur.

### Komutlar

| Komut | Açıklama | Örnek |
|---|---|---|
| `bicimle [--girinti N]` | Girintili yazdırır (varsayılan 2) | `json-arac bicimle --girinti 4 veri.json` |
| `sikistir` | Tüm boşlukları atar, tek satır | `json-arac sikistir veri.json` |
| `dogrula` | Doğrular; hatada satır:sütun gösterir | `json-arac dogrula bozuk.json` |
| `sorgu <yol>` | Yol ifadesiyle değer seçer | `json-arac sorgu '.ogrenciler[*].ad' veri.json` |
| `csv` | Nesne dizisini CSV'ye çevirir | `json-arac sorgu .ogrenciler veri.json \| json-arac csv` |
| `anahtarlar` | Kök nesnenin anahtarlarını listeler | `json-arac anahtarlar veri.json` |

Yol söz dizimi: `.` (tüm belge), `.ad` (üye), `["tam ad"]` (boşluklu anahtar),
`[0]`, `[-1]` (dizin; negatifler sondan sayar), `[*]` (tüm öğeler).

Çıkış kodları: `0` başarılı, `1` geçersiz JSON / sonuç yok / dosya bulunamadı, `2` hatalı kullanım.

#### Örnek çıktılar

```text
$ json-arac sorgu '.ogrenciler[*].ad' ornek/veri.json
"Ayşe"
"Mehmet"
"Zeynep"

$ json-arac sorgu .ogrenciler ornek/veri.json | json-arac csv
ad,soyad,sinif,ortalama,kulupler,burslu
Ayşe,Yılmaz,11,92.50,"[""satranç"",""robotik""]",
Mehmet,Demir,10,78.25,[],
Zeynep,"Kaya, Öztürk",12,88.0,"[""tiyatro""]",true

$ json-arac anahtarlar ornek/veri.json
okul
sehir
kurulus
aktif
ogrenciler
mudur

$ json-arac dogrula bozuk.json
bozuk.json:3:3: ',' veya '}' bekleniyordu, bulunan '"'
    "yas": 3
    ^
```

CSV çıktısı RFC 4180'e uyar: satırlar `CRLF` ile biter, başlık tüm kayıtlardaki anahtarların
birleşimidir, `null` ve eksik alanlar boş hücre olur, iç içe değerler sıkıştırılmış JSON olarak yazılır.

### Testler

```bash
mvn -q test
```

Testler ayrıştırıcıyı (unicode kaçışları, vekil çiftler, sayı biçimleri, derin iç içelik,
hata konumları), biçimlendirici/sıkıştırıcı gidiş-dönüşünü, sorguları ve CSV dönüşümünü kapsar.

### Lisans

MIT. Ayrıntılar için [LICENSE](LICENSE) dosyasına bakın.

---

## English

### What is it?

`json-arac` ("JSON tool" in Turkish) is a small JSON swiss-army knife for the command line.
It has no dependencies and ships a hand-written, RFC 8259 compliant parser. Errors in a
malformed document are reported with **line:column** and a **caret (^)**. Numbers keep their
original spelling (`92.50` stays `92.50`) and key order is preserved.

### Requirements

- Java 17 or newer
- Maven 3.8+

### Running

```bash
mvn -q compile exec:java -Dexec.args="bicimle ornek/veri.json"
```

Or build the jar and run it directly:

```bash
mvn -q package -DskipTests
java -jar target/json-arac.jar sorgu '.ogrenciler[0].ad' ornek/veri.json
cat ornek/veri.json | java -jar target/json-arac.jar sikistir
```

Without a file argument (or with `-`) the input is read from stdin.

### Commands

| Command | Meaning | Example |
|---|---|---|
| `bicimle [--girinti N]` | Pretty print (indent 2 by default) | `json-arac bicimle --girinti 4 data.json` |
| `sikistir` | Minify to a single line | `json-arac sikistir data.json` |
| `dogrula` | Validate; report line:column on error | `json-arac dogrula broken.json` |
| `sorgu <path>` | Select values with a path expression | `json-arac sorgu '.ogrenciler[*].ad' data.json` |
| `csv` | Convert an array of objects to CSV | `json-arac sorgu .ogrenciler data.json \| json-arac csv` |
| `anahtarlar` | List the keys of the root object | `json-arac anahtarlar data.json` |

Path syntax: `.` (whole document), `.name` (member), `["full name"]` (key with spaces),
`[0]`, `[-1]` (index; negatives count from the end), `[*]` (every element).

Exit codes: `0` success, `1` invalid JSON / no match / file not found, `2` usage error.

#### Sample output

```text
$ json-arac sorgu '.ogrenciler[0].ad' ornek/veri.json
"Ayşe"

$ json-arac sikistir ornek/veri.json
{"okul":"Atatürk Anadolu Lisesi","sehir":"İzmir","kurulus":1965,"aktif":true,"ogrenciler":[...],"mudur":null}

$ echo '[1,2' | json-arac dogrula
<stdin>:2:1: ',' veya ']' bekleniyordu, bulunan dosya sonu
```

See the Turkish section above for more examples. CSV output follows RFC 4180: rows end with
`CRLF`, the header is the union of keys across all records, `null` and missing members become
empty cells, and nested values are embedded as compact JSON.

### Tests

```bash
mvn -q test
```

The suite covers the parser (unicode escapes, surrogate pairs, number grammar, deep nesting,
error positions), pretty/compact round trips, queries and CSV conversion.

### License

MIT. See [LICENSE](LICENSE).
