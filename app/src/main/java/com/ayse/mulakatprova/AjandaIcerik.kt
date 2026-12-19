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

    // Mülakatın sonunda "Sizin bir sorunuz var mı?" denince sorulabilecek sorular.
    // aciklama: bu sorunun görüşmeciye ne gösterdiği
    val gorusmeciyeSorular = listOf(
        Bolum("İş ve ekip", listOf(
            Madde("s1", "Bu pozisyonda tipik bir gün nasıl geçiyor?", "İşi gerçekten anlamak istediğini gösterir"),
            Madde("s2", "Ekip kaç kişi, kimlerle birlikte çalışacağım?", "Ekip çalışmasına önem verdiğini gösterir"),
            Madde("s3", "İlk üç ayda benden ne bekliyorsunuz?", "Hızlı uyum sağlamaya hazır olduğunu gösterir")
        )),
        Bolum("Gelişim", listOf(
            Madde("s4", "Yeni başlayanlar için eğitim ya da mentorluk var mı?", "Öğrenmeye açık olduğunu gösterir"),
            Madde("s5", "Bu pozisyonda başarılı olan kişileri ne ayırıyor?", "Başarının ölçüsünü merak ettiğini gösterir"),
            Madde("s6", "Ekipte kariyer ilerlemesi genelde nasıl oluyor?", "Uzun vadeli düşündüğünü gösterir")
        )),
        Bolum("Şirket ve süreç", listOf(
            Madde("s7", "Ekibin şu an üzerinde çalıştığı en heyecan verici proje ne?", "Şirketle gerçekten ilgilendiğini gösterir"),
            Madde("s8", "Ekibin önümüzdeki dönemdeki en büyük zorluğu ne?", "Sorun çözmeye istekli olduğunu gösterir"),
            Madde("s9", "Süreçte bundan sonraki adım ne, ne zaman dönüş bekleyebilirim?", "Görüşmeyi profesyonelce kapatır")
        ))
    )

    // İlk görüşmede sormaktan kaçınılması iyi olanlar
    val sormaktanKacin = listOf(
        "İnternette kolayca bulunabilecek bilgiler (şirket ne iş yapıyor gibi)",
        "İlk görüşmede ilk soru olarak maaş ve izin günleri",
        "\"Ne kadar sürede terfi alırım?\" gibi daha başlamadan ayrılmayı düşündüren sorular"
    )
}
