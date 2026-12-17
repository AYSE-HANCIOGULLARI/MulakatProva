package com.ayse.mulakatprova

import androidx.room.*

@Dao
interface SoruDao {

    // CREATE - Soru bankasını ilk açılışta tek seferde ekler
    @Insert
    suspend fun sorulariEkle(sorular: List<Soru>)

    // READ - Veri tabanında kaç soru olduğunu verir (boşsa banka yüklenir)
    @Query("SELECT COUNT(*) FROM Table_Soru")
    suspend fun soruSayisi(): Int

    // READ - Bir konunun kartları, sırasıyla
    @Query("SELECT * FROM Table_Soru WHERE alan = :alan AND konu = :konu ORDER BY sira")
    suspend fun konuSorulari(alan: String, konu: String): List<Soru>

    // READ - Seçilen alanın teknik kartları ve herkesin karşılaştığı ortak kartlar
    @Query("SELECT * FROM Table_Soru WHERE alan = :alan OR alan = 'Ortak'")
    suspend fun alanSorulari(alan: String): List<Soru>

    // READ - Tekrar edilecek kartlar: "emin değilim" ve "bilmiyorum" denenler
    @Query("SELECT * FROM Table_Soru WHERE (alan = :alan OR alan = 'Ortak') AND durum IN (2, 3) ORDER BY guncellenme")
    suspend fun tekrarSorulari(alan: String): List<Soru>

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
