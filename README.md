# Mülakat Prova

Mobil Programlama dersi için geliştirdiğim bir Android uygulaması. Yönetim Bilişim Sistemleri son sınıf öğrencisiyim; mezuniyete yaklaşırken iş görüşmelerine nasıl hazırlanacağımı düşünürken bu fikir çıktı. YBS mezunları hem yazılım hem yönetim tarafındaki pozisyonlara başvurabildiği için sorular da iki tarafı kapsıyor.

Uygulamada üç şey yapılabiliyor: soru kartlarıyla çalışmak, telefonla sesli ve kameralı mülakat provası yapmak, mülakat gününe kadar hazırlığı takip etmek.

## Uygulama nasıl kullanılıyor

İlk açılışta kullanıcıya hangi alanda mülakata gireceği soruluyor. Yazılım tarafında "Yazılım geliştirme" ve "Veri analizi", yönetim tarafında "İş analisti / ERP" ve "Proje yönetimi" var. Ardından mülakat tarihi seçiliyor; tarih henüz belli değilse "Henüz belli değil" denip geçilebiliyor, sonra Bugün ekranındaki takvim düğmesinden eklenebiliyor.

Ana ekranda alt menüde beş sekme var (tablette bu menü sol tarafta dikey duruyor):

**Bugün** ekranında dört renkli karo var: İK mülakatı, Teknik, Davranışsal ve Vaka. Karoya dokununca o kategoride henüz çalışılmamış ilk konu açılıyor. Altında provaya hızlı giriş, günlük 10 kartlık hedef ve seri (üst üste kaç gün çalışıldığı) görünüyor. Üstte mülakata kaç gün kaldığı yazıyor. En altta "Hazırlık araçları" var: STAR hikâye defteri, rozetler ve görüşmeciye sorulacak sorular.

**Kartlar** ekranında bütün konular kategorilere göre sıralı. Her alan için 140 kart var: 50 İK, 50 teknik, 20 davranışsal ve 20 vaka sorusu. Teknik sorular derste gördüğüm konulara göre seçildi; örneğin yazılım tarafında Python, Java, C#, Spring Boot, SQL ve HTML/CSS. Kartta önce sadece soru var; hoparlör simgesine basınca soru sesli okunuyor. Kullanıcı önce yüksek sesle cevaplıyor, sonra "Cevabı göster"e basıyor: kart dönüyor ve cevabın nasıl kurulacağı açılıyor. "Örnek cevabı göster" ile yapay zekâ o soru için kısa bir örnek cevap yazıyor; bu cevap telefonda saklandığı için ikinci seferde internetsiz de görünüyor. Kartı "Biliyorum", "Emin değilim" ya da "Bilmiyorum" diye işaretliyorsun. Kartlar aralıklı tekrar mantığıyla yeniden soruluyor: "Bilmiyorum" denen kart ertesi gün, "Emin değilim" denen 3 gün sonra, "Biliyorum" denen 7 gün sonra "Bugünkü tekrar" kutusuna düşüyor. Ayrı bir tarih alanı tutulmuyor; kartın işaretlendiği zamandan hesaplanıyor. Yıldızla işaretlediğin sorular da Favori sorular kutusuna gidiyor.

**Prova** ekranı uygulamanın asıl kısmı. "Provaya gir" deyince gerçek bir mülakatın sırasıyla 10 soru geliyor: tanışma ve motivasyonla açılıyor, üç farklı konudan teknik soru, bir STAR sorusu, bir vaka, bir durumsal ya da zor soru, en sonda maaş ve kapanış. Her konudan rastgele seçildiği için her prova farklı. Ön kamera açılıyor, soru ekranda yazıyor. "Cevaplamaya başla"ya basınca 2 dakikalık sayaç başlıyor ve konuştukların canlı olarak yazıya dökülüyor. Cevap bitince sonraki soruya geçiliyor. On soru bitince sonuç ekranı açılıyor.

