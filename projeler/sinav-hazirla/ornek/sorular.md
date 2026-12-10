# Programlama Temelleri - Soru Bankası

> Her soru "## " ile başlar. Sonundaki #etiket konuyu belirtir.
> Doğru seçenek "*" ile, diğerleri "-" ile yazılır. "puan:" satırı isteğe bağlıdır (varsayılan 5).

## Java'da değeri sonradan değiştirilemeyen bir değişken tanımlamak için hangi anahtar kelime kullanılır? #degiskenler
- const
* final
- static
- let

## Aşağıdakilerden hangisi Java'da ilkel (primitive) bir veri türü değildir? #degiskenler
- int
- boolean
* String
- double

## `int x = 7 / 2;` ifadesinden sonra x değişkeninin değeri nedir? #operatorler
- 3.5
* 3
- 4
- 0

## `10 % 3` ifadesinin sonucu nedir? #operatorler
* 1
- 3
- 0
- 3.33

## Mantıksal "VE" işlemi Java'da hangi operatörle yazılır? #operatorler
- ||
- !
* &&
- &|

## Aşağıdaki döngü ekrana kaç kez "Merhaba" yazar? #donguler
puan: 10
    for (int i = 0; i < 5; i++) {
        System.out.println("Merhaba");
    }
- 4
* 5
- 6
- Sonsuz kez

## Koşul en baştan yanlış olsa bile gövdesi en az bir kez çalışan döngü hangisidir? #donguler
- for
- while
* do-while
- for-each
- switch

## Bir döngüden anında çıkmak için hangi ifade kullanılır? #donguler
- continue
- return 0
* break
- exit

## Döngünün o anki adımını atlayıp bir sonraki adıma geçmek için hangi ifade kullanılır? #donguler
* continue
- break
- skip
- next

## `int[] dizi = new int[5];` için geçerli en büyük indis kaçtır? #diziler
- 5
* 4
- 6
- 0

## Java'da bir dizinin eleman sayısına nasıl erişilir? #diziler
- dizi.size()
- dizi.length()
* dizi.length
- dizi.count

## Dizinin sınırları dışındaki bir indise erişilirse ne olur? #diziler
- Derleme hatası oluşur
- 0 değeri döner
* ArrayIndexOutOfBoundsException fırlatılır
- Dizi otomatik olarak büyür

## Değer döndürmeyen bir metodun dönüş türü ne olarak yazılır? #metotlar
- null
* void
- empty
- none

## Aynı isimde fakat farklı parametre listesine sahip metotlar yazmaya ne denir? #metotlar
puan: 10
* Aşırı yükleme (overloading)
- Ezme (overriding)
- Kalıtım (inheritance)
- Kapsülleme (encapsulation)
- Özyineleme (recursion)

## Bir metodun kendi kendini çağırmasına ne ad verilir? #metotlar
- Döngü
- Kalıtım
* Özyineleme (recursion)
- Çok biçimlilik

## Nesne yönelimli programlamada bir sınıfın başka bir sınıftan özellik devralmasına ne denir? #nesne
- Kapsülleme
* Kalıtım
- Soyutlama
- Arayüz

## Java'da bir sınıfın başka bir sınıftan türetildiğini belirten anahtar kelime hangisidir? #nesne
- implements
- inherits
* extends
- super

## Sınıf alanlarını `private` yapıp erişimi metotlarla sağlamak hangi ilkeye örnektir? #nesne
* Kapsülleme
- Kalıtım
- Çok biçimlilik
- Özyineleme

## Aşağıdakilerden hangisi bir algoritmanın zaman karmaşıklığını ifade eden gösterimdir? #algoritma
- UML
* Büyük O (Big-O)
- JSON
- ASCII

## Sıralı bir dizide arama yaparken her adımda arama aralığını yarıya indiren algoritma hangisidir? #algoritma
- Doğrusal arama
- Kabarcık sıralaması
* İkili arama (binary search)
- Seçmeli sıralama
