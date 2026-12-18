package com.ayse.mulakatprova

// YBS mezunlarının mülakatlarda karşılaştığı sorular.
// Her soru için "ipucu": cevabın nasıl kurulacağına dair kısa yol gösterici (hazır cevap değil).
object SoruBankasi {

    private fun s(soru: String, ipucu: String) = soru to ipucu

    // Her alanda sorulan ortak sorular
    private val ortak: Map<String, List<Pair<String, String>>> = mapOf(
        "Tanışma ve özgeçmiş" to listOf(
            s("Kendinden bahseder misin?",
                "Bugün (YBS son sınıf), geçmiş (öne çıkan proje veya staj), gelecek (bu pozisyonda ne yapmak istediğin) sırasıyla 1-2 dakikada anlat."),
            s("Neden Yönetim Bilişim Sistemleri okudun?",
                "İş ve teknolojinin kesiştiği yeri sevdiğini somut bir örnekle anlat; bölümün sana kazandırdığı iki beceriyi söyle."),
            s("Özgeçmişinde en çok gurur duyduğun şey ne?",
                "Tek bir proje seç; senin rolünü, kullandığın aracı ve ölçülebilir sonucu söyle."),
            s("Stajında ne yaptın, ne öğrendin?",
                "Yaptığın 2-3 somut işi ve bunların ekibe faydasını anlat; öğrendiğin şeyi bu pozisyona bağla."),
            s("Güçlü yönlerin neler?",
                "İlana uyan iki güçlü yön seç, her birini kısa bir örnekle kanıtla."),
            s("Gelişmeye açık bir yönün var mı?",
                "Gerçek ama işi engellemeyen bir yön söyle ve onu geliştirmek için şu an ne yaptığını ekle.")
        ),
        "Motivasyon ve şirket uyumu" to listOf(
            s("Neden bu şirkette çalışmak istiyorsun?",
                "Şirketin ürünü, sektörü ya da projelerinden araştırdığın somut bir şeyi söyle ve kendi ilgi alanınla bağla."),
            s("Bu pozisyon için neden uygunsun?",
                "İlandaki 2-3 beklentiyi seç; her birine özgeçmişinden bir kanıt eşleştir."),
            s("Beş yıl sonra kendini nerede görüyorsun?",
                "Bu alanda derinleşen, sorumluluk alan biri olarak anlat; şirketin içinde büyümeyi hedeflediğini göster."),
            s("Seni işinde en çok ne motive eder?",
                "Öğrenmek, sorun çözmek ya da işe yarayan bir şey üretmek gibi samimi bir neden seç ve örnekle."),
            s("Ekip içinde mi yoksa tek başına mı çalışmayı tercih edersin?",
                "İkisinde de rahat olduğunu, işin türüne göre seçtiğini iki kısa örnekle göster."),
            s("Şirketimiz hakkında ne biliyorsun?",
                "Sektörü, ana ürün veya hizmeti ve son bir gelişmeyi söyle; bunun seni neden ilgilendirdiğini ekle.")
        ),
        "Bir zamanı anlat (STAR)" to listOf(
            s("Bir ekip çalışmasında yaşadığın anlaşmazlığı ve nasıl çözdüğünü anlat.",
                "STAR: Durum, Görev, Eylem, Sonuç. Kimseyi suçlamadan, senin attığın adımı ve ortaya çıkan sonucu vurgula."),
            s("Sıkışık bir teslim tarihine nasıl yetiştiğini anlat.",
                "Önceliklendirmeyi nasıl yaptığını, neyi ertelediğini ve sonucu sayıyla anlat."),
            s("Bir hatanı ve ondan ne öğrendiğini anlat.",
                "Küçük ama gerçek bir hata seç; fark ettiğin an, düzeltmen ve tekrar olmaması için aldığın önlemi anlat."),
            s("Daha önce hiç bilmediğin bir şeyi hızlıca öğrendiğin bir zamanı anlat.",
                "Öğrenme yöntemini (doküman, kurs, deneme) ve öğrendiğini nerede kullandığını söyle."),
            s("Bir işte inisiyatif aldığın bir zamanı anlat.",
                "Kimse istemeden gördüğün sorunu, önerini ve bunun ekibe faydasını anlat."),
            s("Zor bir kişiyle çalışmak zorunda kaldığın bir durumu anlat.",
                "Kişiyi değil davranışı anlat; iletişimi nasıl düzelttiğini ve işi nasıl bitirdiğinizi söyle.")
        ),
        "Durumsal sorular" to listOf(
            s("Teslim gününde işin bitmeyeceğini fark etsen ne yaparsın?",
                "Hemen yöneticine haber verir, biten kısmı ve kalan için gerçekçi bir süre önerirsin."),
            s("Yöneticinin verdiği bir görevin yanlış olduğunu düşünürsen ne yaparsın?",
                "Kanıtınla birlikte birebir konuşur, alternatif önerirsin; son karar ona aitse uygularsın."),
            s("Aynı anda iki acil iş gelirse hangisine öncelik verirsin?",
                "Etkiye ve teslim tarihine göre karar verdiğini, emin değilsen yöneticine danıştığını anlat."),
            s("Bir ekip arkadaşın işini yapmıyorsa ne yaparsın?",
                "Önce onunla konuşup engeli öğrenirsin; çözülmezse işi etkilediği için yöneticiye taşırsın."),
            s("Müşteri sürekli fikir değiştiriyorsa ne yaparsın?",
                "Değişiklikleri yazılı kayda aldığını, etkisini (süre, maliyet) gösterip onay istediğini anlat."),
            s("Bilmediğin bir konuda soru sorulursa ne yaparsın?",
                "Bilmediğini dürüstçe söyler, nasıl öğreneceğini ve ne zaman dönüş yapacağını belirtirsin.")
        ),
        "Maaş ve çalışma şartları" to listOf(
            s("Maaş beklentin nedir?",
                "Önceden sektör ve şehir için araştırma yap; tek rakam yerine makul bir aralık söyle."),
            s("Ne zaman işe başlayabilirsin?",
                "Okul veya mevcut işin durumuna göre net bir tarih söyle."),
            s("Fazla mesai veya hafta sonu çalışma hakkında ne düşünüyorsun?",
                "Gerektiğinde destek olacağını söyle; bunun sürekli olup olmadığını sormaktan çekinme."),
            s("Uzaktan, hibrit ya da ofiste çalışma tercihin nedir?",
                "Esnek olduğunu, ama ilk dönemde ekibi tanımak için ofisin faydalı olduğunu düşündüğünü söyleyebilirsin."),
            s("Başka şirketlerle de görüşüyor musun?",
                "Dürüst ol; görüşmelerin olduğunu ama bu pozisyonun önceliğin olduğunu nedeniyle söyle."),
            s("Şehir değiştirmeye ya da seyahate açık mısın?",
                "Gerçek durumunu söyle; açıksan hangi koşullarda olduğunu belirt.")
        ),
        "Zor sorular" to listOf(
            s("Neden seni işe alalım?",
                "İlanın üç beklentisine karşı üç kanıt sırala ve bir cümleyle bitir."),
            s("Not ortalaman neden daha yüksek değil?",
                "Bahane üretme; o dönemde neye odaklandığını (proje, iş, staj) ve şu anki öğrenme hızını göster."),
            s("Deneyimin az; bunu nasıl telafi edeceksin?",
                "Projeler, staj ve hızlı öğrenme örnekleriyle cevapla; ilk 3 ayda ne yapacağını söyle."),
            s("Bir önceki işinden ya da stajından neden ayrıldın?",
                "Olumsuz konuşma; dönemin bittiğini veya yeni bir şey öğrenmek istediğini anlat."),
            s("Bu işi yaparken en çok neyi zor bulacağını düşünüyorsun?",
                "Gerçekçi bir zorluk seç ve ona nasıl hazırlandığını söyle."),
            s("Kendini 1'den 10'a kadar puanlasan SQL bilgine kaç verirsin?",
                "Abartma; puanı neyi bildiğin ve neyi öğrenmekte olduğunla gerekçelendir.")
        ),
        "Kapanış" to listOf(
            s("Bize sormak istediğin bir şey var mı?",
                "Mutlaka 1-2 soru sor: ekibin bir günü nasıl geçiyor, ilk üç ayda benden ne beklenir gibi."),
            s("Son olarak eklemek istediğin bir şey var mı?",
                "Pozisyona uygunluğunu tek cümleyle özetle ve teşekkür et."),
            s("Süreç hakkında ne bilmek istersin?",
                "Bir sonraki adımı ve ne zaman dönüş yapılacağını sor."),
            s("Ekipte kimlerle çalışacağımı sorabilir miyim?",
                "Bu soruyu sormak ilgini gösterir; ekip yapısını ve kime bağlı çalışacağını öğren."),
            s("Bu pozisyonda başarıyı nasıl ölçüyorsunuz?",
                "Görüşmeciye sorulacak iyi bir soru; cevabı not al ve kendi güçlü yönünle bağla."),
            s("Görüşmeden sonra teşekkür e-postası göndermeli miyim?",
                "Evet; aynı gün kısa bir teşekkür ve görüşmede konuşulan bir noktaya değinen bir cümle yeterli.")
        )
    )

