package com.ayse.mulakatprova

import androidx.room.*

@Dao
interface SoruDao {

    // CREATE - Soru bankasını ilk açılışta tek seferde ekler
    @Insert
    suspend fun sorulariEkle(sorular: List<Soru>)

    // READ - Veri tabanında kaç soru olduğunu verir (boşsa banka yüklenir)
    // Soru bankası değişince eski sorular silinir
    @Query("DELETE FROM Table_Soru")
    suspend fun tumSorulariSil()

    @Query("SELECT COUNT(*) FROM Table_Soru")
    suspend fun soruSayisi(): Int

    // READ - Bir konunun kartları, sırasıyla
    @Query("SELECT * FROM Table_Soru WHERE alan = :alan AND konu = :konu ORDER BY sira")
    suspend fun konuSorulari(alan: String, konu: String): List<Soru>

    // READ - Seçilen alanın teknik kartları ve herkesin karşılaştığı ortak kartlar
    @Query("SELECT * FROM Table_Soru")
    suspend fun tumSorular(): List<Soru>

    @Query("SELECT * FROM Table_Soru WHERE alan = :alan OR alan = 'Ortak'")
    suspend fun alanSorulari(alan: String): List<Soru>

    // READ - Bugün tekrar zamanı gelen kartlar (aralıklı tekrar):
    // "Bilmiyorum" (3) dün ya da önce işaretlendiyse, "Emin değilim" (2) en az 3 gün önce,
    // "Biliyorum" (1) en az 7 gün önce işaretlendiyse bugün yeniden sorulur.
    // bugun = bugünün 00.00'ı (milisaniye); 172800000 = 2 gün, 518400000 = 6 gün
    @Query(
        "SELECT * FROM Table_Soru WHERE (alan = :alan OR alan = 'Ortak') AND (" +
                "(durum = 3 AND guncellenme < :bugun) OR " +
                "(durum = 2 AND guncellenme < :bugun - 172800000) OR " +
                "(durum = 1 AND guncellenme < :bugun - 518400000)) ORDER BY durum DESC, guncellenme"
    )
    suspend fun tekrarSorulari(alan: String, bugun: Long): List<Soru>

    // UPDATE - Sunum öncesi: tüm kartları "görülmedi" yapar (favoriler kalır)
    @Query("UPDATE Table_Soru SET durum = 0, guncellenme = 0")
    suspend fun ilerlemeyiSifirla()

    // READ - Yıldızlanan kartlar
    @Query("SELECT * FROM Table_Soru WHERE (alan = :alan OR alan = 'Ortak') AND favori = 1 ORDER BY konu, sira")
    suspend fun favoriSorulari(alan: String): List<Soru>

    // READ - Belirli bir andan sonra işaretlenen kart sayısı (bugünün hedefi için)
    @Query("SELECT COUNT(*) FROM Table_Soru WHERE (alan = :alan OR alan = 'Ortak') AND guncellenme >= :baslangic")
    suspend fun sonradanCalisilan(alan: String, baslangic: Long): Int

    // UPDATE - Kartın durumunu kaydeder
    @Update
    suspend fun soruGuncelle(soru: Soru)
}
