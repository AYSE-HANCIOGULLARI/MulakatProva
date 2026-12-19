package com.ayse.mulakatprova

import androidx.room.Entity
import androidx.room.PrimaryKey

// STAR hikâyesi: davranışsal sorularda anlatılacak kendi deneyimin.
// Durum (Situation), Görev (Task), Eylem (Action), Sonuç (Result)
@Entity(tableName = "Table_Hikaye")
data class Hikaye(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val baslik: String,
    val durum: String,
    val gorev: String,
    val eylem: String,
    val sonuc: String,
    val guncellenme: Long
)