    // Alana özel teknik sorular
    private val teknik: Map<String, Map<String, List<Pair<String, String>>>> = mapOf(
        "Yazılım geliştirme" to mapOf(
            "Nesne yönelimli programlama" to listOf(
                s("OOP'nin dört temel ilkesi nedir?",
                    "Kapsülleme, kalıtım, çok biçimlilik, soyutlama. Her birine bir cümlelik gerçek hayat örneği ver."),
                s("Interface ile abstract class arasındaki fark nedir?",
                    "Interface bir sözleşmedir, birden fazlası uygulanabilir; abstract class ortak kod ve durum taşıyabilir, tek kalıtım."),
                s("Overloading ve overriding farkı nedir?",
                    "Overloading aynı isim farklı parametre; overriding alt sınıfın üst sınıftaki metodu yeniden yazması."),
                s("Kapsülleme neden önemlidir?",
                    "Veriyi private tutup erişimi metotlarla kontrol etmek, hatalı kullanımı engeller ve değişikliği kolaylaştırır."),
                s("SOLID ilkelerinden birini açıklar mısın?",
                    "Örneğin Tek Sorumluluk: her sınıfın değişmek için tek bir nedeni olmalı. Kendi projenden örnek ver.")
            ),
            "Veri tabanı ve SQL" to listOf(
                s("Primary key ile foreign key farkı nedir?",
                    "Primary key satırı benzersiz tanımlar; foreign key başka tablonun primary key'ine bağlanarak ilişki kurar."),
                s("INNER JOIN ile LEFT JOIN farkı nedir?",
                    "INNER yalnızca iki tabloda eşleşenleri, LEFT soldaki tüm satırları ve eşleşmeyenler için NULL getirir."),
                s("Normalizasyon nedir, neden yapılır?",
                    "Tekrarlayan veriyi ayrı tablolara bölerek tutarsızlığı önlemek. 1NF, 2NF, 3NF'i kısaca say."),
                s("Index ne işe yarar, dezavantajı var mı?",
                    "Aramayı hızlandırır; ama yer kaplar ve ekleme/güncellemeyi yavaşlatır."),
                s("WHERE ile HAVING farkı nedir?",
                    "WHERE gruplamadan önce satırları, HAVING GROUP BY sonrası grupları filtreler.")
            ),
            "Web ve API" to listOf(
                s("REST API nedir?",
                    "HTTP üzerinden kaynaklara GET, POST, PUT, DELETE ile erişilen, durumsuz bir mimari tarz."),
                s("GET ile POST arasındaki fark nedir?",
                    "GET veri ister ve parametreleri adreste taşır; POST veri gönderir, gövdede taşır."),
                s("HTTP durum kodlarından 200, 404 ve 500 ne anlama gelir?",
                    "200 başarılı, 404 kaynak bulunamadı, 500 sunucu hatası."),
                s("JSON nedir, neden yaygın kullanılır?",
                    "Anahtar-değer biçiminde hafif bir veri formatı; okunması ve dillerde işlenmesi kolay."),
                s("Kimlik doğrulama ile yetkilendirme farkı nedir?",
                    "Doğrulama kim olduğunu, yetkilendirme neye erişebileceğini belirler.")
            ),
            "Git ve yazılım süreci" to listOf(
                s("Git'te commit, push ve pull ne yapar?",
                    "Commit değişikliği yerelde kaydeder, push uzak depoya gönderir, pull uzaktakini çeker ve birleştirir."),
                s("Branch neden kullanılır?",
                    "Ana kodu bozmadan yeni özellik veya düzeltme üzerinde ayrı çalışmak için."),
                s("Merge conflict nedir, nasıl çözersin?",
                    "Aynı satır iki dalda farklı değiştiğinde olur; iki sürümü karşılaştırıp doğru olanı seçer, test edersin."),
                s("Yazılım geliştirme yaşam döngüsünün aşamaları nelerdir?",
                    "Gereksinim, tasarım, geliştirme, test, yayına alma, bakım."),
                s("Birim testi neden yazılır?",
                    "Küçük kod parçalarının doğru çalıştığını otomatik kontrol eder, değişiklikte hatayı erken yakalar.")
            ),
            "Veri yapıları ve algoritma" to listOf(
                s("Dizi (array) ile bağlı liste farkı nedir?",
                    "Dizide indeksle hızlı erişim, bağlı listede araya ekleme-silme hızlıdır."),
                s("Stack ve queue nedir?",
                    "Stack son giren ilk çıkar (LIFO), queue ilk giren ilk çıkar (FIFO). Birer kullanım örneği ver."),
                s("Big O gösterimi neyi ifade eder?",
                    "Girdi büyüdükçe algoritmanın süresinin nasıl arttığını; örneğin O(n) doğrusal, O(1) sabit."),
                s("HashMap nasıl çalışır?",
                    "Anahtarın hash değeriyle kova seçilir; ortalama O(1) erişim sağlar."),
                s("Bir dizide tekrar eden elemanı nasıl bulursun?",
                    "Gördüklerini bir küme (Set) içinde tut; tekrar görünce bulmuş olursun. O(n) çözüm.")
            ),
            "Android ve Kotlin" to listOf(
                s("Activity ile Fragment farkı nedir?",
                    "Activity bir ekranın kendisi; Fragment bir Activity içinde yeniden kullanılabilen ekran parçası."),
                s("Activity yaşam döngüsünü anlatır mısın?",
                    "onCreate, onStart, onResume, onPause, onStop, onDestroy; ekran dönünce yeniden oluşturulduğunu ekle."),
                s("Room nedir, neden kullanılır?",
                    "SQLite üzerinde çalışan veri tabanı kütüphanesi; Entity, DAO ve Database ile güvenli erişim sağlar."),
                s("Kotlin'de val ile var farkı nedir?",
                    "val bir kez atanır (değişmez), var sonradan değiştirilebilir."),
                s("Coroutine neden kullanılır?",
                    "Veri tabanı ve ağ gibi uzun işleri ana iş parçacığını kilitlemeden arka planda yapmak için.")
            ),
            "Vaka: canlıda çıkan hata" to listOf(
                s("Uygulama canlıya çıktıktan sonra kullanıcılar giriş yapamıyor. İlk ne yaparsın?",
                    "Önce etkiyi ölç (kaç kullanıcı, ne zamandan beri), ekibe haber ver, son yapılan değişikliği kontrol et; gerekirse geri al."),
                s("Hatanın kaynağını nasıl bulursun?",
                    "Logları ve hata kayıtlarını incele, hatayı test ortamında tekrar oluştur, son commit'leri karşılaştır."),
                s("Hızlı çözüm mü, kalıcı çözüm mü? Nasıl karar verirsin?",
                    "Kullanıcıyı hemen kurtaracak geçici çözümü uygula, ardından kök nedeni bulup kalıcı düzeltmeyi planla."),
                s("Müşteriye ve yöneticine durumu nasıl anlatırsın?",
                    "Teknik detaya boğmadan ne olduğunu, etkisini, ne yaptığını ve tahmini çözüm süresini açıkça söyle."),
                s("Aynı hatanın tekrar olmaması için ne yaparsın?",
                    "Bu durumu yakalayan bir test yaz, canlıya çıkış kontrol listesini güncelle ve ekiple kısa bir değerlendirme yap.")
            )
        ),
        "Veri analizi" to mapOf(
            "SQL sorguları" to listOf(
                s("Her kategorideki toplam satışı nasıl bulursun?",
                    "SELECT kategori, SUM(tutar) FROM satislar GROUP BY kategori;"),
                s("En çok satış yapan 5 müşteriyi nasıl listelersin?",
                    "GROUP BY müşteri, SUM ile topla, ORDER BY toplam DESC, LIMIT 5."),
                s("Hiç sipariş vermemiş müşterileri nasıl bulursun?",
                    "Müşteriler LEFT JOIN siparişler, WHERE sipariş_id IS NULL."),
                s("COUNT(*) ile COUNT(sütun) farkı nedir?",
                    "COUNT(*) tüm satırları, COUNT(sütun) yalnızca o sütunu NULL olmayanları sayar."),
                s("Window function (ör. ROW_NUMBER) ne işe yarar?",
                    "Satırları gruplamadan sıralama veya kümülatif hesap yapmaya yarar; ör. her müşterinin son siparişi.")
            ),
            "Excel ve pivot" to listOf(
                s("Pivot tablo ne işe yarar?",
                    "Büyük veriyi sürükle-bırak ile özetler; ör. bölgeye ve aya göre satış toplamı."),
                s("DÜŞEYARA (VLOOKUP) nasıl çalışır, sınırı nedir?",
                    "Aranan değeri ilk sütunda bulup aynı satırdaki değeri getirir; sola bakamaz, XLOOKUP bunu çözer."),
                s("ETOPLA ve ÇOKETOPLA ne zaman kullanılır?",
                    "Tek koşullu ve çok koşullu toplam için; ör. 'İstanbul' ve 'Ocak' satışları."),
                s("Veri temizlerken nelere dikkat edersin?",
                    "Tekrarlar, boş hücreler, yanlış biçimli tarih ve sayılar, tutarsız yazımlar."),
                s("Koşullu biçimlendirme ne işe yarar?",
                    "Hedefin altındaki değerleri renklendirerek dikkat çekmesini sağlar.")
            ),
            "İstatistik temelleri" to listOf(
                s("Ortalama, medyan ve mod farkı nedir?",
                    "Ortalama aritmetik ortalama, medyan ortadaki değer, mod en sık görülen. Uç değer varsa medyan daha güvenilir."),
                s("Korelasyon nedensellik demek midir?",
                    "Hayır; iki değişkenin birlikte değişmesi birinin diğerine yol açtığını göstermez. Örnek ver."),
                s("Standart sapma neyi gösterir?",
                    "Verinin ortalamadan ne kadar yayıldığını."),
                s("Uç değer (outlier) ile ne yaparsın?",
                    "Önce hata mı gerçek mi olduğunu araştırır, sonra çıkarır, sınırlar ya da ayrı raporlarsın."),
                s("A/B testi nedir?",
                    "İki sürümü rastgele gruplara gösterip hangisinin daha iyi sonuç verdiğini istatistiksel olarak karşılaştırmak.")
            ),
            "Power BI ve görselleştirme" to listOf(
                s("Hangi durumda çubuk, hangi durumda çizgi grafik kullanırsın?",
                    "Kategorileri karşılaştırmak için çubuk, zaman içindeki değişim için çizgi."),
                s("Power BI'da ölçü (measure) ile hesaplanmış sütun farkı nedir?",
                    "Hesaplanmış sütun her satırda saklanır; ölçü filtreye göre anlık hesaplanır."),
                s("İyi bir pano (dashboard) nasıl olmalı?",
                    "Az sayıda net gösterge, en önemli bilgi sol üstte, filtreler tutarlı, renkler anlam taşır."),
                s("Pasta grafik neden çoğu zaman önerilmez?",
                    "Dilimlerin büyüklüğünü karşılaştırmak zordur; birkaç kategori dışında çubuk grafik daha okunaklı."),
                s("Veri modelinde ilişki (relationship) neden kurulur?",
                    "Farklı tabloları ortak anahtarla bağlayıp birlikte filtrelemek ve hesaplamak için.")
            ),
            "Python ile veri" to listOf(
                s("Pandas'ta DataFrame nedir?",
                    "Satır ve sütunlardan oluşan, Excel tablosuna benzeyen veri yapısı."),
                s("Eksik verileri pandas ile nasıl bulur ve doldurursun?",
                    "isnull().sum() ile bulur, fillna veya dropna ile doldurur ya da silersin."),
                s("groupby ne işe yarar?",
                    "Veriyi bir sütuna göre gruplayıp her grup için toplam, ortalama gibi hesaplar yapar."),
                s("İki tabloyu pandas'ta nasıl birleştirirsin?",
                    "merge ile ortak anahtar üzerinden; SQL JOIN'e benzer."),
                s("Analiz sonucunu yönetime nasıl sunarsın?",
                    "Önce tek cümlelik bulgu, sonra destekleyen 1-2 grafik, en sonda öneri.")
            ),
            "Vaka: veriden karar" to listOf(
                s("Satışlar geçen aya göre %20 düştü. Nereden başlarsın?",
                    "Veriyi doğrula, sonra bölge, ürün, kanal ve müşteri tipine göre kır; düşüşün nerede yoğunlaştığını bul."),
                s("Bir kampanyanın başarılı olup olmadığını nasıl ölçersin?",
                    "Kampanya öncesi ve sonrası, mümkünse kontrol grubuyla karşılaştır; tek metrik yerine birkaç metrik seç."),
                s("Müşteri kaybını (churn) azaltmak için hangi verilere bakarsın?",
                    "Son alışveriş zamanı, sıklık, şikayetler, kullanım düşüşü; riskli grubu belirle."),
                s("Yöneticin verinin gösterdiğine inanmıyorsa ne yaparsın?",
                    "Veri kaynağını ve yöntemini şeffafça göster, farklı bir kesitle doğrula."),
                s("Hangi KPI'ları takip etmeyi önerirsin?",
                    "İşin hedefine bağlı 3-5 gösterge; ör. dönüşüm oranı, sepet ortalaması, tekrar alım oranı.")
            )
        ),
        "İş analisti / ERP" to mapOf(
            "Gereksinim toplama" to listOf(
                s("Fonksiyonel ve fonksiyonel olmayan gereksinim farkı nedir?",
                    "Fonksiyonel sistemin ne yapacağı (fatura kesmek), fonksiyonel olmayan nasıl yapacağı (hız, güvenlik)."),
                s("Gereksinim toplarken hangi yöntemleri kullanırsın?",
                    "Görüşme, atölye çalışması, gözlem, anket, mevcut doküman incelemesi."),
                s("Kullanıcı hikâyesi (user story) nasıl yazılır?",
                    "'Bir ... olarak, ... istiyorum, böylece ...' kalıbı ve kabul kriterleriyle."),
                s("Paydaşlar çelişen istekler getirirse ne yaparsın?",
                    "İstekleri iş hedefine göre önceliklendirir, etkisini gösterip ortak karar toplantısı yaparsın."),
                s("İyi bir gereksinim nasıl olmalı?",
                    "Açık, test edilebilir, ölçülebilir ve tek anlamlı.")
            ),
            "Süreç modelleme" to listOf(
                s("BPMN nedir?",
                    "İş süreçlerini olay, görev, karar ve akışlarla gösteren standart gösterim."),
                s("As-is ve to-be süreç farkı nedir?",
                    "As-is mevcut durum, to-be iyileştirilmiş hedef süreç."),
                s("Use case diyagramı ne gösterir?",
                    "Aktörlerin sistemle hangi amaçlarla etkileşime girdiğini."),
                s("Bir süreçteki darboğazı nasıl bulursun?",
                    "Her adımın süresini ve bekleme zamanını ölç; işin biriktiği adımı bul."),
                s("Veri akış diyagramı (DFD) ne işe yarar?",
                    "Verinin süreçler, veri depoları ve dış varlıklar arasında nasıl aktığını gösterir.")
            ),
            "ERP sistemleri" to listOf(
                s("ERP nedir, şirkete ne kazandırır?",
                    "Finans, satın alma, satış, stok gibi süreçleri tek veri tabanında birleştirir; veri tekrarını ve hatayı azaltır."),
                s("SAP'de FI, MM ve SD modülleri neyi kapsar?",
                    "FI finans muhasebe, MM malzeme ve satın alma, SD satış ve dağıtım."),
                s("Satın alma süreci (procure-to-pay) adımları nelerdir?",
                    "Talep, sipariş, mal kabul, fatura doğrulama, ödeme."),
                s("ERP projeleri neden başarısız olabilir?",
                    "Belirsiz gereksinim, yetersiz eğitim, veri göçü sorunları, üst yönetim desteğinin olmaması."),
                s("Veri göçü (data migration) sırasında nelere dikkat edersin?",
                    "Veri temizliği, eşleştirme kuralları, deneme aktarımı ve sonrası doğrulama.")
            ),
            "Test ve kabul" to listOf(
                s("UAT (kullanıcı kabul testi) nedir?",
                    "Son kullanıcının sistemin iş ihtiyacını karşıladığını gerçek senaryolarla onaylaması."),
                s("Test senaryosu nasıl yazılır?",
                    "Ön koşul, adımlar, beklenen sonuç ve gerçekleşen sonuç alanlarıyla."),
                s("Bir hata (bug) raporunda neler olmalı?",
                    "Adımlar, beklenen ve gerçekleşen sonuç, ekran görüntüsü, önem derecesi."),
                s("Regresyon testi neden yapılır?",
                    "Yeni değişikliğin eski çalışan özellikleri bozmadığını görmek için."),
                s("Kabul kriteri neden önemlidir?",
                    "İşin ne zaman 'bitti' sayılacağını herkes için netleştirir.")
            ),
            "Paydaş iletişimi" to listOf(
                s("Teknik bir konuyu teknik olmayan birine nasıl anlatırsın?",
                    "Jargonsuz, günlük hayattan bir benzetmeyle ve onun işine etkisiyle anlat."),
                s("Paydaş analizi nasıl yapılır?",
                    "Etki ve ilgi düzeyine göre sınıflandırır, her gruba uygun iletişim sıklığı belirlersin."),
                s("Toplantı sonrası ne yaparsın?",
                    "Alınan kararları, sorumluları ve tarihleri yazılı olarak paylaşırsın."),
                s("Bir isteğe 'hayır' demen gerekirse nasıl söylersin?",
                    "Gerekçesiyle ve mümkünse alternatif bir çözümle."),
                s("Yazılım ekibi ile iş birimi arasında köprü olmak ne demek?",
                    "İş ihtiyacını teknik dile, teknik kısıtları iş diline çevirmek.")
            ),
            "Vaka: süreç iyileştirme" to listOf(
                s("Fatura onayı 10 gün sürüyor. Nasıl kısaltırsın?",
                    "Süreci adım adım çiz, bekleme noktalarını bul, onay basamaklarını ve otomasyon fırsatlarını incele."),
                s("Stok sayımında sürekli fark çıkıyor. Ne yaparsın?",
                    "Farkın hangi ürün ve depoda yoğunlaştığını bul; giriş-çıkış kayıt süreçlerini kontrol et."),
                s("Müşteri şikayetleri artıyor. Hangi veriyle başlarsın?",
                    "Şikayetleri konu, kanal ve ürüne göre sınıflandır; en sık nedeni bul."),
                s("Manuel bir Excel raporunu nasıl otomatikleştirirsin?",
                    "Veri kaynağını tespit et, sorguyla çek, Power BI veya ERP raporuna taşı."),
                s("İyileştirmenin işe yaradığını nasıl kanıtlarsın?",
                    "Önce-sonra ölçümü: süre, maliyet, hata oranı.")
            )
        ),
        "Proje yönetimi" to mapOf(
            "Agile ve Scrum" to listOf(
                s("Scrum'daki roller nelerdir?",
                    "Product Owner, Scrum Master ve geliştirme ekibi; her birinin sorumluluğunu kısaca söyle."),
                s("Sprint nedir?",
                    "1-4 haftalık, sonunda çalışan bir ürün parçası çıkan sabit süreli çalışma dönemi."),
                s("Daily stand-up'ta ne konuşulur?",
                    "Dün ne yaptım, bugün ne yapacağım, önümde engel var mı."),
                s("Waterfall ile Agile farkı nedir?",
                    "Waterfall aşamaları sırayla bir kez yapar; Agile kısa döngülerle sürekli geri bildirim alır."),
                s("Backlog nasıl önceliklendirilir?",
                    "İş değerine, riske ve bağımlılıklara göre; ör. MoSCoW yöntemi.")
            ),
            "Planlama ve takvim" to listOf(
                s("Gantt şeması ne işe yarar?",
                    "Görevleri, sürelerini ve bağımlılıklarını zaman çizelgesinde gösterir."),
                s("Kritik yol nedir?",
                    "Projenin en kısa bitiş süresini belirleyen, gecikmesi tüm projeyi geciktiren görevler zinciri."),
                s("İş kırılım yapısı (WBS) nedir?",
                    "Projeyi yönetilebilir küçük iş paketlerine bölmek."),
                s("Bir görevin süresini nasıl tahmin edersin?",
                    "Geçmiş benzer işler, ekip görüşü ve iyimser-kötümser-olası tahminlerin ortalaması."),
                s("Kilometre taşı (milestone) nedir?",
                    "Projede önemli bir noktanın tamamlandığını gösteren, süresi olmayan işaret.")
            ),
            "Risk yönetimi" to listOf(
                s("Risk ile sorun (issue) farkı nedir?",
                    "Risk henüz gerçekleşmemiş olası olay, sorun gerçekleşmiş olay."),
                s("Riskleri nasıl önceliklendirirsin?",
                    "Olasılık ve etki matrisine göre."),
                s("Riske karşı hangi stratejiler uygulanır?",
                    "Kaçınma, azaltma, transfer etme ve kabul etme."),
                s("Projede en sık görülen riskler nelerdir?",
                    "Kapsam kayması, kaynak eksikliği, belirsiz gereksinim, bağımlılık gecikmeleri."),
                s("Risk kaydında hangi bilgiler bulunur?",
                    "Risk tanımı, olasılık, etki, sahibi ve önlem planı.")
            ),
            "Kapsam ve bütçe" to listOf(
                s("Kapsam kayması (scope creep) nedir, nasıl önlenir?",
                    "Onaysız eklenen işler; değişiklik talebi süreci ve net kapsam belgesiyle önlenir."),
                s("Proje üçgeni nedir?",
                    "Kapsam, süre ve maliyet; birini değiştirmek diğerlerini etkiler."),
                s("Bütçe aşılırsa ne yaparsın?",
                    "Nedenini bulur, kapsamı ve önceliği gözden geçirir, paydaşlara seçenekleri sunarsın."),
                s("Kazanılmış değer (earned value) neyi ölçer?",
                    "Planlanan ve gerçekleşen iş ile harcanan maliyeti karşılaştırarak projenin durumunu."),
                s("Değişiklik talebini nasıl yönetirsin?",
                    "Yazılı al, etkisini analiz et, onaya sun, onaylanırsa planı güncelle.")
            ),
            "Ekip ve iletişim" to listOf(
                s("Motivasyonu düşen bir ekibi nasıl toparlarsın?",
                    "Nedenini birebir konuşarak öğrenir, küçük kazanımları görünür kılar, engelleri kaldırırsın."),
                s("RACI matrisi nedir?",
                    "Her iş için kimin yaptığı, kimin sorumlu olduğu, kime danışıldığı ve kimin bilgilendirildiği."),
                s("Uzaktan çalışan ekiple iletişimi nasıl yönetirsin?",
                    "Düzenli kısa toplantılar, yazılı kararlar ve ortak görev panosuyla."),
                s("Ekip içi çatışmayı nasıl yönetirsin?",
                    "Tarafları ayrı ayrı dinler, ortak hedefe odaklanan bir çözümde buluşturursun."),
                s("Proje durumunu yönetime nasıl raporlarsın?",
                    "Kısa özet, renkli durum (yeşil, sarı, kırmızı), riskler ve gerekli kararlar.")
            ),
            "Vaka: geciken proje" to listOf(
                s("Proje iki hafta geride. İlk ne yaparsın?",
                    "Gecikmenin nedenini ve kritik yola etkisini bul, paydaşlara dürüstçe bildir."),
                s("Teslim tarihi değişmeyecekse hangi seçeneklerin var?",
                    "Kapsamı azaltmak, kaynak eklemek ya da paralel çalışmak; her birinin riskini söyle."),
                s("Kilit bir ekip üyesi projeden ayrılırsa ne yaparsın?",
                    "Bilgi aktarımı planı yapar, işleri yeniden dağıtır, gerekirse takvimi güncellersin."),
                s("Müşteri projenin ortasında yeni bir özellik isterse ne yaparsın?",
                    "Değişiklik talebi olarak değerlendirir, süre ve maliyet etkisini gösterip onay istersin."),
                s("Projeden ders çıkarmak için ne yaparsın?",
                    "Proje sonunda ekiple 'neler iyi gitti, neler geliştirilmeli' toplantısı yapıp kayda geçirirsin.")
            )
        )
    )

    // Veri tabanına eklenecek tüm sorular
    fun tumSorular(): List<Soru> {
        val liste = mutableListOf<Soru>()
        for ((konu, sorular) in ortak) {
            sorular.forEachIndexed { i, (soru, ipucu) ->
                liste.add(Soru(alan = Alanlar.ORTAK, konu = konu, soru = soru, ipucu = ipucu, sira = i))
            }
        }
        for ((alan, konular) in teknik) {
            for ((konu, sorular) in konular) {
                sorular.forEachIndexed { i, (soru, ipucu) ->
                    liste.add(Soru(alan = alan, konu = konu, soru = soru, ipucu = ipucu, sira = i))
                }
            }
        }
        return liste
    }
}
