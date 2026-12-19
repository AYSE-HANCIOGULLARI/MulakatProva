package com.ayse.mulakatprova

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query

@Dao
interface HikayeDao {

    // Son düzenlenen en üstte
    @Query("SELECT * FROM Table_Hikaye ORDER BY guncellenme DESC")
    suspend fun tumHikayeler(): List<Hikaye>

    @Query("SELECT * FROM Table_Hikaye WHERE id = :id")
    suspend fun hikaye(id: Int): Hikaye?

    @Query("SELECT COUNT(*) FROM Table_Hikaye")
    suspend fun hikayeSayisi(): Int

    // Aynı id varsa günceller, yoksa yeni kayıt ekler
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun kaydet(hikaye: Hikaye)

    @Delete
    suspend fun sil(hikaye: Hikaye)
}
