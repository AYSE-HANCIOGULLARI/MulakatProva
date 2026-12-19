package com.ayse.mulakatprova

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import com.google.android.material.navigation.NavigationBarView
import kotlinx.coroutines.launch

class MainActivity : AppCompatActivity() {

    private lateinit var menu: NavigationBarView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Alan henüz seçilmediyse önce kurulum ekranlarına git
        if (Tercihler.alan(this) == null) {
            startActivity(Intent(this, AlanSecActivity::class.java))
            finish()
            return
        }

        setContentView(R.layout.activity_main)
        kenarlariAyarla(findViewById(R.id.main))
        Hatirlatici.kur(this)     // mülakat hatırlatmaları güncel kalsın

        // Telefonda alt menü (BottomNavigationView), tablette yan şerit (NavigationRailView).
        // İkisi de NavigationBarView olduğu için aynı kodla yönetilir.
        menu = findViewById(R.id.altMenu)
        menu.setOnItemSelectedListener { item ->
            val fragment: Fragment = when (item.itemId) {
                R.id.menu_kartlar -> KartlarFragment()
                R.id.menu_prova -> ProvaFragment()
                R.id.menu_ajanda -> AjandaFragment()
                R.id.menu_ilerleme -> IlerlemeFragment()
                else -> BugunFragment()
            }
            goster(fragment)
            true
        }

        // Soru bankası yüklendikten sonra ilk ekranı göster
        lifecycleScope.launch {
            MulakatDatabase.bankayiYukle(this@MainActivity)
            if (savedInstanceState == null) {
                goster(BugunFragment())
            }
        }
    }

    private fun goster(fragment: Fragment) {
        supportFragmentManager.beginTransaction()
            .replace(R.id.fragmentAlani, fragment)
            .commit()
    }

    // Fragment'lardaki düğmeler başka bir sekmeye geçmek için kullanır
    fun sekmeyeGit(menuId: Int) {
        menu.selectedItemId = menuId
    }
}
