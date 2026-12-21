package com.ayse.mulakatprova

import android.app.Activity
import android.content.res.ColorStateList
import android.graphics.Typeface
import android.text.Editable
import android.text.InputType
import android.text.TextWatcher
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.EditText
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import androidx.core.content.ContextCompat
import com.google.android.material.button.MaterialButton
import com.google.android.material.chip.Chip
import com.google.android.material.chip.ChipGroup
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.android.material.textfield.TextInputEditText
import com.google.android.material.textfield.TextInputLayout

// CV ekranlarında tekrar tekrar kullanılan görünüm parçaları. Sihirbazın her adımı bu parçalarla kodda kurulur;
// böylece 6 adım için ayrı ayrı uzun XML dosyaları yazmak gerekmedi.
object CvArayuz {

    private fun Activity.renk(id: Int) = ContextCompat.getColor(this, id)

    private fun LinearLayout.ekle(v: View, ustBosluk: Int = 0) {
        val p = LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT)
        p.topMargin = context.dp(ustBosluk)
        addView(v, p)
    }

    fun baslik(a: Activity, kap: LinearLayout, yazi: String, aciklama: String? = null) {
        kap.ekle(TextView(a).apply {
            text = yazi; textSize = 28f; setTypeface(typeface, Typeface.BOLD); setTextColor(a.renk(R.color.patlican))
        })
        if (aciklama != null) kap.ekle(TextView(a).apply {
            text = aciklama; textSize = 15f; setTextColor(a.renk(R.color.gri)); setLineSpacing(0f, 1.2f)
        }, 6)
    }

    // Yeşil "Bu sayfadakiler telefonunda kalır" gibi kısa bilgi şeridi
    fun serit(a: Activity, kap: LinearLayout, yazi: String) {
        kap.ekle(TextView(a).apply {
            text = yazi; textSize = 13f; setTypeface(typeface, Typeface.BOLD)
            setTextColor(a.renk(R.color.lime_koyu)); setBackgroundResource(R.drawable.bg_yuvarlak)
            backgroundTintList = ColorStateList.valueOf(a.renk(R.color.lime_acik))
            setPadding(a.dp(14), a.dp(10), a.dp(14), a.dp(10))
        }, 14)
    }

    fun altBaslik(a: Activity, kap: LinearLayout, yazi: String, not: String? = null) {
        kap.ekle(TextView(a).apply {
            text = yazi; textSize = 15f; setTypeface(typeface, Typeface.BOLD); setTextColor(a.renk(R.color.patlican))
        }, 22)
        if (not != null) kap.ekle(TextView(a).apply { text = not; textSize = 13f; setTextColor(a.renk(R.color.gri)) }, 2)
    }

    fun not(a: Activity, kap: LinearLayout, yazi: String) {
        kap.ekle(TextView(a).apply {
            text = yazi; textSize = 13f; setTextColor(a.renk(R.color.gri)); setLineSpacing(0f, 1.2f)
        }, 12)
    }

    // Etiketli yazı alanı; her değişiklik hemen veriye yazılır
    fun alan(
        a: Activity, kap: LinearLayout, etiket: String, deger: String, ipucu: String = "",
        tur: Int = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_FLAG_CAP_SENTENCES, satir: Int = 1,
        degisti: (String) -> Unit
    ): EditText {
        val kutu = TextInputLayout(a).apply {
            boxBackgroundMode = TextInputLayout.BOX_BACKGROUND_OUTLINE
            hint = etiket
            if (ipucu.isNotEmpty()) helperText = ipucu
            setBoxCornerRadii(a.dp(14).toFloat(), a.dp(14).toFloat(), a.dp(14).toFloat(), a.dp(14).toFloat())
            boxStrokeColor = a.renk(R.color.erik)
            hintTextColor = ColorStateList.valueOf(a.renk(R.color.erik))
        }
        val yazi = TextInputEditText(kutu.context).apply {
            setText(deger)
            inputType = tur or (if (satir > 1) InputType.TYPE_TEXT_FLAG_MULTI_LINE else 0)
            if (satir > 1) { minLines = satir; gravity = Gravity.TOP } else maxLines = 1
            addTextChangedListener(object : TextWatcher {
                override fun beforeTextChanged(s: CharSequence?, b: Int, c: Int, d: Int) {}
                override fun onTextChanged(s: CharSequence?, b: Int, c: Int, d: Int) {}
                override fun afterTextChanged(s: Editable?) = degisti(s.toString())
            })
        }
        kutu.addView(yazi)
        kap.ekle(kutu, 12)
        return yazi
    }

    // Seçilebilir hap düğmeler. tekli = true ise radyo düğmesi gibi tek seçim yapılır.
    fun haplar(a: Activity, kap: LinearLayout, secenekler: List<String>, secili: Collection<String>, tekli: Boolean,
               degisti: (String, Boolean) -> Unit): ChipGroup {
        val grup = ChipGroup(a).apply { isSingleSelection = tekli; isSelectionRequired = tekli; chipSpacingHorizontal = a.dp(8) }
        secenekler.forEach { s ->
            grup.addView(Chip(a).apply {
                text = s; isCheckable = true; isChecked = s in secili; isCheckedIconVisible = false
                textSize = 14f
                chipBackgroundColor = ColorStateList(arrayOf(intArrayOf(android.R.attr.state_checked), intArrayOf()),
                    intArrayOf(a.renk(R.color.erik), a.renk(R.color.beyaz)))
                setTextColor(ColorStateList(arrayOf(intArrayOf(android.R.attr.state_checked), intArrayOf()),
                    intArrayOf(a.renk(R.color.limon), a.renk(R.color.patlican))))
                chipStrokeColor = ColorStateList.valueOf(a.renk(R.color.cizgi)); chipStrokeWidth = a.dp(1).toFloat()
                setOnCheckedChangeListener { _, secildi -> degisti(s, secildi) }
            })
        }
        kap.ekle(grup, 8)
        return grup
    }

    // Beyaz kart içinde alt alta satırlar (ikon, başlık, alt yazı, sağda ok/tik/uyarı)
    fun kart(a: Activity, kap: LinearLayout, ustBosluk: Int = 14): LinearLayout {
        val k = LinearLayout(a).apply {
            orientation = LinearLayout.VERTICAL; setBackgroundResource(R.drawable.bg_kart)
            setPadding(a.dp(16), a.dp(6), a.dp(16), a.dp(6))
        }
        kap.ekle(k, ustBosluk)
        return k
    }

    fun satir(a: Activity, kart: LinearLayout, ikon: Int, baslik: String, alt: String?, sagIkon: Int? = R.drawable.ic_ileri,
              sagRenk: Int = R.color.gri, ikonRenk: Int = R.color.erik, tikla: (() -> Unit)?) {
        if (kart.childCount > 0) kart.addView(View(a).apply { setBackgroundColor(a.renk(R.color.cizgi)) },
            LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, a.dp(1)).apply { marginStart = a.dp(58) })
        val s = LinearLayout(a).apply {
            orientation = LinearLayout.HORIZONTAL; gravity = Gravity.CENTER_VERTICAL
            setPadding(0, a.dp(12), 0, a.dp(12))
            if (tikla != null) { setOnClickListener { tikla() }; isClickable = true
                val tv = android.util.TypedValue(); a.theme.resolveAttribute(android.R.attr.selectableItemBackground, tv, true)
                foreground = ContextCompat.getDrawable(a, tv.resourceId) }
        }
        s.addView(ImageView(a).apply {
            setImageResource(ikon); setBackgroundResource(R.drawable.bg_ikon_kare)
            setPadding(a.dp(10), a.dp(10), a.dp(10), a.dp(10))
            imageTintList = ColorStateList.valueOf(a.renk(ikonRenk))
        }, LinearLayout.LayoutParams(a.dp(44), a.dp(44)))
        val metin = LinearLayout(a).apply { orientation = LinearLayout.VERTICAL; setPadding(a.dp(14), 0, a.dp(8), 0) }
        metin.addView(TextView(a).apply {
            text = baslik; textSize = 16f; setTypeface(typeface, Typeface.BOLD); setTextColor(a.renk(R.color.patlican))
        })
        if (!alt.isNullOrBlank()) metin.addView(TextView(a).apply {
            text = alt; textSize = 14f; setTextColor(a.renk(R.color.gri)); setLineSpacing(0f, 1.15f)
        })
        s.addView(metin, LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f))
        if (sagIkon != null) s.addView(ImageView(a).apply {
            setImageResource(sagIkon); imageTintList = ColorStateList.valueOf(a.renk(sagRenk))
        }, LinearLayout.LayoutParams(a.dp(22), a.dp(22)))
        kart.addView(s)
    }

    fun ekleDugmesi(a: Activity, kap: LinearLayout, yazi: String, tikla: () -> Unit) {
        kap.ekle(MaterialButton(a, null, com.google.android.material.R.attr.materialButtonStyle).apply {
            text = yazi; setIconResource(R.drawable.ic_arti); iconTint = ColorStateList.valueOf(a.renk(R.color.erik))
            setTextColor(a.renk(R.color.erik)); backgroundTintList = ColorStateList.valueOf(a.renk(R.color.lime_acik))
            cornerRadius = a.dp(18); minHeight = a.dp(56); setOnClickListener { tikla() }
        }, 14)
    }

    // Kayıt ekleme/düzenleme penceresi: alanlar (etiket, değer, satır sayısı) listesi
    fun formPenceresi(a: Activity, baslik: String, alanlar: List<Triple<String, String, Int>>, silinebilir: Boolean,
                      kaydet: (List<String>) -> Unit, sil: () -> Unit) {
        val govde = LinearLayout(a).apply { orientation = LinearLayout.VERTICAL; setPadding(a.dp(20), a.dp(4), a.dp(20), 0) }
        val yazilar = alanlar.map { (etiket, deger, satir) -> alan(a, govde, etiket, deger, satir = satir) {} }
        val p = MaterialAlertDialogBuilder(a).setTitle(baslik).setView(android.widget.ScrollView(a).apply { addView(govde) })
            .setNegativeButton("Vazgeç", null)
            .setPositiveButton("Kaydet") { _, _ -> kaydet(yazilar.map { it.text.toString().trim() }) }
        if (silinebilir) p.setNeutralButton("Sil") { _, _ -> sil() }
        p.show()
    }
}
