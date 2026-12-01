# csvfix

[English](../../../en/tools/csvfix/README.md)

Excel ile başka programlar arasında taşınırken Türkçe harfleri `Ä±`, `Ã¼`
ya da `?` olan CSV dosyalarını düzeltir. Tek bir Java dosyası; derleme ve
bağımlılık yok, Java 17 ve sonrası doğrudan kaynak dosyadan çalıştırır.

## Neden oluyor

Türkçe Excel "CSV" dosyasını Windows-1254 kodlamasıyla ve değerlerin arasına
`;` koyarak kaydeder; UTF-8 dosyaları da ancak başında BOM varsa düzgün açar.
Diğer araçların çoğu (veritabanları, Python, web uygulamaları) `,` ile UTF-8
yazar ve bekler. Bir tarafın ürettiği dosya diğer tarafta bozuk görünür.

## Kullanım

```sh
# Bir web uygulamasından ya da veritabanından alınan dosyayı Excel'de açmak için:
java CsvFix.java disa-aktarim.csv          # disa-aktarim-excel.csv yazar

# Excel'in kaydettiği dosyayı veritabanına ya da bir betiğe aktarmak için:
java CsvFix.java --standard notlar.csv     # notlar-utf8.csv yazar

# Sadece bakmak için:
java CsvFix.java --info notlar.csv
# notlar.csv: Windows-1254, ayırıcı ';', 42 satır, 6 sütun
```

| Seçenek | Anlamı |
| --- | --- |
| `--excel` | BOM'lu UTF-8, `;`, CRLF: Türkçe Excel için (varsayılan) |
| `--standard` | UTF-8, `,`, LF: veritabanları ve diğer araçlar için |
| `--info` | yalnızca algılanan kodlamayı, ayırıcıyı ve boyutu raporlar |
| `--trim` | her değerin etrafındaki boşlukları siler |
| `-o DOSYA` | çıktı dosyasının adı, standart çıktı için `-` |

Kodlama (BOM'lu ya da BOM'suz UTF-8 veya Windows-1254) ve ayırıcı (`,`, `;`
ya da sekme) algılanır. İçinde ayırıcı, tırnak ve satır sonu olan tırnaklı
değerler bozulmadan korunur.

## Testler

```sh
sh test/run.sh
```
