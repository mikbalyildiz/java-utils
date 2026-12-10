# Projeler (Projects)

Kopyalayıp hemen kullanabileceğin, testleri yazılmış, bağımlılıksız Java projeleri. (Ready-to-use, tested, dependency-free Java projects you can copy and run right away.)

Hepsi için gereken tek şey Java 17+ ve Maven. (All you need is Java 17+ and Maven.)

| Proje | Ne işe yarar? (What does it do?) | Çalıştır (Run) |
|---|---|---|
| [not-defteri](not-defteri/) | Öğretmenler için not defteri: CSV'den vize/final ortalaması, harf notu, sınıf istatistiği, yazdırılabilir HTML rapor. (Grade book for teachers: weighted averages, letter grades, class statistics, printable HTML report.) | `mvn -q compile exec:java -Dexec.args="ornek/sinif.csv"` |
| [sinav-hazirla](sinav-hazirla/) | Soru bankasından karışık A/B/C/D kitapçıkları, cevap anahtarı ve otomatik puanlama. (Shuffled exam booklets, answer keys and grading from a question bank.) | `mvn -q compile exec:java -Dexec.args="ornek/sorular.md"` |
| [tcmb-kur](tcmb-kur/) | TCMB döviz kurlarını tablo olarak gösterir, tutar çevirir (`100 USD TRY`), tarihli kur ve JSON çıktı. (Central Bank of Turkey exchange rates and currency conversion.) | `mvn -q compile exec:java -Dexec.args="100 USD TRY"` |
| [gorev-api](gorev-api/) | Framework kullanmadan REST API: görev listesi, JSON dosyada saklama, küçük bir web arayüzü. (A to-do REST API with no framework, JSON storage and a small web UI.) | `mvn -q compile exec:java` |
| [klasor-duzenle](klasor-duzenle/) | İndirilenler klasörünü türe veya tarihe göre düzenler, kopya dosyaları bulur, geri alınabilir. (Tidies a messy folder by type or date, finds duplicates, with undo.) | `mvn -q compile exec:java -Dexec.args="~/Downloads"` |
| [mdsite](mdsite/) | Markdown dosyalarından açık/koyu temalı statik web sitesi üretir, yerel sunucuyla önizler. (Static site generator from Markdown with a light/dark theme and preview server.) | `mvn -q compile exec:java -Dexec.args="build ornek-site cikti"` |
| [ders-programi](ders-programi/) | Okul için haftalık ders programı üretir: öğretmen/sınıf çakışması yok, uygun olmayan saatlere uyar, HTML çıktı. (Weekly school timetable generator with no clashes and HTML output.) | `mvn -q compile exec:java -Dexec.args="ornek/okul.txt"` |
| [json-arac](json-arac/) | JSON biçimlendirme, sıkıştırma, doğrulama (satır:sütun hata), yol sorgusu ve CSV'ye çevirme. (JSON pretty-print, minify, validate, query and CSV export.) | `mvn -q compile exec:java -Dexec.args="bicimle ornek/veri.json"` |

Her projenin kendi README dosyasında kurulum, örnek çıktı ve seçeneklerin tamamı var. (Each project's README has setup, sample output and every option.)

Testleri çalıştırmak için proje klasöründe `mvn test` yeterli. (Run `mvn test` in a project folder to run its tests.)
