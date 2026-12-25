# Mülakat Prova

Mobil Programlama dersi için geliştirdiğim bir Android uygulaması. Yönetim Bilişim Sistemleri son sınıf öğrencisiyim; mezuniyete yaklaşırken iş görüşmelerine nasıl hazırlanacağımı düşünürken bu fikir çıktı. YBS mezunları hem yazılım hem yönetim tarafındaki pozisyonlara başvurabildiği için sorular da iki tarafı kapsıyor.

Uygulamada üç şey yapılabiliyor: soru kartlarıyla çalışmak, telefon ya da tabletle sesli ve kameralı mülakat provası yapmak, mülakat gününe kadar hazırlığı takip etmek.

## Uygulama nasıl kullanılıyor

İlk açılışta kullanıcıya hangi alanda mülakata gireceği soruluyor. Yazılım tarafında "Yazılım geliştirme" ve "Veri analizi", yönetim tarafında "İş analisti / ERP" ve "Proje yönetimi" var. Ardından mülakat tarihi seçiliyor; tarih henüz belli değilse "Henüz belli değil" denip geçilebiliyor, sonra Bugün ekranındaki takvim düğmesinden eklenebiliyor.

Ana ekranda 5 sekme var: Bugün, Kartlar, Prova, Ajanda ve İlerleme. Menü telefonda altta, tablette sol tarafta dikey duruyor.

**Bugün** ekranında dört renkli karo var: İK mülakatı, Teknik, Davranışsal ve Vaka. Karoya dokununca o kategoride henüz çalışılmamış ilk konu açılıyor. Altında provaya hızlı giriş, günlük 10 kartlık hedef ve seri (üst üste kaç gün çalışıldığı) görünüyor. Üstte mülakata kaç gün kaldığı yazıyor. En altta "Hazırlık araçları" var: STAR hikâye defteri, rozetler ve görüşmeciye sorulacak sorular.

**Kartlar** ekranında bütün konular kategorilere göre sıralı. Her alan için 140 kart var: 50 İK, 50 teknik, 20 davranışsal ve 20 vaka sorusu. Teknik sorular derste gördüğüm konulara göre seçildi; örneğin yazılım tarafında Python, Java, C#, Spring Boot, SQL ve HTML/CSS. Kartta önce sadece soru var; hoparlör simgesine basınca soru sesli okunuyor. Kullanıcı önce yüksek sesle cevaplıyor, sonra "Cevabı göster"e basıyor: kart dönüyor ve cevabın nasıl kurulacağı açılıyor. "Örnek cevabı göster" ile yapay zekâ o soru için kısa bir örnek cevap yazıyor; bu cevap telefonda saklandığı için ikinci seferde internetsiz de görünüyor. Kartı "Biliyorum", "Emin değilim" ya da "Bilmiyorum" diye işaretliyorsun. Kartlar aralıklı tekrar mantığıyla yeniden soruluyor: "Bilmiyorum" denen kart ertesi gün, "Emin değilim" denen 3 gün sonra, "Biliyorum" denen 7 gün sonra "Bugünkü tekrar" kutusuna düşüyor. Ayrı bir tarih alanı tutulmuyor; kartın işaretlendiği zamandan hesaplanıyor. Yıldızla işaretlediğin sorular da Favori sorular kutusuna gidiyor.

**Prova** ekranı uygulamanın asıl kısmı. "Provaya gir" deyince gerçek bir mülakatın sırasıyla 10 soru geliyor: önce beş genel soru (tanışma, motivasyon, bir STAR sorusu, bir durumsal soru, maaş), sonra üç farklı konudan teknik soru, bir vaka ve en sonda kapanış. Teknik sorular her konunun ilk üç temel sorusundan seçiliyor, böylece prova fazla zorlaşmıyor. Vakadan sadece ilk soru geliyor; diğer soruları ilkine bağlı olduğu için kartlarda sırasıyla çalışılıyor. Her konudan rastgele seçildiği için her prova farklı. Ön kamera açılıyor, soru ekranda yazıyor. "Cevaplamaya başla"ya basınca 2 dakikalık sayaç başlıyor ve konuştukların canlı olarak yazıya dökülüyor. Kameranın sağ üstünde yüz ifadesine göre Mutlu, Nötr ya da Gergin yazan bir duygu etiketi görünüyor. Cevap bitince sonraki soruya geçiliyor. On soru bitince sonuç ekranı açılıyor.

