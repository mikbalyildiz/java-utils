---
title: Markdown Rehberi
date: 2026-12-01
tags: [markdown, rehber]
---

Bu yazı, mdsite'ın desteklediği Markdown öğelerini tek sayfada gösterir.

## Metin biçimleri

Metinde **kalın**, *italik*, ***kalın ve italik*** ile `satır içi kod` kullanılabilir.
HTML etiketleri güvenli biçimde kaçırılır: <script> bir etiket olarak çalışmaz.

## Listeler

- Elma
- Armut
  - Ankara armudu
  - Deveci armudu
- Kiraz

## Alıntı

> Bir dil bir insan, iki dil iki insan.

## Kod bloğu

```java
public class Merhaba {
    public static void main(String[] args) {
        System.out.println("Merhaba, dünya!");
    }
}
```

## Tablo

| Öğe       | Sözdizimi      | Hizalama |
|:----------|:--------------:|---------:|
| Başlık    | `# Başlık`     | sol      |
| Kalın     | `**metin**`    | orta     |
| Bağlantı  | `[ad](adres)`  | sağ      |

---

## Bağlantı ve görsel

[Hakkında sayfası](hakkinda.md) menüde de yer alır.

![mdsite kapak görseli](kapak.svg "Kapak")
