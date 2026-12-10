# not-defteri

Öğretmenler için sıfır bağımlılıklı, Java 17 ile yazılmış komut satırı not defteri.
Bir sınıf listesini CSV dosyasından okur, ağırlıklı ortalamayı ve harf notunu hesaplar,
sınıf istatistiklerini çıkarır; sonuçları konsolda tablo olarak, CSV olarak ve yazdırılabilir
tek dosyalık bir HTML rapor olarak sunar.

## Özellikler

- CSV okuma: UTF-8 (BOM'lu/BOM'suz) veya Windows-1254 kodlaması, `;` ya da `,` ayırıcı otomatik algılanır.
- Ondalık virgül desteği (`70,5`), Türkçe sütun adları (`Ödev` → `odev`).
- Ayarlanabilir ağırlıklar (`--agirlik vize=40,final=60`), geçme notu ve final barajı.
- Harf notları (AA BA BB CB CC DC DD FD FF), tablo tamamen değiştirilebilir.
- İstatistikler: ortalama, medyan, standart sapma, en yüksek/en düşük, başarı oranı,
  harf dağılımı ve metin histogramı.
- Çıktılar: konsol tablosu, `--cikti rapor.csv`, `--html rapor.html`.

## Gereksinimler

- Java 17 veya üzeri
- Maven 3.8 veya üzeri

## Hızlı başlangıç

```bash
mvn -q compile exec:java -Dexec.args="ornek/sinif.csv"
```

Jar ile çalıştırma:

```bash
mvn -q package
java -jar target/not-defteri-1.0.0.jar ornek/sinif.csv --html rapor.html --cikti rapor.csv
```

## Örnek çıktı

```
Not Defteri - sinif.csv
Ağırlıklar: vize %40, final %60 | Geçme: 50 | Final barajı: 50

+---------+----------------+------+-------+------+----------+------+------------------------------+
|      No | Ad Soyad       | Vize | Final | Ödev | Ortalama | Harf | Durum                        |
+---------+----------------+------+-------+------+----------+------+------------------------------+
| 2024101 | Ayşe Yılmaz    |   78 |    85 |   90 |    82,20 |   BB | Geçti                        |
| 2024102 | Mehmet Kaya    |   45 |    52 |   60 |    49,20 |   FF | Kaldı (Ortalama yetersiz)    |
| 2024103 | Zeynep Demir   |   92 |    96 |  100 |    94,40 |   AA | Geçti                        |
| 2024104 | Mustafa Çelik  |   60 |    48 |   70 |    52,80 |   FF | Kaldı (Final barajı altında) |
| ...     |                |      |       |      |          |      |                              |
| 2024112 | Oğuz Aslan     |   29 |     - |   40 |    11,60 |   FF | Kaldı (Finale girmedi)       |
| ...     |                |      |       |      |          |      |                              |
+---------+----------------+------+-------+------+----------+------+------------------------------+

Sınıf istatistikleri
  Öğrenci sayısı : 25
  Ortalama       : 67,31
  Medyan         : 68,80
  Standart sapma : 18,77
  En yüksek      : 94,40
  En düşük       : 11,60
  Geçen          : 20 / 25 (%80)

Harf dağılımı
  AA    2  ████████████
  BA    3  ██████████████████
  BB    3  ██████████████████
  CB    2  ████████████
  CC    2  ████████████
  DC    3  ██████████████████
  DD    1  ██████
  FD    4  ████████████████████████
  FF    5  ██████████████████████████████
```

## CSV biçimi

```
no;ad;soyad;vize;final;odev
2024101;Ayşe;Yılmaz;78;85;90
2024117;Gizem;Özdemir;70,5;72;80
2024112;Oğuz;Aslan;29;;40
```

- Zorunlu sütunlar: `no`, `ad`, `soyad`. Diğer tüm sütunlar (ör. `vize`, `final`, `odev`, `proje`) not sütunudur.
- Sütun sırası ve büyük/küçük harf önemli değildir.
- Notlar 0–100 aralığındadır. Boş hücre, `-` veya `G` "girmedi" anlamına gelir ve ortalamada 0 sayılır.
- `#` ile başlayan satırlar yorum olarak atlanır.

## Seçenekler

