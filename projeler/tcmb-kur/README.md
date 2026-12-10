# tcmb-kur

Türkiye Cumhuriyet Merkez Bankası (TCMB) döviz kurlarını komut satırından listeleyen ve tutar çeviren, bağımlılıksız bir Java 17 aracı.

## Türkçe

### Ne yapar?

- TCMB'nin günlük kur bültenini (`https://www.tcmb.gov.tr/kurlar/today.xml`) veya belirli bir günün arşiv bültenini (`https://www.tcmb.gov.tr/kurlar/YYYYAA/GGAAYYYY.xml`) indirir.
- Döviz alış/satış ve efektif alış/satış kurlarını düzgün hizalanmış bir tablo halinde gösterir.
- Tutarları dövizler arasında çevirir (`100 USD TRY`, `250 EUR USD`). Çapraz kurlar TL üzerinden, TCMB döviz alış kuru ile hesaplanır; birim farkları (ör. JPY için 100) dikkate alınır.
- Çıktıyı JSON olarak verebilir; betiklere ve başka araçlara bağlamak kolaydır.
- Yerel bir XML dosyasıyla çevrimdışı çalışır (`--dosya`).

**Neden faydalı?** Fatura, muhasebe ve raporlama işlerinde resmi TCMB kuruna sık ihtiyaç duyulur. Tarayıcı açıp XML okumak yerine tek komutla kur almak veya tutar çevirmek mümkündür. Harici kütüphane yoktur; yalnızca JDK (`java.net.http`, `javax.xml`) kullanılır.

### Gereksinimler

- Java 17 veya üzeri
- Maven 3.8 veya üzeri (derleme ve testler için)

### Tek komutla çalıştırma

```bash
mvn -q compile exec:java -Dexec.args="--dosya ornek/today.xml 100 USD TRY"
```

Ya da çalıştırılabilir JAR oluşturup kullanın:

```bash
mvn -q package
java -jar target/tcmb-kur.jar 100 USD TRY
```

### Örnek kullanım

```bash
java -jar target/tcmb-kur.jar --dosya ornek/today.xml --doviz USD,EUR,GBP,JPY
```

```
TCMB kurları - 2026-12-10 (bülten 2026/234)
Kod | Birim | Döviz            | Döviz Alış | Döviz Satış | Efektif Alış | Efektif Satış
----+-------+------------------+------------+-------------+--------------+--------------
USD |     1 | ABD DOLARI       |    42.6815 |     42.7584 |      42.6516 |       42.8225
EUR |     1 | EURO             |    49.6612 |     49.7507 |      49.6264 |       49.8253
GBP |     1 | İNGİLİZ STERLİNİ |    56.8442 |     57.1406 |      56.8044 |       57.2263
JPY |   100 | JAPON YENİ       |    27.4512 |     27.6331 |      27.3418 |       27.7539
```

```bash
java -jar target/tcmb-kur.jar --dosya ornek/today.xml 250 EUR USD
```

```
250 EUR = 290.8825 USD  (TCMB kurları - 2026-12-10 (bülten 2026/234))
```

```bash
java -jar target/tcmb-kur.jar --tarih 2026-12-01 --doviz USD --json
```

```json
{
  "tarih": "2026-12-01",
  "bultenNo": "...",
  "kurlar": [
    {"kod": "USD", "birim": 1, "isim": "ABD DOLARI", "ad": "US DOLLAR", "dovizAlis": ..., "dovizSatis": ..., "efektifAlis": ..., "efektifSatis": ...}
  ]
}
```

Miktar Türkçe biçimde de yazılabilir: `1.234,50 USD TRY`.

### Seçenekler

| Seçenek | Açıklama |
|---|---|
| `MİKTAR KAYNAK HEDEF` | Tutarı çevirir, örn. `100 USD TRY`. Verilmezse kur tablosu listelenir. |
| `--tarih YYYY-AA-GG` | Belirtilen günün arşiv bültenini kullanır (varsayılan: bugün). Hafta sonu ve tatillerde bülten yayımlanmaz. |
| `--doviz USD,EUR` | Tabloyu virgülle ayrılmış döviz kodlarıyla sınırlar. |
| `--dosya YOL` | Kurları ağ yerine yerel bir TCMB XML dosyasından okur. |
| `--json` | Çıktıyı JSON olarak verir. |
| `-h`, `--yardim` | Yardım metnini gösterir. |

Çıkış kodları: `0` başarılı, `1` çalışma hatası (ağ, dosya, bilinmeyen döviz), `2` hatalı argüman.

### Testler

```bash
mvn -q test
```

Testler ağ erişimi gerektirmez; `ornek/today.xml` örnek bülteni kullanılır.

### Lisans

MIT, ayrıntılar için [LICENSE](LICENSE) dosyasına bakın.

---

## English

### What it does

`tcmb-kur` is a zero-dependency Java 17 command-line tool for the official exchange rates published by the Central Bank of the Republic of Turkey (TCMB).

- Fetches today's bulletin (`https://www.tcmb.gov.tr/kurlar/today.xml`) or an archived one for a given date (`https://www.tcmb.gov.tr/kurlar/YYYYMM/DDMMYYYY.xml`).
- Prints forex and banknote buying/selling rates as an aligned table.
- Converts amounts between currencies (`100 USD TRY`, `250 EUR USD`). Cross rates go through Turkish lira using the TCMB forex buying rate, honouring quoted units (e.g. JPY per 100).
- Optional JSON output for scripting.
- Works offline from a local XML file (`--dosya`).

**Why it is useful:** invoicing, bookkeeping and reporting often require the official TCMB rate. This tool gives it to you in one command, with nothing but the JDK (`java.net.http`, `javax.xml`).

### Requirements

- Java 17 or newer
- Maven 3.8 or newer (to build and test)

### One-command run

```bash
mvn -q compile exec:java -Dexec.args="--dosya ornek/today.xml 100 USD TRY"
```

Or build the executable JAR:

```bash
mvn -q package
java -jar target/tcmb-kur.jar 100 USD TRY
```

### Example

```bash
java -jar target/tcmb-kur.jar --dosya ornek/today.xml 100 USD TRY
```

```
100 USD = 4268.1500 TRY  (TCMB kurları - 2026-12-10 (bülten 2026/234))
```

See the Turkish section above for table and JSON output examples.

### Options

| Option | Description |
|---|---|
| `AMOUNT FROM TO` | Converts an amount, e.g. `100 USD TRY`. Without it, the rate table is listed. |
| `--tarih YYYY-MM-DD` | Uses the archived bulletin for that date (default: today). No bulletin is published on weekends or public holidays. |
| `--doviz USD,EUR` | Limits the table to the given comma-separated currency codes. |
| `--dosya PATH` | Reads rates from a local TCMB XML file instead of the network. |
| `--json` | Prints JSON instead of text. |
| `-h`, `--yardim` | Shows usage help. |

Exit codes: `0` success, `1` runtime error (network, file, unknown currency), `2` invalid arguments.

### Running tests

```bash
mvn -q test
```

Tests need no network access; they use the sample bulletin in `ornek/today.xml`.

### License

MIT, see [LICENSE](LICENSE).