**Ajanda** ekranında dört sekme var. "Hazırlık" sekmesinde mülakattan önce yapılacakların listesi var (şirketi araştırmak, CV'yi gözden geçirmek, kıyafeti hazırlamak gibi), işaretlenenler kaydediliyor. "O gün" sekmesinde o gün için adım adım bir plan ve heyecanlanınca kullanılacak 1 dakikalık nefes egzersizi var (4 saniye al, 4 saniye tut, 6 saniye ver). "Sen sor" sekmesinde mülakatın sonundaki "Sizin bir sorunuz var mı?" kısmı için dokuz soru ve sormaktan kaçınılması gerekenler var. "Sonrası" sekmesi mülakattan sonraki teşekkür maili için: ne zaman gönderileceği, mailin dört parçası, kaçınılacaklar ve hazır bir şablon. Şablon CV'deki ad ve hedef pozisyonla dolduruluyor; görüşmecinin adı ve görüşmede konuşulan bir konu yazılınca maile ekleniyor. Metin kopyalanabiliyor ya da konu satırıyla birlikte e-posta uygulamasında açılabiliyor. Ekranın üstünde mülakat hatırlatmasını açıp kapatan bir anahtar var.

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

Yüz ifadesi için bir de duygu analizi var. Görüntü İşleme dersinde eğittiğim model ile ML Kit'in gülümseme ölçümü birlikte kullanılıyor ve ifade üç durumdan biri olarak gösteriliyor: Mutlu, Nötr ya da Gergin. Sonuç ekranında bu üç durumun oranı ve kısa bir yorum çıkıyor. Duygu analizi puanı etkilemiyor. Nasıl çalıştığı aşağıda, "Duygu analizi: Görüntü İşleme projesiyle bağlantı" bölümünde.

Kameraya bakışta bir sınır var: ML Kit göz bebeğinin nereye baktığını ölçemiyor, sadece başın yönünü ölçüyor. Yani "kameraya bakıyor" aslında "başı kameraya dönük" demek.

Sonuç ekranında puanın altında önceki provayla karşılaştırma da çıkıyor: puan kaç arttı ya da azaldı, kaç tane daha az dolgu kelime kullanıldı, kameraya bakış oranı nasıl değişti.

## STAR hikâye defteri

Davranışsal sorular ("Bana bir zamanı anlat...") hazırlıksız yakalanınca en zor cevaplanan sorular. Bu yüzden kullanıcının kendi deneyimlerini önceden yazabileceği bir defter ekledim. Her hikâyenin dört bölümü var: Durum, Görev, Eylem, Sonuç. Listede eksik bölümü olan hikâyelerin altında "Eksik: sonuç" gibi bir uyarı çıkıyor. Hikâyeler Room'da ayrı bir tabloda tutuluyor.

## Rozetler

Çalışmayı sürdürmek için küçük hedefler koydum: ilk kart, 50 kart, bir konuyu bitirmek, 3 ve 7 gün seri, ilk prova, 5 prova, 80 puan, dolgu kelimesiz bir prova, yüzde 80 kameraya bakış ve 3 STAR hikâyesi. Rozetler veri tabanına ayrıca kaydedilmiyor; her açılışta kartlardan, provalardan ve hikâyelerden yeniden hesaplanıyor. Kazanılmayan rozetler kilitli görünüyor ve altında nasıl kazanılacağı yazıyor.

## Mülakat hatırlatması

Mülakat tarihi seçildiyse mülakattan bir gün önce saat 20.00'de "Yarın mülakatın var", mülakat sabahı 08.00'de "Bugün mülakat günü" bildirimi geliyor. Zamanlamayı `AlarmManager` yapıyor, zamanı gelince `HatirlatmaAlici` bildirimi gösteriyor. Telefon kapanıp açılınca alarmlar silindiği için aynı alıcı telefon açıldığında alarmları yeniden kuruyor. Android 13 ve üstünde bildirim için izin isteniyor. Ajanda'daki "Bildirimi şimdi dene" ile bildirimin nasıl görüneceği hemen denenebiliyor.

## Mülakat asistanı (MulakatAi)

Sonuç ekranındaki puanı ve yorumları `MulakatAi` nesnesi üretiyor. Kural tabanlı çalışıyor, yani internete ya da bir yapay zekâ servisine bağlanmıyor. 100 puandan başlıyor ve ölçümlere göre puan düşüyor. Örneğin dolgu kelimeler toplam kelimelerin yüzde 8'ini geçerse 15 puan, kameraya bakış yüzde 40'ın altındaysa 12 puan düşüyor.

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

## Duygu analizi: Görüntü İşleme projesiyle bağlantı

Görüntü İşleme dersinde ayrı bir proje olarak yüz ifadesinden duygu tahmin eden bir model eğittim (Duygu Analizi, MobileNetV2, test doğruluğu %65). Bu modeli mülakat provasında da kullandım. İki proje birleştirilmedi; sadece eğitilmiş model buraya taşındı.

Model Python'da TensorFlow Lite'a çevrildi (`tflite_cevir.py`, Duygu Analizi klasöründe) ve `assets/duygu_model.tflite` olarak uygulamaya eklendi. ML Kit'in bulduğu yüz, Python projesindeki ön işlemenin aynısıyla hazırlanıyor (kare kırpma, gri ton, 96×96, histogram eşitleme) ve modele veriliyor.

İlk denemede model tek başına mülakat ortamında yeterince doğru çalışmadı: eğitim verisi çoğunlukla abartılı, poz verilmiş ifadelerden oluştuğu için sakin ve konuşan yüzlerde sık sık "Şaşkın" diyordu. Bu yüzden karma bir yöntem kullanılıyor:

- Ölçüm ağırlıklı olarak konuşmadığın kısa anlarda yapılıyor (ses tanımanın verdiği ses seviyesine bakılıyor), çünkü konuşurken açılan ağız modeli yanıltıyor. Uzun süre hiç ara verilmezse etiket donmasın diye 1,5 saniyede bir yine ölçülüyor.
- **Mutlu:** ML Kit'in gülümseme olasılığı yüksekse.
- **Gergin:** gülümseme yokken modelin olumsuz duygulara (Kızgın, İğrenme, Korku, Üzgün) verdiği toplam olasılık kişinin kendi normalinden belirgin şekilde yüksekse. Herkesin düz yüzü model için farklı göründüğü için (bazı yüzler sakinken bile üzgün ya da kızgın okunuyor) provanın ilk altı ölçümü o kişinin normali kabul ediliyor; gergin sayılmak için bu normalin en az 0,20 üstüne ve en az 0,55'e çıkmak gerekiyor. Kaş çatmak model için çoğunlukla Kızgın olduğu için o da gerginliğe sayılıyor.
- **Nötr:** diğer durumlarda.
- Gergin denmesi için son üç ölçümün en az ikisinin gergin olması gerekiyor, tek bir yanlış kare yetmiyor. Yüz düzelince Nötr ya da Mutlu beklemeden gösteriliyor.

Prova sırasında kameranın sağ üstünde canlı bir etiket var; sonuç ekranındaki "Duygu analizi" bölümünde üç durumun oranı çubukla gösteriliyor ve kısa bir yorum yazılıyor (örneğin gergin anlar çoksa nefes almak öneriliyor).

Bu bölüm sadece bilgi veriyor, prova puanını etkilemiyor; model %65 doğrulukta olduğu için yanılabilir. Model dosyası yoksa ya da cihazda çalışmazsa prova yine devam ediyor; sonuç ekranında analizin neden yapılamadığı yazıyor.

## CV hazırlama ve kontrol

Bugün ekranında "CV" seçilince iki araç çıkıyor.

**CV hazırla** altı adımlı bir form: kişisel bilgiler, hedef, deneyim ve projeler, eğitim, beceriler ve diller, ek bilgiler. Üstteki çubuk hangi adımda olunduğunu gösteriyor. Hedef pozisyon ve mesleki beceriler seçilen alana göre hap düğmeler olarak öneriliyor; deneyim, okul, program, dil ve belgeler kart olarak listeleniyor ve küçük bir pencereden ekleniyor. Her şey telefonda JSON olarak saklandığı için yarıda bırakılıp sonra devam edilebiliyor. Adımlar tek bir ekranda, `CvArayuz` nesnesindeki ortak parçalarla kodda kuruluyor; altı adım için altı ayrı uzun XML yazmak yerine bu yolu seçtim.

Son kontrolde bütün bilgiler özetleniyor; eksik olan satırda uyarı işareti çıkıyor ve satıra dokununca o adıma dönülüyor. Buradan iki yol var:

- **Yapay zekâ ile yaz:** Önce bir izin penceresi açılıyor ve neyin gönderilip neyin gönderilmediği yazıyor. Ad, telefon, e-posta, şehir ve bağlantılar gönderilmiyor; bunlar CV'ye telefonda ekleniyor. Kabul edilirse hedef, deneyimler, projeler, eğitim ve beceriler Groq'a gönderiliyor; yapay zekâ özeti yazıyor ve yazılan kısa notları eylem fiiliyle başlayan maddelere çeviriyor. Bilgi uydurmaması ve verilen sayıları koruması isteniyor. Cevap "OZET:", "DENEYIM 1:" gibi başlıklarla geliyor ve ilgili kayıtlara yerleştiriliyor.
- **Yapay zekâsız önizle:** Yazılanlar olduğu gibi kullanılıyor.

Yapay zekâya ulaşılamazsa (internet yok, anahtar yok ya da servis 25 saniyede cevap vermedi) CV yine düzenleniyor: `CvYazici` nesnesi, `MulakatAi` gibi kurallarla özeti bölüm, beceriler, deneyim ve hedeften üç cümle olarak kuruyor; notları ilk harfi büyük, noktalı ve en fazla 18 kelimelik maddelere çeviriyor. Sunumda bağlantı olmasa da akış kesilmiyor.

Önizlemede CV `Canvas` üzerine A4 boyutunda çiziliyor. Önizleme ücretsiz; kaydetmek için Premium ya da tek seferlik 59,99 TL'lik CV hakkı gerekiyor (demo ödeme). Kaydetme, derste QR kod uygulamasında gördüğümüz yöntemle yapılıyor: `CreateDocument` ile dosyanın yeri isteniyor, dönen `uri`'ye `openOutputStream` ile yazılıyor. PNG için önizleme bitmap'i `compress` ile kaydediliyor; PDF için aynı çizim `PdfDocument` sayfasına yapılıyor. PDF'teki yazılar resim değil gerçek metin, tasarım tek sütunlu ve resimsiz; şirketlerin CV tarayan programları (ATS) bu şekilde okuyabiliyor. Fotoğraf, doğum tarihi ve TC kimlik numarası bilerek eklenmiyor.

**ATS kontrolü** ekranında bir PDF seçiliyor ya da CV metni yapıştırılıyor. PDF'in ilk üç sayfası `PdfRenderer` ile resme çevriliyor ve resimdeki yazı ML Kit'in metin tanıma modeliyle okunuyor. ML Kit her yazı bloğunun sayfadaki yerini de verdiği için sayfanın tek mi iki sütunlu mu olduğu bulunuyor: en az üç kelimelik bloklardan üçü sol yarıda, üçü sağ yarıda duruyorsa sayfa iki sütunlu sayılıyor. Sonra `CvAnalizi` kurallarla şunlara bakıyor:

- Metin okunabiliyor mu (80 kelimeden az okunduysa CV büyük ihtimalle resim olarak kaydedilmiş)
- Tek sütunlu mu
- E-posta, telefon ve LinkedIn ya da GitHub var mı
- Eğitim, deneyim veya staj, projeler ve beceriler başlıkları var mı
- Uzunluk uygun mu, sonuçlar sayıyla anlatılmış mı, eylem fiilleri kullanılmış mı
- Tarihler tek biçimde mi yazılmış
- Anahtar kelimeler: seçilen alanın temel kelimeleri (yazılımda Python, Java, SQL, Git gibi)

Sonuç "geçer" ya da puan olarak değil, tamamlanan ve uyarı verilen maddeler olarak gösteriliyor, çünkü şirketlerin ATS programları farklı. "Alanlara yerleştir" düğmesi okunan metindeki ad, e-posta, telefon, bağlantılar, okul ve becerileri CV formuna aktarıyor; böylece eski CV'den yeni CV'ye geçiş kolaylaşıyor. Kontrol yapay zekâ kullanmıyor ve CV telefondan çıkmıyor.

## Kullandığım teknolojiler

| Ne | Neden |
|---|---|
| Kotlin, XML layout | Ekranların görünüşü XML dosyalarında, çalışma mantığı Kotlin kodunda; CV adımları gibi tekrar eden kısımlar kodda kuruluyor |
| Activity ve Fragment | Ana ekrandaki 5 sekme (Bugün, Kartlar, Prova, Ajanda, İlerleme) Fragment; kart, prova, tarih seçimi gibi ekranlar ayrı Activity |
| Room | Sorular, kartların durumu ve prova sonuçları telefondaki veri tabanında tutuluyor |
| SharedPreferences | Seçilen alan, mülakat tarihi, seri gibi küçük ayarlar ve CV bilgileri (JSON olarak) için |
| lifecycleScope ve coroutine | Veri tabanı işlemleri ekranı dondurmasın diye arka planda yapılıyor |
| SpeechRecognizer | Konuşmayı yazıya dökmek için |
| CameraX | Ön kamera görüntüsünü almak ve her kareyi analize göndermek için |
| ML Kit Face Detection | Yüz, baş açısı ve gülümseme tespiti; model uygulamanın içinde, internet gerekmiyor |
| TensorFlow Lite (LiteRT) | Görüntü İşleme projesinde eğitilen duygu modelini cihazda, internetsiz çalıştırma |
| ML Kit Text Recognition | CV kontrolünde PDF sayfasındaki yazıyı okuma; cihaz üstünde çalışıyor |
| PdfDocument, PdfRenderer | CV'yi PDF olarak yazma ve seçilen PDF'i sayfa sayfa resme çevirme |
| TextToSpeech | Kartlardaki soruları ve sesli mülakatta görüşmecinin sorularını okumak için |
| AlarmManager, BroadcastReceiver, bildirimler | Mülakat hatırlatması için |
| Groq API (HttpURLConnection, org.json) | İsteğe bağlı yapay zekâ özellikleri: prova geri bildirimi, örnek cevap, sesli mülakat ve CV yazma |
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
| `CvOlusturActivity`, `CvCizici` | Adım adım CV formu, A4 çizimi, önizleme ve PDF/PNG kaydetme |
| `DuyguAnalizci` | Görüntü İşleme projesindeki duygu modelini (TensorFlow Lite) çalıştıran sınıf |
| `CvVerisi`, `CvArayuz`, `CvGizlilik`, `CvYazici` | CV bilgilerinin saklanması, CV formunun ortak görünüm parçaları, yapay zekâ izin penceresi, internetsiz CV düzenleme kuralları |
| `CvKontrolActivity`, `CvAnalizi` | PDF'ten metin okuma ve sütun tespiti (PdfRenderer + ML Kit), kurallarla ATS kontrolü |
| `Ekran` | Birden fazla ekranda kullanılan küçük yardımcı fonksiyonlar (kenar boşlukları, tarih yazımı, kategori renkleri) |

## Deneme süresi ve ödeme

Uygulamayı gerçek bir ürün gibi düşünmek için ücretsiz ve ücretli kısım ayrımı ekledim. Soru kartlarının hepsi her zaman ücretsiz. Kameralı prova, Ayşe ile sesli mülakat ve yapay zekâ geri bildirimi Premium'a dahil.

Bugün ekranındaki "7 gün ücretsiz dene" yazısına dokununca üyelik ekranı açılıyor. Kullanıcı deneme koşullarını kabul edip kart bilgisini giriyor ama o gün ücret çekilmiyor. 7 gün içinde iptal ederse hiç ücret alınmıyor; iptal etmezse deneme sonunda Premium'a geçiyor (159,99 TL). Sadece CV isteyenler için CV PDF ayrıca 59,99 TL.

Ödeme tamamen demo: gerçek para alınmıyor, kart bilgisi hiçbir yere gönderilmiyor ve kaydedilmiyor, sadece biçimi kontrol ediliyor. Ekranda "Demo kartı kullan" düğmesi sahte bir test kartı dolduruyor. Sunumda akışı göstermek için üyelik ekranının altında "Denemeyi bitmiş göster" ve "Üyeliği sıfırla" düğmeleri var.

## Gizlilik

Kartlar, prova sonuçları ve ayarlar sadece telefondaki veri tabanında duruyor, hiçbir sunucuya gönderilmiyor. Kamera görüntüsü telefonda analiz ediliyor ve kaydedilmiyor. Ses tanıma ise telefonun kendi servisini kullanıyor; çoğu telefonda bu servis internete bağlanıyor, bu yüzden provada internet gerekebiliyor. Yapay zekâya yalnızca kullanıcı düğmeye basıp onay verirse ve yalnızca metin gönderiliyor.

## Çalıştırmak için

1. Projeyi Android Studio'da açın.
2. Gradle senkronizasyonu bitince bir emülatör ya da USB ile bağlı bir telefon seçip çalıştırın.
3. Provayı denemek için gerçek bir cihaz daha iyi; emülatörde kamera ve mikrofon her zaman düzgün çalışmıyor.

En düşük Android sürümü 7.0 (API 24). Telefon ve tablette çalışıyor; tablette ana ekrandaki karolar dört sütun oluyor ve menü yana geçiyor.

## Tasarım

Renkler yaprak tonlarından seçildi: limon `#DFE6B0`, toz moru `#A091A3`, lime `#B6C648`, erik `#543A55`, patlıcan `#260729`. Her mülakat kategorisinin kendi rengi var ve bu renk kartta, karoda ve grafiklerde aynı kalıyor; böylece bir sorunun hangi kategoriden geldiği renginden anlaşılıyor.
