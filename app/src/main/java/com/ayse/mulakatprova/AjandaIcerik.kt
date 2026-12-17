package com.ayse.mulakatprova

// Ajanda ekranının içeriği: hazırlık listesi ve mülakat günü adımları.
object AjandaIcerik {

    data class Madde(val anahtar: String, val baslik: String, val aciklama: String)
    data class Bolum(val baslik: String, val maddeler: List<Madde>)

    val hazirlikListesi = listOf(
        Bolum("Bir gün önce", listOf(
            Madde("ilan", "İş ilanını yeniden oku", "İstenen beceriler, görüşme saati ve adres"),
            Madde("sirket", "Şirketi araştır", "Ürünleri, sektörü ve son haberleri"),
            Madde("kiyafet", "Kıyafetini hazırla", "Sade, temiz ve rahat"),
            Madde("ulasim", "Ulaşımı planla", "Yolu ve süresini kontrol et; 15 dakika erken çık")
        )),
        Bolum("Yanına al", listOf(
            Madde("cv", "Özgeçmişinin çıktısı", "İki kopya yeterli"),
            Madde("kimlik", "Kimlik kartı", "Bina girişinde istenebilir"),
            Madde("defter", "Defter ve kalem", "Sorularını ve notlarını yazmak için")
        )),
        Bolum("Çevrim içi görüşmeyse", listOf(
            Madde("baglanti", "Bağlantıyı dene", "Toplantı linkini önceden aç"),
            Madde("kamera", "Kamera ve mikrofonu kontrol et", "Işık önden gelsin, arka plan sade olsun"),
            Madde("bildirim", "Bildirimleri kapat", "Telefon ve bilgisayarda")
        )),
        Bolum("Mülakat sabahı", listOf(
            Madde("kahvalti", "Hafif kahvaltı", "Yeni bir şey deneme"),
            Madde("ozet", "Kendini tanıtma cümleni bir kez söyle", "1-2 dakikalık özet"),
            Madde("sorular", "Soracağın iki soruyu hatırla", "Kapanışta mutlaka sor")
        ))
    )

    val mulakatGunu = listOf(
        Madde("a1", "Beklerken", "Telefonun sessizde. Notlarına son bir kez bak, sonra bırak."),
        Madde("a2", "Sıra sana gelince", "Derin bir nefes al, omuzlarını gevşet."),
        Madde("a3", "Tanışırken", "Göz teması kur, gülümse ve adını net söyle."),
        Madde("a4", "Cevap verirken", "İlk cümleyi yavaş söyle. Soruyu anlamadıysan tekrarını iste."),
        Madde("a5", "Teknik soruda", "Bilmiyorsan dürüst ol; nasıl düşüneceğini yüksek sesle anlat."),
        Madde("a6", "Çıkarken", "Teşekkür et ve bir sonraki adımı sor.")
    )
}
