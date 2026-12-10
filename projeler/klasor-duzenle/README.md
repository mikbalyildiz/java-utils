# klasor-duzenle

Dağınık bir klasörü (örneğin İndirilenler) tek komutla düzenleyen, bağımlılıksız bir Java 17 komut satırı aracı.

## Türkçe

### Ne yapar?

- Dosyaları uzantılarına göre kategori klasörlerine taşır: `Resimler`, `Belgeler`, `Videolar`, `Muzik`, `Arsivler`, `Kodlar`, `Diger`.
- `--tarihe-gore` ile dosyaları değiştirilme tarihine göre `2026/12` gibi klasörlere ayırır.
- `--kopyalar` ile içeriği aynı olan dosyaları SHA-256 ile bulur ve raporlar; `--kopyalari-tasi` ile fazla kopyaları `Kopyalar/` klasörüne taşır.
- Kategori kuralları basit bir `.properties` dosyasıyla değiştirilebilir.

Yalnızca klasörün en üst seviyesindeki dosyalar işlenir; alt klasörler, gizli dosyalar ve `geri-al.log` dokunulmadan bırakılır.

### Güvenlik

- **Varsayılan olarak sadece önizleme yapılır.** Hiçbir dosya `--uygula` verilmeden taşınmaz.
- **Hiçbir dosyanın üzerine yazılmaz.** Hedefte aynı isim varsa `foto (1).png`, `foto (2).png` şeklinde yeni isim verilir.
- **Her taşıma `geri-al.log` dosyasına yazılır.** `--geri-al` ile tüm işlemler tersine çevrilir ve boş kalan klasörler silinir. Eski yeri dolu olan dosyalar atlanır ve kayıtta bırakılır.

### Gereksinimler

- Java 17 veya üzeri
- Maven 3.8 veya üzeri

### Tek komutla çalıştırma

```bash
mvn -q compile exec:java -Dexec.args="~/Downloads"
```

Değişiklikleri uygulamak için:

```bash
mvn -q compile exec:java -Dexec.args="~/Downloads --uygula"
```

Ya da jar olarak:

```bash
mvn -q package
java -jar target/klasor-duzenle-1.0.0.jar ~/Downloads --uygula
```

### Örnek çıktı

```text
$ java -jar target/klasor-duzenle-1.0.0.jar ~/Downloads
  fatura-kopya.pdf  ->  Belgeler/fatura-kopya.pdf
  fatura.pdf  ->  Belgeler/fatura.pdf
  notlar  ->  Diger/notlar
  proje.zip  ->  Arsivler/proje.zip
  sarki.mp3  ->  Muzik/sarki.mp3
  tatil.jpg  ->  Resimler/tatil (1).jpg

Onizleme: 6 dosya tasinacak. Uygulamak icin --uygula ekleyin.

$ java -jar target/klasor-duzenle-1.0.0.jar ~/Downloads --kopyalar
1 kopya grubu bulundu:
  [korunur] fatura.pdf
  [kopya]   fatura-kopya.pdf
```

### Seçenekler

| Seçenek | Açıklama |
|---|---|
| `<klasor>` | Düzenlenecek klasör (zorunlu, `~` desteklenir) |
| `--uygula` | Değişiklikleri gerçekten uygula (varsayılan: önizleme) |
| `--tarihe-gore` | Kategori yerine değiştirilme tarihine göre `YYYY/AA` klasörlerine taşı |
| `--kopyalar` | Aynı içerikli dosyaları SHA-256 ile bul ve raporla |
| `--kopyalari-tasi` | Her gruptan bir dosyayı bırak, diğerlerini `Kopyalar/` klasörüne taşı |
| `--kurallar <dosya>` | Kategori kurallarını bir properties dosyasından oku |
| `--geri-al` | `geri-al.log` kaydına göre taşımaları geri al |
| `-h`, `--help` | Yardım metnini göster |

### Kural dosyası

Her satır bir kategori ve virgülle ayrılmış uzantılardan oluşur. Listelenen uzantılar varsayılan kategorilerini geçersiz kılar; yeni kategori adları da kullanılabilir.

```properties
Resimler=heic,avif
Tasarim=psd,fig,sketch,xcf
Belgeler=json
```

```bash
java -jar target/klasor-duzenle-1.0.0.jar ~/Downloads --kurallar kurallar.properties
```

### Testler

```bash
mvn -q test
```

Testler JUnit 5 ve `@TempDir` kullanır; kategorilere ayırma, isim çakışması, kopya bulma, tarih düzeni ve geri alma senaryolarını kapsar.

### Lisans

MIT

---

## English

### What it does

`klasor-duzenle` ("tidy folder") is a zero-dependency Java 17 CLI that cleans up a messy folder such as Downloads:

- Moves files into category folders by extension: `Resimler` (images), `Belgeler` (documents), `Videolar` (videos), `Muzik` (music), `Arsivler` (archives), `Kodlar` (source code), `Diger` (other).
- `--tarihe-gore` sorts files into `year/month` folders (e.g. `2026/12`) by last modified time.
- `--kopyalar` reports files with identical content (SHA-256); `--kopyalari-tasi` moves the extra copies into `Kopyalar/`.
- Category rules can be overridden with a simple `.properties` file.

Only top-level files are processed; sub folders, hidden files and `geri-al.log` are left untouched.

### Safety

- **Dry-run by default.** Nothing is moved unless `--uygula` is given.
- **Never overwrites.** Name clashes get a ` (1)`, ` (2)` ... suffix.
- **Undo log.** Every move is appended to `geri-al.log`; `--geri-al` reverts them newest first and removes folders left empty. Entries whose original location is occupied are skipped and kept in the log.

### Requirements

- Java 17+
- Maven 3.8+

### One-command run

```bash
mvn -q compile exec:java -Dexec.args="~/Downloads"            # preview
mvn -q compile exec:java -Dexec.args="~/Downloads --uygula"   # apply
```

### Example output

```text
  fatura.pdf  ->  Belgeler/fatura.pdf
  sarki.mp3  ->  Muzik/sarki.mp3
  tatil.jpg  ->  Resimler/tatil (1).jpg

Onizleme: 3 dosya tasinacak. Uygulamak icin --uygula ekleyin.
```

### Options

| Option | Description |
|---|---|
| `<folder>` | Folder to organize (required, `~` is expanded) |
| `--uygula` | Apply the changes (default is a dry run) |
| `--tarihe-gore` | Organize into `YYYY/MM` folders by modification date |
| `--kopyalar` | Report duplicate files by SHA-256 |
| `--kopyalari-tasi` | Keep one file per duplicate group, move the rest to `Kopyalar/` |
| `--kurallar <file>` | Load category overrides from a properties file |
| `--geri-al` | Revert moves recorded in `geri-al.log` |
| `-h`, `--help` | Show usage |

### Tests

```bash
mvn -q test
```

JUnit 5 tests with `@TempDir` cover categorizing, collision naming, duplicate detection, date layout and undo.

### License

MIT