**Ajanda** ekranında üç sekme var. "Hazırlık" sekmesinde mülakattan önce yapılacakların listesi var (şirketi araştırmak, CV'yi gözden geçirmek, kıyafeti hazırlamak gibi), işaretlenenler kaydediliyor. "Mülakat günü" sekmesinde o gün için adım adım bir plan ve heyecanlanınca kullanılacak 1 dakikalık nefes egzersizi var (4 saniye al, 4 saniye tut, 6 saniye ver). "Sen sor" sekmesinde mülakatın sonundaki "Sizin bir sorunuz var mı?" kısmı için dokuz soru ve sormaktan kaçınılması gerekenler var. Ekranın üstünde mülakat hatırlatmasını açıp kapatan bir anahtar var.

**İlerleme** ekranında son 7 günde kaç kart çalışıldığı çubuk grafikle, prova puanları ayrı bir grafikle gösteriliyor. Her kategoride ve her konuda kartların ne kadarının bilindiği de burada.

## Provada neler ölçülüyor

Konuşma, Android'in kendi ses tanıma servisiyle (`SpeechRecognizer`) yazıya dökülüyor. Bu metinden şunlar hesaplanıyor:

- Konuşma hızı: dakikada kaç kelime söylendiği. 70'in altı yavaş, 150'nin üstü hızlı kabul ediliyor.
- Dolgu kelimeler: "şey", "yani", "hani", "işte", "ııı" gibi kelimelerin sayısı.
- Cevap uzunluğu: 30 kelimeden kısa cevaplar "kısa" sayılıyor.

Kamera tarafında CameraX ile ön kameradan gelen her kare ML Kit'in yüz algılama modeline veriliyor. Model yüzün nerede olduğunu, başın hangi yöne döndüğünü ve gülümseme olasılığını veriyor. Buradan:

- Kameraya bakış: başın sağa-sola ve yukarı-aşağı en fazla 15 derece dönük olduğu karelerin oranı.
- Gülümseme: gülümseme olasılığının yüzde 60'ı geçtiği karelerin oranı.
- Baş hareketi: başın bir kareden diğerine 3 dereceden fazla döndüğü karelerin oranı.

Burada bir sınır var: ML Kit göz bebeğinin nereye baktığını ölçemiyor, sadece başın yönünü ölçüyor. Yani "kameraya bakıyor" aslında "başı kameraya dönük" demek.

Sonuç ekranında puanın altında önceki provayla karşılaştırma da çıkıyor: puan kaç arttı ya da azaldı, kaç tane daha az dolgu kelime kullanıldı, kameraya bakış oranı nasıl değişti.

## STAR hikâye defteri

Davranışsal sorular ("Bana bir zamanı anlat...") hazırlıksız yakalanınca en zor cevaplanan sorular. Bu yüzden kullanıcının kendi deneyimlerini önceden yazabileceği bir defter ekledim. Her hikâyenin dört bölümü var: Durum, Görev, Eylem, Sonuç. Listede eksik bölümü olan hikâyelerin altında "Eksik: sonuç" gibi bir uyarı çıkıyor. Hikâyeler Room'da ayrı bir tabloda tutuluyor.

## Rozetler

Çalışmayı sürdürmek için küçük hedefler koydum: ilk kart, 50 kart, bir konuyu bitirmek, 3 ve 7 gün seri, ilk prova, 5 prova, 80 puan, dolgu kelimesiz bir prova, yüzde 80 kameraya bakış ve 3 STAR hikâyesi. Rozetler veri tabanına ayrıca kaydedilmiyor; her açılışta kartlardan, provalardan ve hikâyelerden yeniden hesaplanıyor. Kazanılmayan rozetler kilitli görünüyor ve altında nasıl kazanılacağı yazıyor.

## Mülakat hatırlatması

Mülakat tarihi seçildiyse mülakattan bir gün önce saat 20.00'de "Yarın mülakatın var", mülakat sabahı 08.00'de "Bugün mülakat günü" bildirimi geliyor. Zamanlamayı `AlarmManager` yapıyor, zamanı gelince `HatirlatmaAlici` bildirimi gösteriyor. Telefon kapanıp açılınca alarmlar silindiği için aynı alıcı telefon açıldığında alarmları yeniden kuruyor. Android 13 ve üstünde bildirim için izin isteniyor. Ajanda'daki "Bildirimi şimdi dene" ile bildirimin nasıl görüneceği hemen denenebiliyor.

## Mülakat asistanı (MulakatAi)

Sonuç ekranındaki puanı ve yorumları `MulakatAi` nesnesi üretiyor. Derste gördüğümüz `DiyetAi` örneğindeki gibi kural tabanlı çalışıyor, yani internete ya da bir yapay zekâ servisine bağlanmıyor. 100 puandan başlıyor ve ölçümlere göre puan düşüyor. Örneğin dolgu kelimeler toplam kelimelerin yüzde 8'ini geçerse 15 puan, kameraya bakış yüzde 40'ın altındaysa 12 puan düşüyor.

Sonuç ekranında "Puan nasıl hesaplandı" bölümü, 100'den başlayıp hangi nedenle kaç puan düştüğünü satır satır gösteriyor. Bu puan konuşmayı ve duruşu ölçüyor, cevabın içeriğinin doğruluğunu ölçmüyor; içerik için yapay zekâ her cevaba 10 üzerinden puan veriyor.

Her cevap için de ayrı bir yorum yazılıyor. Bu yorum sorunun kategorisine göre değişiyor:

- İK sorularında cevapta proje, staj ya da ekip gibi somut bir örnek geçip geçmediğine bakılıyor.
- Teknik sorularda "örneğin", "projemde" gibi örnek veren bir ifade aranıyor.
- Davranışsal sorularda STAR yöntemi kontrol ediliyor: kişinin kendi yaptığını anlatıp anlatmadığı ("yaptım", "çözdüm" gibi fiiller) ve sonucu söyleyip söylemediği.
- Vaka sorularında cevabın adım adım anlatılıp anlatılmadığına ("önce", "sonra", "son olarak") bakılıyor.

## Yapay zekâ ile ayrıntılı geri bildirim

Sonuç ekranında isteğe bağlı bir "Yapay zekâya sor" düğmesi var. Basınca sorular, yazıya dökülmüş cevaplar ve ölçüm sayıları Groq'un ücretsiz API'sine gönderiliyor. Model bir İK uzmanı gibi genel izlenim, her soru için bir öneri ve bir sonraki provada odaklanılacak tek şeyi yazıyor. İlk kullanımda neyin gönderileceği söylenip onay alınıyor. Kamera görüntüsü ve ses kaydı gönderilmiyor.

Önce Google'ın Gemini modelini Firebase üzerinden denedim; bağlantı çalıştı ama denediğim saatlerde sunucu sık sık "yoğun" cevabı verdi. Sunumda takılma riskini azaltmak için Groq'a geçtim. Ücretsiz katmandaki üç model (`openai/gpt-oss-120b`, `qwen/qwen3.8-27b`, `openai/gpt-oss-20b`) sırayla deneniyor; biri yanıt vermezse sıradakine geçiliyor. Hiçbiri yanıt vermezse uygulama bozulmuyor, `MulakatAi`'nin değerlendirmesi zaten ekranda duruyor.

API anahtarı koda yazılmıyor. `local.properties` dosyasına `GROQ_API_KEY=...` satırı olarak ekleniyor; bu dosya GitHub'a gönderilmiyor. Anahtar yoksa proje yine derleniyor, sadece yapay zekâ düğmesi "anahtar tanımlı değil" diyor.

## Yapay zekâ ile sesli mülakat

Prova sekmesinden açılan ayrı bir mod. Görüşmeci rolündeki yapay zekâ (Groq) seçilen alana göre bir soru yazıyor, telefon bunu Android'in `TextToSpeech` özelliğiyle Türkçe sesli okuyor. Okuma bitince mikrofon kendiliğinden açılıyor, aday konuşuyor ve "Cevabımı gönder"e basıyor. Görüşmeci cevaba bir cümleyle karşılık veriyor; cevap kısa ya da belirsizse takip sorusu soruyor, yeterliyse sıradaki konuya geçiyor. Konular sırasıyla kendini tanıtma, motivasyon, teknik soru, davranışsal soru ve vaka. Sonunda görüşmeci kapanış yapıp değerlendirme yazıyor.

Görüşmeci her seferinde önceki bütün konuşmayı görüyor, böylece cevaplara göre devam edebiliyor. Yapay zekâ yanıt vermezse görüşme yarıda kalmıyor; sorular soru bankasından gelmeye devam ediyor.

## Kullandığım teknolojiler

| Ne | Neden |
|---|---|
| Kotlin, XML layout | Derste bu şekilde ilerledik |
| Activity ve Fragment | Ana ekrandaki beş sekme Fragment; kart, prova, tarih seçimi gibi ekranlar ayrı Activity |
| Room | Sorular, kartların durumu ve prova sonuçları telefondaki veri tabanında tutuluyor |
| SharedPreferences | Seçilen alan, mülakat tarihi, seri gibi küçük ayarlar için |
| lifecycleScope ve coroutine | Veri tabanı işlemleri ekranı dondurmasın diye arka planda yapılıyor |
| SpeechRecognizer | Konuşmayı yazıya dökmek için |
| CameraX | Ön kamera görüntüsünü almak ve her kareyi analize göndermek için |
| ML Kit Face Detection | Yüz, baş açısı ve gülümseme tespiti; model uygulamanın içinde, internet gerekmiyor |
| TextToSpeech | Sesli mülakatta görüşmecinin sorularını okumak için |
| AlarmManager, BroadcastReceiver, bildirimler | Mülakat hatırlatması için |
| Groq API (HttpURLConnection, org.json) | İsteğe bağlı yapay zekâ geri bildirimi |
| Material Components | Düğmeler, tarih seçici, ilerleme çubukları, yazı alanları |

## Dosyalar

Kotlin dosyaları `app/src/main/java/com/ayse/mulakatprova` klasöründe.

| Dosya | İçinde ne var |
|---|---|
| `GirisActivity` | Açılışta 1,5 saniye "Mülakat Prova" yazısını gösteren ekran |
| `MainActivity` | Alt menü ve beş sekme arasında geçiş. Alan seçilmemişse alan seçimine yönlendiriyor |
| `AlanSecActivity`, `TarihActivity` | İlk kurulumdaki iki adım |
| `BugunFragment`, `KartlarFragment`, `ProvaFragment`, `AjandaFragment`, `IlerlemeFragment` | Alt menüdeki beş sekme |
| `KartActivity` | Soru kartı ekranı |
| `ProvaActivity` | Kamera, ses tanıma ve sayaç burada |
| `ProvaSonucActivity` | Prova bittikten sonraki sonuç ekranı |
| `MulakatAi` | Provayı değerlendiren kurallar |
| `YapayZekaAsistan` | Groq'a gönderilen metni hazırlayan ve cevabı alan nesne |
| `GorusmeActivity` | Yapay zekâ ile sesli mülakat ekranı |
| `HikayelerActivity`, `HikayeActivity` | STAR hikâye listesi ve hikâye yazma ekranı |
| `Hikaye`, `HikayeDao` | Hikâye tablosu ve sorgular |
| `Rozetler`, `RozetlerActivity` | Rozetlerin hesaplanması ve rozet ekranı |
| `NefesActivity` | 1 dakikalık nefes egzersizi |
| `Hatirlatici`, `HatirlatmaAlici` | Hatırlatmaları kuran nesne ve zamanı gelince bildirimi gösteren alıcı |
| `Soru`, `SoruDao` | Soru tablosu ve sorgular |
| `ProvaSonucu`, `ProvaDao` | Prova sonucu ve cevap tabloları, sorgular |
| `MulakatDatabase` | Room veri tabanı. İlk açılışta soru bankasını yüklüyor. Hikâye tablosu eklenirken eski veriler silinmesin diye 3'ten 4'e bir geçiş (migration) yazıldı |
| `SoruBankasi` | 350 soru ve ipuçları; her alan için kartlarda 140 soru |
| `Alanlar` | Bölüm, alan, kategori ve konu listeleri |
| `Tercihler` | SharedPreferences işlemleri |
| `Erisim` | Deneme ve Premium kuralları (hangi özellik açık) |
| `UyelikActivity`, `OdemeActivity` | Üyelik ekranı ve demo ödeme ekranı |
| `AjandaIcerik` | Hazırlık listesi, mülakat günü planı ve görüşmeciye sorulacak sorular |
| `Ekran` | Birden fazla ekranda kullanılan küçük yardımcı fonksiyonlar (kenar boşlukları, tarih yazımı, kategori renkleri) |

## Deneme süresi ve ödeme

Uygulamayı gerçek bir ürün gibi düşünmek için ücretsiz ve ücretli kısım ayrımı ekledim. Soru kartlarının hepsi her zaman ücretsiz. Kameralı prova, Ayşe ile sesli mülakat ve yapay zekâ geri bildirimi Premium'a dahil.

Bugün ekranındaki "7 gün ücretsiz dene" yazısına dokununca üyelik ekranı açılıyor. Kullanıcı deneme koşullarını kabul edip kart bilgisini giriyor ama o gün ücret çekilmiyor. 7 gün içinde iptal ederse hiç ücret alınmıyor; iptal etmezse deneme sonunda Premium'a geçiyor (150 TL). Sadece CV isteyenler için CV PDF ayrıca 60 TL.

Ödeme tamamen demo: gerçek para alınmıyor, kart bilgisi hiçbir yere gönderilmiyor ve kaydedilmiyor, sadece biçimi kontrol ediliyor. Ekranda "Demo kartı kullan" düğmesi sahte bir test kartı dolduruyor. Sunumda akışı göstermek için üyelik ekranının altında "Denemeyi bitmiş göster" ve "Üyeliği sıfırla" düğmeleri var.

## Gizlilik

Kartlar, prova sonuçları ve ayarlar sadece telefondaki veri tabanında duruyor, hiçbir sunucuya gönderilmiyor. Kamera görüntüsü telefonda analiz ediliyor ve kaydedilmiyor. Ses tanıma ise telefonun kendi servisini kullanıyor; çoğu telefonda bu servis internete bağlanıyor, bu yüzden provada internet gerekebiliyor. Yapay zekâya yalnızca kullanıcı düğmeye basıp onay verirse ve yalnızca metin gönderiliyor.

## Çalıştırmak için

1. Projeyi Android Studio'da açın.
2. Gradle senkronizasyonu bitince bir emülatör ya da USB ile bağlı bir telefon seçip çalıştırın.
3. Provayı denemek için gerçek bir cihaz daha iyi; emülatörde kamera ve mikrofon her zaman düzgün çalışmıyor.

En düşük Android sürümü 7.0 (API 24). Telefon ve tablette çalışıyor; tablette ana ekrandaki karolar dört sütun oluyor ve menü yana geçiyor.

## Bundan sonra eklenecekler

- CV oluşturma: form doldurulup ATS'ye uygun tek sayfalık bir CV önizlenecek ve PDF olarak kaydedilecek.
- CV kontrolü: yüklenen CV'nin metni okunup eksik bölümler ve iş ilanındaki anahtar kelimelerle uyumu kontrol edilecek.

## Tasarım

Renkler yaprak tonlarından seçildi: limon `#DFE6B0`, toz moru `#A091A3`, lime `#B6C648`, erik `#543A55`, patlıcan `#260729`. Her mülakat kategorisinin kendi rengi var ve bu renk kartta, karoda ve grafiklerde aynı kalıyor; böylece bir sorunun hangi kategoriden geldiği renginden anlaşılıyor.
