# commons-tr

**English** | [Türkçe](../../../tr/kodlar/commons-tr/README.md)

Everyday Java helpers that get Turkish right: `İ`/`ı` casing, alphabetical
order with `ç`, `ğ`, `ş`, lira formatting, amounts in words for invoices,
business days around national holidays. No dependencies beyond the JDK.

## Installation

```xml
<dependency>
    <groupId>io.github.mikbalyildiz</groupId>
    <artifactId>commons-tr</artifactId>
    <version>1.0.0</version>
</dependency>
```

Until it is published, build it locally with `mvn install`.

## Quick start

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

## Why "toUpperTr"?

```java
"i".toUpperCase()                 // "I"  - wrong for Turkish
"i".toUpperCase(Locale.of("tr"))  // "İ"  - right, but easy to forget
TurkishStrings.toUpperTr("i")     // "İ"  - impossible to forget
```

The opposite problem also exists: code that runs on a server with a
Turkish default locale turns `"title".toUpperCase()` into `"TİTLE"` and
breaks string comparisons. Being explicit in both directions avoids both bugs.

## API

### `TurkishStrings`

| Method | Description |
| --- | --- |
| `toUpperTr` / `toLowerTr` | Locale-correct case conversion |
| `capitalizeTr` / `toTitleCaseTr` | First letter or every word |
| `asciiFold` | `Çağrı` → `Cagri` |
| `slugify` | URL slug |
| `compareTr` / `sortTr` | Turkish alphabetical order |
| `containsIgnoreCaseTr` | Case-insensitive search |
| `normalizeWhitespace` | Trim and collapse spaces |
| `truncate` | Shorten with "…" |
| `isBlank` | Null-safe blank check |

### `NumberWords`

| Method | Description |
| --- | --- |
| `toWordsTr(long)` | `2026` → "iki bin yirmi altı" |
| `toWordsTrCurrency(BigDecimal)` | Amount in words for invoices |
| `toRoman(int)` / `fromRoman(String)` | Roman numerals 1–3999 |

### `Money`

| Method | Description |
| --- | --- |
| `formatTl` / `parseTl` | "1.234,50 ₺" both ways |
| `formatCompact` | "3,4 Mn" for dashboards |
| `roundKurus` | Two decimals, half up |
| `splitEvenly` | Shares that add up exactly |
| `percentOf` | KDV and discounts |

### `TurkishDates`

| Method | Description |
| --- | --- |
| `formatLong` | "1 Aralık 2026 Salı" |
| `monthNameTr` / `dayNameTr` | Turkish names |
| `parseTr` | "01.12.2026", strict |
| `isPublicHoliday` | Fixed-date national holidays |
| `businessDaysBetween` / `addBusinessDays` | Skips weekends and holidays |
| `ageAt` | Completed years |
| `relativeTr` | "5 dakika önce" |
| `quarterOf` / `startOfWeekTr` / `weekOfYear` | Calendar helpers |

Religious holidays (Ramazan and Kurban Bayramı) follow the lunar calendar
and are not included.

### Small helpers

| Method | Description |
| --- | --- |
| `Durations.formatTr` | "1 sa 2 dk" |
| `FileSizes.humanReadable` | "1,5 KB" |
| `Ids.shortId` | Unambiguous random ids |
| `Passwords.generate` | Secure random passwords |
| `Hashes.sha256Hex` | Hex digest |
| `Csv.escape` / `Csv.row` | RFC 4180 fields, `;` for Turkish Excel |

## Running the tests

```sh
mvn verify
```

## License

MIT, see [LICENSE](../../../LICENSE).
