# sinav-hazirla

Öğretmenler için bağımlılıksız bir Java 17 komut satırı aracı. Düz metin bir soru
bankasından karıştırılmış, yazdırmaya hazır sınav kitapçıkları (A, B, C...) ve cevap
anahtarı üretir; öğrenci cevaplarını da puanlar.

*English version below.*

## Ne işe yarar?

- Markdown benzeri basit bir dosyadan çoktan seçmeli soruları okur (4 veya 5 seçenek).
- İstenen sayıda kitapçık üretir; her kitapçıkta **soru sırası** ve **seçenek sırası** karışıktır.
- Her kitapçık tek başına açılabilen, A4'e göre düzenlenmiş bir HTML dosyasıdır
  (okul, ders, tarih, ad soyad, numara, sınıf alanları başlıkta yer alır).
- Cevap anahtarını hem HTML hem CSV olarak yazar.
- Öğrenci cevaplarının bulunduğu bir CSV dosyasını puanlar.

## Neden?

Kopya riskini azaltmak için farklı kitapçık hazırlamak elle saatler süren, hataya açık bir iş.
Kelime işlemcide seçenekleri karıştırırken cevap anahtarını şaşırmak çok kolay. Bu araç
karıştırmayı bir **tohum** (`--tohum`) değerine bağlar: aynı soru dosyası, aynı ayarlar ve
aynı tohum her zaman birebir aynı kitapçıkları üretir. Bu yüzden puanlama sırasında hiçbir
ara dosya saklamanıza gerek kalmaz; cevap anahtarı yeniden hesaplanır.

## Gereksinimler

- Java 17 veya üstü
- Maven 3.8+ (yalnızca derlemek ve testler için)

Çalışma zamanında hiçbir harici kütüphane kullanılmaz.

## Tek komutla çalıştırma

```bash
mvn -q compile exec:java -Dexec.args="ornek/sorular.md"
```

Kitapçıklar `cikti/` klasörüne yazılır. Daha ayrıntılı bir örnek:

```bash
mvn -q compile exec:java -Dexec.args="ornek/sorular.md --soru-sayisi 15 --kitapcik 4 --tohum 2026 --okul 'Atatürk Lisesi' --ders 'Programlama Temelleri'"
```

Jar olarak:

```bash
mvn -q package
java -jar target/sinav-hazirla-1.0.0.jar ornek/sorular.md --kitapcik 4 --tohum 2026
```

Puanlama (kitapçıkları üretirken kullandığınız ayarları ve tohumu tekrar verin):

```bash
mvn -q compile exec:java -Dexec.args="ornek/sorular.md --kitapcik 3 --tohum 2026 --puanla ornek/cevaplar.csv"
```

## Soru biçimi

```markdown
# Başlık (yok sayılır)

## Java'da sabit tanımlamak için hangi anahtar kelime kullanılır? #degiskenler
puan: 10
- const
* final
- static
- let
```

| Öğe | Anlamı |
|---|---|
| `## metin` | Yeni bir soru başlatır. |
| `#etiket` (başlığın sonunda) | Sorunun konusu; `--konu` ile filtrelenir. İsteğe bağlı. |
| `puan: N` | Sorunun puanı (`7,5` gibi ondalık olabilir). Yoksa 5 puan. |
| `- seçenek` | Yanlış seçenek. |
| `* seçenek` | Doğru seçenek (tam olarak bir tane). |
| diğer satırlar | Soru metnine eklenir (çok satırlı metin veya kod parçası için). |
| `> not` | Yorum; yok sayılır. |

Her soruda 4 veya 5 seçenek olmalıdır. Hatalı bir soruda araç satır numarasıyla birlikte
hata verir.

### Cevap dosyası (`--puanla`)

```csv
ogrenci,kitapcik,cevaplar
Ayşe Yılmaz,A,AACBBBBCACBADBDABDCC
Mehmet Kaya,B,DBDDBADCDD-ADACABCB-
```

Boş bırakılan sorular için `-`, `_` veya `.` kullanılabilir. Cevaplar ayrı sütunlarda da
olabilir (`Ayşe,A,A,A,C,...`); ayraç olarak `;` de kabul edilir.

## Seçenekler

| Seçenek | Açıklama | Varsayılan |
|---|---|---|
| `--soru-sayisi N` | Her kitapçıktaki soru sayısı | tüm sorular |
| `--konu KONU` | Yalnızca bu konudaki sorular | hepsi |
| `--kitapcik N` | Kitapçık sayısı (1-26) | 2 |
| `--tohum N` | Karıştırma tohumu | rastgele (ekrana yazılır) |
| `--cikti KLASOR` | Çıktı klasörü | `cikti` |
| `--okul AD` | Başlıktaki okul adı | `Okul Adı` |
| `--ders AD` | Başlıktaki ders adı | `Programlama` |
| `--tarih METIN` | Başlıktaki tarih | bugün (gg.aa.yyyy) |
| `--puanla DOSYA` | Cevap CSV'sini puanla (`--tohum` zorunlu) | - |
| `--yardim` | Yardımı göster | - |

