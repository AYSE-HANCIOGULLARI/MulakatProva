# Mülakat Prova

YBS öğrencileri ve mezunları için mülakat hazırlık uygulaması. Android, Kotlin, XML layout.

## Özellikler (1. sürüm)

- **Açılış ekranı:** "Mülakat Prova" yazısıyla açılır.

- **Alan seçimi:** Yazılım (yazılım geliştirme, veri analizi) ve Yönetim (iş analisti / ERP, proje yönetimi)
- **Mülakat tarihi:** tarih seç ya da "henüz belli değil"; ana ekranda kalan gün
- **Soru kartları:** 162 kart, mülakatın akışına göre 4 kategoride: İK mülakatı (genel), teknik mülakat, davranışsal mülakat ve vaka çalışması. Her kartın arkasında cevabın nasıl kurulacağını gösteren bir ipucu var. Kartlar "biliyorum / emin değilim / bilmiyorum" olarak işaretlenir; emin olunmayanlar tekrara düşer.
- **Favoriler:** yıldızlanan kartlar "Favori sorular" bölümünde tekrar incelenir.
- **Bugün:** 4 renkli kategori karosu (İK, teknik, davranışsal, vaka), prova kısayolu, günlük 10 kart hedefi, seri ve favori hapları
- **Ajanda:** işaretlenebilir hazırlık listesi ve mülakat günü adımları
- **İlerleme:** seri ve bilinen kart karoları, son 7 günün kart grafiği, kategorilere ve konulara göre bilinen kart oranı
- **Deneme ve ücretli kullanım:** ilk 3 gün tüm kartlar açık; sonra her konunun ilk 3 kartı ücretsiz. Satın alma DEMO'dur, gerçek ödeme alınmaz.
- **Tablet desteği:** telefonda alt menü, tablette yan menü şeridi

## Özellikler (2. sürüm)

- **Prova:** her kategoriden bir soru; her cevap için 2 dakikalık sayaç
- **Konuşma analizi:** `SpeechRecognizer` konuşmayı yazıya döker; konuşma hızı, "şey, yani, ııı" gibi dolgu kelimeler ve cevap uzunluğu ölçülür
- **Kamera analizi:** CameraX + ML Kit yüz algılama; başın kameraya dönük olduğu süre, gülümseme ve baş hareketi
- **Mülakat asistanı (`MulakatAi`):** kural tabanlı değerlendirme; puan, güçlü yönler, geliştirilecekler ve her cevap için öneri (STAR kontrolü dahil)
- **Geçmiş:** prova sonuçları Room'da saklanır; Prova sekmesinde son provalar, İlerleme'de prova puanı grafiği
- **Düzeltmeler:** soru kartında görünür "İpucunu göster" düğmesi, Bugün ekranında tarih düğmesi, Yazılım geliştirme için vaka konusu

## Tasarım

Yaprak paleti: limon `#DFE6B0`, toz moru `#A091A3`, lime `#B6C648`, erik `#543A55`, patlıcan `#260729`. Her kategori kendi renginde gösterilir.

## Mimari

- **Ekranlar:** `MainActivity` 5 sekmeyi Fragment olarak gösterir; `AlanSecActivity`, `TarihActivity`, `KartActivity`, `ProvaActivity`, `ProvaSonucActivity` ayrı ekranlardır.
- **Veri:** Room (`Soru`, `SoruDao`, `ProvaSonucu`, `ProvaCevap`, `ProvaDao`, `MulakatDatabase`). Küçük ayarlar `Tercihler` ile SharedPreferences'ta tutulur.
- **Kurallar:** `Erisim` deneme süresini ve ücretsiz kart sınırını yönetir.
- **İçerik:** `SoruBankasi` (sorular ve ipuçları), `Alanlar` (bölüm, alan, konu), `AjandaIcerik`.

## Gizlilik

Bütün veriler yalnızca cihazdaki veri tabanında saklanır. Kamera görüntüsü cihazda analiz edilir ve kaydedilmez. Konuşma, cihazın ses tanıma servisiyle yazıya dökülür; bu servis internet kullanabilir.
