# mdsite

Markdown dosyalarından oluşan bir klasörü temiz, mobil uyumlu bir HTML sitesine dönüştüren,
**hiçbir bağımlılığı olmayan** Java 17 statik site üreticisi.

## Nedir?

- Elle yazılmış, küçük ve güvenli bir Markdown ayrıştırıcısı (ham HTML her zaman kaçırılır)
- İsteğe bağlı ön bilgi (front matter): `title`, `date`, `tags`
- Tarihli sayfalar **yazı** olur ve ana sayfada yeniden eskiye sıralanır
- Tarihsiz sayfalar (ör. "Hakkında") üst menüde listelenir
- Her etiket için ayrı sayfa ve tüm etiketleri gösteren `tags/index.html`
- Açık/koyu tema: sistem tercihini izler, düğmeyle değiştirilebilir
- Markdown olmayan dosyalar (görseller vb.) olduğu gibi kopyalanır
- `index.md` varsa içeriği ana sayfanın girişinde gösterilir; `mdsite.properties` içindeki `title` site adını belirler

## Gereksinimler

- Java 17 veya üzeri
- Maven 3.8+

## Tek komutla çalıştırma

```bash
mvn -q compile exec:java -Dexec.args="build ornek-site cikti"
```

Ardından siteyi önizlemek için:

```bash
mvn -q compile exec:java -Dexec.args="serve cikti --port 8000"
```

ve tarayıcıda <http://localhost:8000/> adresini açın.

## Ön bilgi örneği

```markdown
---
title: İlk Yazım
date: 2026-11-02
tags: [duyuru, günlük]
---

Merhaba dünya!
```

## Desteklenen Markdown

| Öğe | Sözdizimi |
|:----|:----------|
| Başlıklar | `# H1` … `###### H6` |
| Paragraf | Boş satırla ayrılmış metin |
| Kalın / italik | `**kalın**`, `*italik*`, `_italik_`, `***ikisi***` |
| Satır içi kod | `` `kod` `` |
| Kod bloğu | ` ``` ` veya `~~~` ile çevrili, isteğe bağlı dil adı |
| Bağlantı | `[metin](adres "başlık")` — `.md` bağlantıları `.html` olur |
| Görsel | `![alt](resim.png)` |
| Listeler | `-`, `*`, `+` veya `1.`; girintiyle iç içe liste |
| Alıntı | `> metin` |
| Tablo | `\| a \| b \|` ve `:---`, `:---:`, `---:` hizalaması |
| Yatay çizgi | `---`, `***`, `___` |
| Kaçış | `\*` gibi ters bölü ile |

## Komutlar

| Komut | Açıklama |
|:------|:---------|
| `build <kaynak> <hedef>` | Kaynak klasörü derleyip hedef klasöre siteyi yazar |
| `serve <hedef> --port 8000` | Derlenmiş siteyi JDK `HttpServer` ile yerelde sunar |
| `new <klasor>` | Boş bir klasöre örnek site oluşturur |
| `help` | Kullanım bilgisini gösterir |

Jar ile kullanım:

```bash
mvn -q package
java -jar target/mdsite-1.0.0.jar new blogum
java -jar target/mdsite-1.0.0.jar build blogum cikti
java -jar target/mdsite-1.0.0.jar serve cikti --port 8000
```

## Testler

```bash
mvn -q test
```

Testler Markdown öğelerini, HTML kaçırmayı, ön bilgiyi, site çıktısını ve yerel sunucuyu kapsar.

## Lisans

MIT — ayrıntılar için [LICENSE](LICENSE) dosyasına bakın.

---

# English

## What is it?

`mdsite` is a **zero-dependency** Java 17 static site generator. It turns a folder of Markdown
files into a clean, responsive HTML site:

- A small hand-written Markdown parser that always escapes raw HTML
- Optional front matter: `title`, `date`, `tags`
- Dated pages become **posts**, listed on the home page newest first
- Undated pages (e.g. "About") appear in the navigation menu
- One page per tag, plus an overview at `tags/index.html`
- Built-in light/dark theme that follows the system setting and can be toggled
- Non-Markdown files (images, etc.) are copied unchanged
- An optional `index.md` becomes the home page intro; `title` in `mdsite.properties` sets the site name

## Requirements

- Java 17 or newer
- Maven 3.8+

## One-command run

```bash
mvn -q compile exec:java -Dexec.args="build ornek-site cikti"
```

Preview it with `mvn -q compile exec:java -Dexec.args="serve cikti --port 8000"` and open <http://localhost:8000/>.

## Supported Markdown

| Element | Syntax |
|:--------|:-------|
| Headings | `# H1` … `###### H6` |
| Paragraphs | Text separated by blank lines |
| Bold / italic | `**bold**`, `*italic*`, `_italic_`, `***both***` |
| Inline code | `` `code` `` |
| Code blocks | Fenced with ` ``` ` or `~~~`, optional language |
| Links | `[text](url "title")` — links to `.md` files are rewritten to `.html` |
| Images | `![alt](image.png)` |
| Lists | `-`, `*`, `+` or `1.`; nested by indentation |
| Blockquotes | `> text` |
| Tables | `\| a \| b \|` with `:---`, `:---:`, `---:` alignment |
| Horizontal rules | `---`, `***`, `___` |
| Escapes | Backslash, e.g. `\*` |

## Commands

| Command | Description |
|:--------|:------------|
| `build <source> <target>` | Builds the source folder into the target folder |
| `serve <target> --port 8000` | Serves a built site locally with the JDK `HttpServer` |
| `new <folder>` | Scaffolds a sample site into an empty folder |
| `help` | Prints usage |

## Tests

```bash
mvn -q test
```

The suite covers Markdown features, HTML escaping, front matter, build output and the preview server.

## License

MIT — see [LICENSE](LICENSE). Copyright (c) 2026 Muhammet İkbal YILDIZ.
