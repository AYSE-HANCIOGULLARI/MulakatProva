package com.ayse.mulakatprova

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query

@Dao
interface ProvaDao {

    // Eklenen provanın id'sini döndürür; cevaplar bu id ile kaydedilir.
    @Insert
    suspend fun provaEkle(prova: ProvaSonucu): Long

    @Insert
    suspend fun cevaplariEkle(cevaplar: List<ProvaCevap>)

    // En yeni prova en üstte
    @Query("SELECT * FROM Table_ProvaSonucu ORDER BY tarih DESC")
    suspend fun tumProvalar(): List<ProvaSonucu>

    @Query("SELECT * FROM Table_ProvaSonucu WHERE id = :id")
    suspend fun prova(id: Int): ProvaSonucu?

    // Verilen tarihten önceki, puanı olan son prova (karşılaştırma için)
    @Query("SELECT * FROM Table_ProvaSonucu WHERE tarih < :tarih AND puan >= 0 ORDER BY tarih DESC LIMIT 1")
    suspend fun oncekiProva(tarih: Long): ProvaSonucu?

    @Query("SELECT * FROM Table_ProvaCevap WHERE provaId = :provaId ORDER BY sira")
    suspend fun cevaplar(provaId: Int): List<ProvaCevap>

    // Tek bir provayı cevaplarıyla birlikte siler
    @Query("DELETE FROM Table_ProvaSonucu WHERE id = :id")
    suspend fun provaSil(id: Int)

    @Query("DELETE FROM Table_ProvaCevap WHERE provaId = :provaId")
    suspend fun cevaplariSil(provaId: Int)

    // Bütün provaları siler (sıfırlama)
    @Query("DELETE FROM Table_ProvaSonucu")
    suspend fun tumProvalariSil()

    @Query("DELETE FROM Table_ProvaCevap")
    suspend fun tumCevaplariSil()
}
