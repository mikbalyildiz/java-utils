# gorev-api

Java 17 ve JDK'nın yerleşik `com.sun.net.httpserver.HttpServer` sınıfıyla yazılmış, **sıfır bağımlılıklı** bir yapılacaklar listesi (to-do) REST API'si. Veriler elle yazılmış küçük bir JSON okuyucu/yazıcı ile `gorevler.json` dosyasında saklanır. Kök adreste `fetch()` kullanan tek sayfalık bir HTML arayüzü de gelir.

*English version below.*

## Ne işe yarar?

- Görev ekleme, listeleme, filtreleme, güncelleme ve silme (CRUD)
- `GET /` adresinde tarayıcıdan kullanılabilen basit bir arayüz
- Doğru HTTP durum kodları (`200`, `201`, `204`, `400`, `404`, `405`, `413`, `422`, `500`)
- JSON formatında doğrulama hataları
- CORS başlıkları (`Access-Control-Allow-Origin: *`)
- `PORT` ortam değişkeniyle ayarlanabilen port (varsayılan `8080`)

## Neden faydalı?

Spring, Jakarta EE veya herhangi bir kütüphane olmadan bir REST API'nin nasıl çalıştığını görmek isteyenler için hazırlandı. Yönlendirme, gövde okuma, JSON ayrıştırma, doğrulama, durum kodları ve dosyaya kalıcı kayıt gibi konuların hepsi birkaç yüz satırlık okunabilir kodda bir arada. Çerçevelerin "sihir" olarak sakladığı şeyleri anlamak için iyi bir başlangıç noktası.

## Gereksinimler

- JDK 17 veya üstü
- Maven 3.8 veya üstü

## Çalıştırma

```bash
mvn -q compile exec:java
```

Ardından tarayıcıda <http://localhost:8080> adresini açın. Farklı bir port için:

```bash
PORT=9090 mvn -q compile exec:java
```

Çalıştırılabilir jar olarak:

```bash
mvn -q package
java -jar target/gorev-api-1.0.0.jar
```

Veri dosyasının yolu `GOREV_DOSYASI` ortam değişkeniyle değiştirilebilir (varsayılan: çalışma dizinindeki `gorevler.json`).

## Uç noktalar

| Metot    | Yol                    | Açıklama                                              | Başarılı yanıt |
|----------|------------------------|-------------------------------------------------------|----------------|
| `GET`    | `/`                    | HTML arayüzü                                          | `200`          |
| `GET`    | `/api/gorevler`        | Tüm görevler; `?durum=tamam` veya `?durum=bekliyor`   | `200`          |
| `GET`    | `/api/gorevler/{id}`   | Tek görev                                             | `200`          |
| `POST`   | `/api/gorevler`        | Yeni görev oluşturur (`baslik` zorunlu)               | `201`          |
| `PUT`    | `/api/gorevler/{id}`   | Görevi günceller; gönderilmeyen alanlar korunur       | `200`          |
| `DELETE` | `/api/gorevler/{id}`   | Görevi siler                                          | `204`          |

Görev alanları:

| Alan          | Tür     | Not                                      |
|---------------|---------|------------------------------------------|
| `id`          | sayı    | Sunucu atar                              |
| `baslik`      | metin   | Zorunlu, boş olamaz, en fazla 200 karakter |
| `aciklama`    | metin   | İsteğe bağlı, en fazla 2000 karakter     |
| `tamamlandi`  | boolean | Varsayılan `false`                       |
| `olusturulma` | metin   | ISO-8601 zaman damgası, sunucu atar      |

## curl örnekleri

Görev oluşturma:

```bash
curl -i -X POST http://localhost:8080/api/gorevler \
     -H 'Content-Type: application/json' \
     -d '{"baslik":"Süt al","aciklama":"Market dönüşü"}'
```

```http
HTTP/1.1 201 Created
Location: /api/gorevler/1
Content-type: application/json; charset=utf-8

{"id":1,"baslik":"Süt al","aciklama":"Market dönüşü","tamamlandi":false,"olusturulma":"2026-12-10T17:09:47Z"}
```

Listeleme:

```bash
curl http://localhost:8080/api/gorevler
```

```json
[{"id":1,"baslik":"Süt al","aciklama":"Market dönüşü","tamamlandi":false,"olusturulma":"2026-12-10T17:09:47Z"}]
```

Tamamlandı olarak işaretleme ve filtreleme:

```bash
curl -X PUT http://localhost:8080/api/gorevler/1 \
     -H 'Content-Type: application/json' -d '{"tamamlandi":true}'
curl 'http://localhost:8080/api/gorevler?durum=tamam'
```

```json
{"id":1,"baslik":"Süt al","aciklama":"Market dönüşü","tamamlandi":true,"olusturulma":"2026-12-10T17:09:47Z"}
```

Doğrulama hatası:

```bash
curl -X POST http://localhost:8080/api/gorevler \
     -H 'Content-Type: application/json' -d '{"baslik":""}'
```

```json
{"hata":"Doğrulama hatası","durum":422,"detaylar":["baslik boş olamaz"]}
```

Bulunamayan görev:

```bash
curl http://localhost:8080/api/gorevler/99
```

