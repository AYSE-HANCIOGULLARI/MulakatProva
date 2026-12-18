package com.ayse.mulakatprova

import androidx.room.Entity
import androidx.room.PrimaryKey

// Bir provanın özeti. Kamera ölçümü yapılamadıysa oranlar -1 olur.
@Entity(tableName = "Table_ProvaSonucu")
data class ProvaSonucu(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val tarih: Long,
    val alan: String,
    val soruSayisi: Int,
    val toplamSure: Int,        // saniye
    val kelimeSayisi: Int,
    val dakikadaKelime: Int,
    val dolguSayisi: Int,       // "şey, yani, ııı" gibi kelimeler
    val kameraOrani: Int,       // yüzde: başın kameraya dönük olduğu süre
    val gulumsemeOrani: Int,    // yüzde
    val hareketOrani: Int,      // yüzde: başın hızlı hareket ettiği kareler
    val puan: Int,              // 0-100
    val gucluYonler: String,    // satırlarla ayrılmış
    val gelistirilecekler: String
)

// Provadaki tek bir sorunun cevabı
@Entity(tableName = "Table_ProvaCevap")
data class ProvaCevap(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val provaId: Int,
    val sira: Int,
    val kategori: String,
    val soru: String,
    val cevap: String,          // ses tanımanın yazıya döktüğü metin
    val sure: Int,              // saniye
    val kelimeSayisi: Int,
    val dolguSayisi: Int,
    val yorum: String           // MulakatAi'nin bu cevap için önerisi
)
