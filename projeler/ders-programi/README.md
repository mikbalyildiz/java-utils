# ders-programi

**Türkçe** | [English](#english)

## Nedir?

`ders-programi`, bir okulun haftalık ders programını üreten küçük bir komut satırı aracıdır.
Günleri, günlük ders saati sayısını, öğretmenleri (ve müsait olmadıkları saatleri) ve her
sınıfın hangi dersi hangi öğretmenden haftada kaç saat alacağını içeren düz bir metin
dosyasını okur. Ardından geri izleme (backtracking) ve "en kısıtlı olan önce" sezgisiyle
bir program arar.

Garanti edilenler:

- Bir öğretmen aynı saatte iki sınıfa girmez, bir sınıfın aynı saatte iki dersi olmaz.
- Her dersin haftalık saat sayısı tam olarak yerleştirilir.
- Öğretmenlerin müsait olmadığı saatlere ders konmaz.
- Aynı ders bir sınıfta, bir günde en fazla `ardisik` saat art arda gelir.
- Çözüm yoksa bu açıkça bildirilir (çıkış kodu 1).

Çıktı olarak her sınıf ve her öğretmen için konsolda bir tablo basar; istenirse
yazdırılabilir, tek dosyalık bir HTML sayfası da üretir.

## Gereksinimler

- Java 17 veya üzeri
- Maven 3.8 veya üzeri

Çalışma zamanında hiçbir bağımlılık yoktur; JUnit 5 yalnızca testlerde kullanılır.

## Çalıştırma

```bash
mvn -q compile exec:java -Dexec.args="ornek/okul.txt"
```

Seçenekler:

| Seçenek | Açıklama |
|---|---|
| `--html program.html` | Yazdırılabilir HTML çıktısını belirtilen dosyaya yazar |
| `--tohum N` | Rastgele tohum; aynı tohum her zaman aynı programı verir |

```bash
mvn -q compile exec:java -Dexec.args="ornek/okul.txt --tohum 1 --html program.html"
```

Tohum verilmezse rastgele seçilir ve çıktının sonunda yazılır, böylece beğenilen bir
program daha sonra yeniden üretilebilir.

Jar olarak da çalıştırılabilir:

```bash
mvn -q package
java -jar target/ders-programi-1.0.0.jar ornek/okul.txt
```

## Girdi biçimi

Her satır `anahtar: değer` biçimindedir. Boş satırlar ve `#` ile başlayan satırlar yok sayılır.

```text
gunler: Pazartesi, Sali, Carsamba, Persembe, Cuma
saat: 6
ardisik: 2

ogretmen: Ayse | Pazartesi-1, Pazartesi-2
ogretmen: Mehmet | Cuma-5, Cuma-6
ogretmen: Zeynep

sinif: 9-A | Matematik=Ayse:6, Fizik=Mehmet:4, Turkce=Zeynep:5
```

| Anahtar | Anlamı |
|---|---|
| `gunler` | Virgülle ayrılmış gün adları |
| `saat` | Her gündeki ders saati sayısı |
| `ardisik` | Aynı dersin bir günde art arda en fazla kaç saat olabileceği (isteğe bağlı) |
| `ogretmen` | `Ad` veya `Ad \| Gun-Saat, Gun-Saat, ...` (müsait olunmayan saatler) |
| `sinif` | `Ad \| Ders=Ogretmen:saat, ...` |

Sınıflarda kullanılan her öğretmen bir `ogretmen` satırıyla tanımlanmalıdır.

## Örnek çıktı

```text
Sinif: 9-A
+------+------------------+------------------+------------------+------------------+------------------+
| Saat | Pazartesi        | Sali             | Carsamba         | Persembe         | Cuma             |
+------+------------------+------------------+------------------+------------------+------------------+
| 1    | Fizik (Mehmet)   | -                | -                | Matematik (Ayse) | -                |
| 2    | Ingilizce (Elif) | Matematik (Ayse) | Turkce (Zeynep)  | Matematik (Ayse) | Kimya (Mehmet)   |
| 3    | Turkce (Zeynep)  | Turkce (Zeynep)  | Kimya (Mehmet)   | Ingilizce (Elif) | Matematik (Ayse) |
| 4    | Tarih (Ali)      | Fizik (Mehmet)   | -                | Turkce (Zeynep)  | Turkce (Zeynep)  |
| 5    | Ingilizce (Elif) | Kimya (Mehmet)   | Fizik (Mehmet)   | Ingilizce (Elif) | Matematik (Ayse) |
| 6    | Fizik (Mehmet)   | Tarih (Ali)      | Matematik (Ayse) | Tarih (Ali)      | -                |
+------+------------------+------------------+------------------+------------------+------------------+

Ogretmen: Ali
+------+---------------+--------------+----------+-----------+---------------+
| Saat | Pazartesi     | Sali         | Carsamba | Persembe  | Cuma          |
+------+---------------+--------------+----------+-----------+---------------+
| 1    | 10-A Cografya | -            | x        | -         | -             |
| 2    | -             | -            | x        | -         | 9-B Tarih     |
| 3    | 9-B Biyoloji  | -            | x        | -         | 9-B Tarih     |
| 4    | 9-A Tarih     | 9-B Biyoloji | -        | -         | 10-A Cografya |
| 5    | -             | 9-B Tarih    | -        | -         | -             |
| 6    | 10-A Cografya | 9-A Tarih    | -        | 9-A Tarih | -             |
+------+---------------+--------------+----------+-----------+---------------+
...
Tohum: 1 (ayni programi almak icin --tohum 1)
```

`x`, öğretmenin müsait olmadığı saatleri; `-` boş saatleri gösterir.

## Testler

```bash
mvn -q test
```

Testler; çakışma olmadığını, haftalık saatlerin tam karşılandığını, müsait olunmayan
saatlere uyulduğunu, art arda saat sınırını ve çözümü olmayan girdilerin tespit
edildiğini doğrular.

## Lisans

MIT. Ayrıntılar için [LICENSE](LICENSE) dosyasına bakın.

---

<a id="english"></a>

# ders-programi (English)

## What is it?

`ders-programi` ("timetable" in Turkish) is a small command line tool that generates a
weekly school timetable. It reads a plain text file listing the days, the number of
periods per day, the teachers (with the slots they are unavailable) and, for every class,
which lesson is taught by which teacher for how many hours a week. It then searches for a
schedule using backtracking with a most-constrained-first heuristic.

Guarantees:

- No teacher teaches two classes at once and no class has two lessons at once.
- Every lesson receives exactly its weekly hours.
- Nothing is scheduled in a teacher's unavailable slots.
- The same lesson appears at most `ardisik` hours in a row per class per day.
- If no timetable exists, this is reported clearly (exit code 1).

It prints a grid per class and per teacher to the console and can also write a
printable, standalone HTML page.

## Requirements

- Java 17 or newer
- Maven 3.8 or newer

There are no runtime dependencies; JUnit 5 is used for tests only.

## Running

```bash
mvn -q compile exec:java -Dexec.args="ornek/okul.txt"
```

Options:

| Option | Description |
|---|---|
| `--html program.html` | Write the printable HTML output to the given file |
| `--tohum N` | Random seed; the same seed always yields the same timetable |

If no seed is given, one is picked at random and printed at the end, so a timetable you
like can be reproduced later. The project also builds a runnable jar with `mvn -q package`.

## Input format

Each line is `key: value`. Blank lines and lines starting with `#` are ignored.

| Key | Meaning |
|---|---|
| `gunler` | Comma separated day names |
| `saat` | Periods per day |
| `ardisik` | Max consecutive hours of the same lesson per day (optional) |
| `ogretmen` | `Name` or `Name \| Day-Period, Day-Period, ...` (unavailable slots) |
| `sinif` | `Class \| Lesson=Teacher:hours, ...` |

Every teacher referenced by a class must be declared with an `ogretmen` line. See
[`ornek/okul.txt`](ornek/okul.txt) for a complete example.

## Sample output

See the Turkish section above; labels are in Turkish (`Sinif` = class,
`Ogretmen` = teacher, `Saat` = period). `x` marks a slot where the teacher is unavailable,
`-` marks a free period.

## Tests

```bash
mvn -q test
```

The tests check for clashes, exact weekly hours, unavailable slots, the consecutive hour
limit, reproducibility by seed and detection of unsolvable inputs.

## License

MIT. See [LICENSE](LICENSE).