```json
{"hata":"Görev bulunamadı: 99","durum":404}
```

Silme:

```bash
curl -i -X DELETE http://localhost:8080/api/gorevler/1   # HTTP/1.1 204 No Content
```

Daha fazla örnek için `ornekler.http` (VS Code REST Client / IntelliJ HTTP Client) ve `ornekler.sh` dosyalarına bakın.

## Proje yapısı

```
src/main/java/io/github/mikbalyildiz/gorevapi/
  Main.java           giriş noktası, PORT ve GOREV_DOSYASI okunur
  GorevSunucusu.java  HTTP yönlendirme, doğrulama, yanıtlar
  GorevDeposu.java    JSON dosyasına yazan, thread-safe depo
  Gorev.java          görev kaydı (record)
  Json.java           elle yazılmış JSON okuyucu/yazıcı
src/main/resources/static/index.html   tek sayfalık arayüz
```

## Testler

```bash
mvn -q test
```

- `JsonTest`: JSON ayrıştırma, kaçış karakterleri, hatalı girdi, yazma
- `GorevDeposuTest`: CRUD, filtreleme, dosyaya kalıcılık
- `GorevSunucusuTest`: sunucuyu rastgele bir portta başlatıp `java.net.http.HttpClient` ile uçtan uca test eder

## Lisans

MIT. Ayrıntılar için [LICENSE](LICENSE) dosyasına bakın.

---

## English

`gorev-api` is a **zero-dependency** to-do list REST API written in Java 17 on top of the JDK's built-in `com.sun.net.httpserver.HttpServer`. Data is persisted to `gorevler.json` through a small hand-written JSON reader/writer, and a single-page HTML UI built with `fetch()` is served at the root path. ("Görev" means "task" in Turkish; identifiers and API fields are in Turkish.)

### What it does

- Create, list, filter, update and delete tasks
- Browser UI at `GET /`
- Proper HTTP status codes (`200`, `201`, `204`, `400`, `404`, `405`, `413`, `422`, `500`)
- Validation errors returned as JSON
- CORS headers (`Access-Control-Allow-Origin: *`)
- Port configurable through the `PORT` environment variable (default `8080`)

### Why it is useful

It shows how a REST API works without Spring, Jakarta EE or any library at all. Routing, body parsing, JSON encoding, validation, status codes and file persistence all live in a few hundred lines of readable code, which makes it a good way to learn what frameworks normally do for you.

### Requirements

- JDK 17 or newer
- Maven 3.8 or newer

### Run

```bash
mvn -q compile exec:java
```

Open <http://localhost:8080>. Use `PORT=9090 mvn -q compile exec:java` for another port, or build a runnable jar with `mvn -q package` and start it with `java -jar target/gorev-api-1.0.0.jar`. The data file location can be changed with `GOREV_DOSYASI` (default: `gorevler.json` in the working directory).

### Endpoints

| Method   | Path                   | Description                                             | Success |
|----------|------------------------|---------------------------------------------------------|---------|
| `GET`    | `/`                    | HTML UI                                                 | `200`   |
| `GET`    | `/api/gorevler`        | List tasks; optional `?durum=tamam` (done) or `?durum=bekliyor` (pending) | `200` |
| `GET`    | `/api/gorevler/{id}`   | Fetch one task                                          | `200`   |
| `POST`   | `/api/gorevler`        | Create a task (`baslik` = title, required)              | `201`   |
| `PUT`    | `/api/gorevler/{id}`   | Update a task; omitted fields keep their current value  | `200`   |
| `DELETE` | `/api/gorevler/{id}`   | Delete a task                                           | `204`   |

Fields: `id` (number, server-assigned), `baslik` (title, required, max 200 chars), `aciklama` (description, optional, max 2000 chars), `tamamlandi` (done flag, boolean), `olusturulma` (creation time, ISO-8601).

### curl examples

```bash
# Create
curl -X POST http://localhost:8080/api/gorevler \
     -H 'Content-Type: application/json' \
     -d '{"baslik":"Buy milk","aciklama":"On the way home"}'
# 201 {"id":1,"baslik":"Buy milk","aciklama":"On the way home","tamamlandi":false,"olusturulma":"2026-12-10T17:09:47Z"}

# List
curl http://localhost:8080/api/gorevler
# 200 [{"id":1,"baslik":"Buy milk",...}]

# Mark as done, then filter
curl -X PUT http://localhost:8080/api/gorevler/1 \
     -H 'Content-Type: application/json' -d '{"tamamlandi":true}'
curl 'http://localhost:8080/api/gorevler?durum=tamam'

# Validation error
curl -X POST http://localhost:8080/api/gorevler \
     -H 'Content-Type: application/json' -d '{"baslik":""}'
# 422 {"hata":"Doğrulama hatası","durum":422,"detaylar":["baslik boş olamaz"]}

# Delete
curl -i -X DELETE http://localhost:8080/api/gorevler/1
# HTTP/1.1 204 No Content
```

See `ornekler.http` and `ornekler.sh` for more.

### Tests

```bash
mvn -q test
```

Unit tests cover the JSON codec and the repository; an integration test starts the server on a random port and exercises every endpoint with `java.net.http.HttpClient`.

### License

MIT. See [LICENSE](LICENSE).
