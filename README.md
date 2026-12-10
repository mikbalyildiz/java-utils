# java-utils

Java diliyle ilgili kod, araç ve bilgileri tek yerde topladığım depo. (A repository where I collect Java code, tools and knowledge in one place.)
Her şeyin bir Türkçe bir de İngilizce hali var. (Everything comes in both Turkish and English.)

```
tr/    Türkçe: kodlar, araclar, notlar (Turkish: code, tools, notes)
en/    İngilizce: code, tools, notes (English: code, tools, notes)
```

İlk kodlar Türkçe uyumlu yardımcılar, anotasyonla doğrulama ve bellek içi bir önbellek olacak. (The first code will be Turkish-aware helpers, annotation-based validation and an in-memory cache.)
Hazırlanıyor, içerik önümüzdeki haftalarda eklenecek. (Work in progress, content will be added over the coming weeks.)

İlk araç [csvfix](tr/araclar/csvfix/): Excel ile diğer programlar arasında Türkçe harfleri bozulan CSV dosyalarını düzelten bir komut satırı aracı. (The first tool, [csvfix](en/tools/csvfix/), fixes CSV files whose Turkish letters break between Excel and other programs.)

## Projeler (Projects)

Kopyalayıp hemen çalıştırabileceğin 8 hazır Java projesi [projeler/](projeler/) klasöründe. (Eight ready-to-run Java projects are in [projeler/](projeler/).)

- [not-defteri](projeler/not-defteri/): öğretmenler için not ve harf notu hesaplama, HTML rapor. (Grade book for teachers.)
- [sinav-hazirla](projeler/sinav-hazirla/): soru bankasından karışık sınav kitapçıkları ve cevap anahtarı. (Shuffled exam booklets and answer keys.)
- [tcmb-kur](projeler/tcmb-kur/): TCMB döviz kurları ve tutar çevirme. (Central Bank exchange rates and conversion.)
- [gorev-api](projeler/gorev-api/): framework'süz REST API ve web arayüzü. (A REST API with no framework.)
- [klasor-duzenle](projeler/klasor-duzenle/): dağınık klasörleri düzenleme, kopya bulma, geri alma. (Folder tidier with undo.)
- [mdsite](projeler/mdsite/): Markdown'dan statik site üretici. (Static site generator.)
- [ders-programi](projeler/ders-programi/): çakışmasız haftalık ders programı üretici. (School timetable generator.)
- [json-arac](projeler/json-arac/): JSON biçimlendirme, doğrulama ve sorgu aracı. (JSON command-line toolkit.)

Katkı kuralları: [Türkçe](tr/KATKI.md) · [English](en/CONTRIBUTING.md) (Contributing guide)

Lisans: MIT, [LICENSE](LICENSE). (License: MIT.)
