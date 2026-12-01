# Katkıda bulunma

[English](../en/CONTRIBUTING.md) | **Türkçe**

java-utils projesini geliştirmek için zaman ayırdığınız için teşekkürler. Hata
bildirimleri, düzeltmeler ve yeni yardımcılar memnuniyetle karşılanır.

## Pull request açmadan önce

1. Küçük bir düzeltmeden büyük her şey için önce bir issue açın; API
   üzerinde birlikte karar verelim.
2. Derleyip testleri çalıştırın:

   ```sh
   mvn verify
   ```

3. Public bir fonksiyon ekler ya da değiştirirseniz modülün README'sini
   ve `docs/tr` ile `docs/en` altındaki sayfalarını güncelleyin.

## Kod stili

- Java 17, JDK dışında bağımlılık yok (JUnit yalnızca testler için).
- Derleme `-Xlint:all -Werror` ile yapılır; uyarı bırakmayın.
- Public sınıf ve metotları Javadoc ile belgeleyin.
- Yeni kod, modülün `src/test` klasöründe JUnit 5 testleriyle birlikte gelir.
- Biçimlendirme `.editorconfig` dosyasına uyar.

## Commit mesajları

Modül adını kapsam olarak kullanan
[Conventional Commits](https://www.conventionalcommits.org/tr/) biçimi;
örneğin `feat(commons-tr): add TurkishStrings.initials` ya da
`fix(mini-cache): count loads only once`.