| Seçenek | Varsayılan | Açıklama |
|---|---|---|
| `--agirlik vize=40,final=60` | `vize=40,final=60` | Not ağırlıkları; oransaldır, toplamın 100 olması gerekmez |
| `--gecme 50` | `50` | Geçmek için gereken en düşük ağırlıklı ortalama |
| `--final-min 50` | `50` | Finalden alınması gereken en düşük not (altında kalan FF alır) |
| `--harf AA=90,BA=85,...,FF=0` | `AA=90,BA=85,BB=80,CB=75,CC=70,DC=65,DD=60,FD=50,FF=0` | Harf notu alt sınırları |
| `--baslik "Metin"` | `Not Defteri - <dosya>` | Rapor başlığı |
| `--cikti rapor.csv` | – | Sonuçları CSV olarak kaydeder (UTF-8 BOM, `;`, Excel uyumlu) |
| `--html rapor.html` | – | Yazdırılabilir, tek dosyalık HTML rapor üretir |
| `-h`, `--yardim` | – | Yardım metnini gösterir |

Geçme kuralı: öğrenci, ağırlıklı ortalaması `--gecme` değerine eşit veya büyükse **ve** final notu
`--final-min` değerine eşit veya büyükse geçer. Finale girmeyen ya da final barajının altında kalan
öğrenci, tablodaki en düşük harfi (varsayılan FF) alır.

Örnek: ödev ve proje içeren bir değerlendirme

```bash
mvn -q compile exec:java -Dexec.args="ornek/sinif.csv --agirlik vize=30,odev=10,final=60 --gecme 60 --final-min 45 --html rapor.html"
```

## Testler

```bash
mvn -q test
```

Testler CSV ayrıştırmayı (kodlama, ayırıcı, tırnak, ondalık virgül), ağırlıklandırmayı, harf notu
sınırlarını, geçme kurallarını, istatistikleri ve uçtan uca rapor üretimini kapsar.

## Lisans

MIT. Ayrıntılar için [LICENSE](LICENSE) dosyasına bakın.

---

## English

`not-defteri` ("grade book") is a zero-dependency Java 17 command-line tool for teachers. It reads a
class list from a CSV file, computes weighted averages and letter grades, produces class statistics,
and prints the results as a console table, a CSV file and a standalone printable HTML report.

### Features

- CSV input in UTF-8 (with or without BOM) or Windows-1254; `;` or `,` separator detected automatically.
- Decimal commas (`70,5`) and Turkish column names (`Ödev` → `odev`) are supported.
- Configurable weights, pass threshold and minimum final-exam score.
- Letter grades (AA BA BB CB CC DC DD FD FF) with a fully configurable table.
- Statistics: mean, median, standard deviation, highest/lowest, pass rate, letter distribution with a text histogram.
- Outputs: console table, `--cikti report.csv`, `--html report.html`.

### Requirements

- Java 17 or newer
- Maven 3.8 or newer

### Run

```bash
mvn -q compile exec:java -Dexec.args="ornek/sinif.csv"
```

Or build the jar and run it directly:

```bash
mvn -q package
java -jar target/not-defteri-1.0.0.jar ornek/sinif.csv --html report.html --cikti report.csv
```

### Sample console output

See the Turkish section above ("Örnek çıktı"); the output is the same regardless of the README language.

### CSV format

- Required columns: `no` (student number), `ad` (first name), `soyad` (last name).
- Every other column (`vize` = midterm, `final`, `odev` = homework, `proje` = project, ...) is a score column.
- Column order and letter case do not matter.
- Scores range from 0 to 100. An empty cell, `-` or `G` means "did not attend" and counts as 0.
- Lines starting with `#` are ignored.

### Options

| Option | Default | Description |
|---|---|---|
| `--agirlik vize=40,final=60` | `vize=40,final=60` | Score weights; relative, they need not sum to 100 |
| `--gecme 50` | `50` | Minimum weighted average required to pass |
| `--final-min 50` | `50` | Minimum final-exam score; below it the student gets the lowest letter |
| `--harf AA=90,BA=85,...,FF=0` | `AA=90,BA=85,BB=80,CB=75,CC=70,DC=65,DD=60,FD=50,FF=0` | Letter grade lower bounds |
| `--baslik "Text"` | `Not Defteri - <file>` | Report title |
| `--cikti report.csv` | – | Write results as CSV (UTF-8 with BOM, `;`, Excel friendly) |
| `--html report.html` | – | Write a standalone printable HTML report |
| `-h`, `--yardim` | – | Show help |

A student passes when the weighted average is at least `--gecme` **and** the final-exam score is at
least `--final-min`. Students who missed the final or scored below the final minimum receive the
lowest letter in the table (FF by default).

### Tests

```bash
mvn -q test
```

The suite covers CSV parsing (encoding, separator, quoting, decimal comma), weighting, letter grade
boundaries, pass rules, statistics and end-to-end report generation.

### License

Released under the MIT License. See [LICENSE](LICENSE).