## Örnek çıktı

```text
$ mvn -q compile exec:java -Dexec.args="ornek/sorular.md --kitapcik 3 --tohum 2026"
Yazıldı: cikti/kitapcik-A.html
Yazıldı: cikti/kitapcik-B.html
Yazıldı: cikti/kitapcik-C.html
Yazıldı: cikti/cevap-anahtari.html
Yazıldı: cikti/cevap-anahtari.csv

3 kitapçık, kitapçık başına 20 soru. Tohum: 2026
Puanlarken aynı tohumu ve ayarları kullanın: --tohum 2026

$ mvn -q compile exec:java -Dexec.args="ornek/sorular.md --kitapcik 3 --tohum 2026 --puanla ornek/cevaplar.csv"
Öğrenci                  K.  Doğru Yanlış  Boş     Puan
Ayşe Yılmaz              A      20      0    0   110.00
Mehmet Kaya              B      17      1    2    90.00
Zeynep Demir             C       7     13    0    45.00

Ortalama: 81.67 / 110 (3 öğrenci)
Yazıldı: cikti/sonuclar.csv
```

`cevap-anahtari.csv` içeriği:

```csv
kitapcik,soru,cevap,puan,banka_no,konu
A,1,A,10,6,donguler
A,2,A,5,18,nesne
...
```

Örnek bankada iki soru 10 puan olduğu için toplam 110'dur; `puan:` satırlarıyla
dilediğiniz dağılımı kurabilirsiniz.

## Testler

```bash
mvn -q test
```

Testler soru ayrıştırmayı, aynı tohumla birebir aynı kitapçıkların üretildiğini,
karıştırmadan sonra cevap anahtarının doğru seçeneği gösterdiğini ve puanlamayı kapsar.

## Lisans

MIT - ayrıntılar için [LICENSE](LICENSE) dosyasına bakın.

---

# English

## What

A zero-dependency Java 17 command-line tool for teachers. It reads a multiple-choice
question bank written in a simple Markdown-like format and produces:

- N exam booklets (A, B, C...) with shuffled question order and shuffled option order,
  each as a standalone, print-ready HTML page with school, course, date and student fields;
- an answer key as HTML and CSV;
- scores for a CSV file of student answers (`--puanla`).

## Why

Preparing several booklet variants by hand is slow and it is easy to get the answer key
wrong after moving options around. Here all shuffling is driven by a single seed
(`--tohum`): the same bank, settings and seed always yield identical booklets, so grading
simply rebuilds the answer keys and nothing has to be stored in between.

## Requirements

- Java 17+
- Maven 3.8+ (to build and run the tests)

## Run

```bash
mvn -q compile exec:java -Dexec.args="ornek/sorular.md"
```

Output goes to `cikti/`. Grade a sheet with the same settings and seed used to generate
the booklets:

```bash
mvn -q compile exec:java -Dexec.args="ornek/sorular.md --kitapcik 3 --tohum 2026 --puanla ornek/cevaplar.csv"
```

## Question format

A question starts with `## text`, optionally ending with a `#topic` tag. An optional
`puan: N` line sets its points (default 5). Options start with `-`; the single correct
option starts with `*`. Each question needs 4 or 5 options. Other lines extend the
question text (useful for code snippets) and lines starting with `>` are comments.
See [`ornek/sorular.md`](ornek/sorular.md) for 20 sample programming questions in Turkish.

Answer CSV: `student,booklet,answers` where answers is one letter per question and
`-`, `_` or `.` marks a blank. One answer per column and `;` separators also work.

## Options

| Option | Meaning | Default |
|---|---|---|
| `--soru-sayisi N` | questions per booklet | all |
| `--konu TOPIC` | only questions tagged with this topic | all |
| `--kitapcik N` | number of booklets (1-26) | 2 |
| `--tohum N` | shuffle seed | random (printed) |
| `--cikti DIR` | output directory | `cikti` |
| `--okul NAME` | school name in the header | `Okul Adı` |
| `--ders NAME` | course name in the header | `Programlama` |
| `--tarih TEXT` | date in the header | today |
| `--puanla FILE` | grade an answer CSV (needs `--tohum`) | - |
| `--yardim` | show help | - |

## Sample output

See the Turkish section above: booklets `kitapcik-A.html`, `kitapcik-B.html`, ...,
`cevap-anahtari.html`, `cevap-anahtari.csv` and, when grading, `sonuclar.csv`.

## Tests

```bash
mvn -q test
```

Covers parsing, seed reproducibility, answer key mapping after shuffling, and grading.

## License

MIT - see [LICENSE](LICENSE).
