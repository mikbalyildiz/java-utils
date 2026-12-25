# commons-tr

[English](../../../en/code/commons-tr/README.md) | **Türkçe**

Türkçeyi doğru işleyen günlük Java yardımcıları: `İ`/`ı` dönüşümü, `ç`,
`ğ`, `ş` ile doğru alfabetik sıralama, TL biçimlendirme, fatura için
yazıyla tutar, resmi tatillere göre iş günü hesabı. JDK dışında bağımlılık
yok.

## Kurulum

```xml
<dependency>
    <groupId>io.github.mikbalyildiz</groupId>
    <artifactId>commons-tr</artifactId>
    <version>1.0.0</version>
</dependency>
```

Yayımlanana kadar `mvn install` ile yerelde derleyin.

## Hızlı başlangıç

```java
import io.github.mikbalyildiz.commons.*;

TurkishStrings.toUpperTr("istanbul");                 // "İSTANBUL"   ("ISTANBUL" with toUpperCase())
TurkishStrings.slugify("Bilgisayar Mühendisliği 101");  // "bilgisayar-muhendisligi-101"
TurkishStrings.sortTr(List.of("şeker", "su", "çay"));   // [çay, su, şeker]

NumberWords.toWordsTr(1250);                            // "bin iki yüz elli"
NumberWords.toWordsTrCurrency(new BigDecimal("99.90")); // "doksan dokuz Türk lirası doksan kuruş"

Money.formatTl(new BigDecimal("1234.5"));               // "1.234,50 ₺"
Money.splitEvenly(new BigDecimal("100"), 3);            // [33.34, 33.33, 33.33]

TurkishDates.formatLong(LocalDate.of(2026, 12, 1));     // "1 Aralık 2026 Salı"
TurkishDates.addBusinessDays(LocalDate.of(2026, 10, 28), 1); // 2026-10-30, skips 29 Ekim

Durations.formatTr(Duration.ofSeconds(3725));           // "1 sa 2 dk"
FileSizes.humanReadable(1536);                          // "1,5 KB"
```

## Neden "toUpperTr"?

```java
"i".toUpperCase()                 // "I"  - wrong for Turkish
"i".toUpperCase(Locale.of("tr"))  // "İ"  - right, but easy to forget
TurkishStrings.toUpperTr("i")     // "İ"  - impossible to forget
```

Tersi de bir sorun: varsayılan dili Türkçe olan bir sunucuda çalışan kod
`"title".toUpperCase()` ifadesini `"TİTLE"` yapar ve string
karşılaştırmalarını bozar. Dili iki yönde de açıkça belirtmek iki hatayı
da önler.

## API

### `TurkishStrings`

| Metot | Açıklama |
| --- | --- |
| `toUpperTr` / `toLowerTr` | Türkçeye uygun büyük/küçük harf dönüşümü |
| `capitalizeTr` / `toTitleCaseTr` | İlk harfi ya da her kelimeyi büyütür |
| `asciiFold` | `Çağrı` → `Cagri` |
| `slugify` | URL slug'ı |
| `compareTr` / `sortTr` | Türk alfabesine göre sıralama |
| `containsIgnoreCaseTr` | Büyük/küçük harf duyarsız arama |
| `normalizeWhitespace` | Kırpar ve art arda boşlukları birleştirir |
| `truncate` | "…" ile kısaltır |
| `isBlank` | Null güvenli boşluk kontrolü |

### `NumberWords`

| Metot | Açıklama |
| --- | --- |
| `toWordsTr(long)` | `2026` → "iki bin yirmi altı" |
| `toWordsTrCurrency(BigDecimal)` | Fatura için yazıyla tutar |
| `toRoman(int)` / `fromRoman(String)` | 1–3999 arası Roma rakamları |

### `Money`

| Metot | Açıklama |
| --- | --- |
| `formatTl` / `parseTl` | "1.234,50 ₺" iki yönde de |
| `formatCompact` | Panolar için "3,4 Mn" |
| `roundKurus` | İki ondalık, yarımda yukarı |
| `splitEvenly` | Toplamı tam tutan paylar |
| `percentOf` | KDV ve indirimler |

### `TurkishDates`

| Metot | Açıklama |
| --- | --- |
| `formatLong` | "1 Aralık 2026 Salı" |
| `monthNameTr` / `dayNameTr` | Türkçe ay ve gün adları |
| `parseTr` | "01.12.2026", katı okuma |
| `isPublicHoliday` | Sabit tarihli resmi tatiller |
| `businessDaysBetween` / `addBusinessDays` | Hafta sonlarını ve tatilleri atlar |
| `ageAt` | Doldurulmuş yaş |
| `relativeTr` | "5 dakika önce" |
| `quarterOf` / `startOfWeekTr` / `weekOfYear` | Takvim yardımcıları |

Dini bayramlar (Ramazan ve Kurban Bayramı) ay takvimine göre değiştiği için
dahil değildir.

### Küçük yardımcılar

| Metot | Açıklama |
| --- | --- |
| `Durations.formatTr` | "1 sa 2 dk" |
| `FileSizes.humanReadable` | "1,5 KB" |
| `Ids.shortId` | Karıştırılmayan karakterlerle rastgele kimlik |
| `Passwords.generate` | Güvenli rastgele şifre |
| `Hashes.sha256Hex` | Hex özet |
| `Csv.escape` / `Csv.row` | RFC 4180 alanları, Türkçe Excel için `;` |

## Testleri çalıştırma

```sh
mvn verify
```

## Lisans

MIT, ayrıntılar için [LICENSE](../../../LICENSE).
