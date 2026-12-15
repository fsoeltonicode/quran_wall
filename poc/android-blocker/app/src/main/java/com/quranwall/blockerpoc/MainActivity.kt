package com.quranwall.blockerpoc

import android.accessibilityservice.AccessibilityServiceInfo
import android.app.Activity
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Typeface
import android.os.Bundle
import android.os.SystemClock
import android.provider.Settings
import android.view.ViewGroup
import android.view.accessibility.AccessibilityManager
import android.widget.Button
import android.widget.CheckBox
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView

class MainActivity : Activity() {

    private lateinit var consentCheckBox: CheckBox
    private lateinit var openSettingsButton: Button
    private lateinit var statusText: TextView

    private val preferences by lazy {
        getSharedPreferences("gate0_consent", MODE_PRIVATE)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        buildScreen()
        refreshStatus()
    }

    override fun onResume() {
        super.onResume()
        if (::statusText.isInitialized) refreshStatus()
    }

    private fun buildScreen() {
        val scroll = ScrollView(this)
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(20), dp(24), dp(20), dp(28))
        }
        scroll.addView(
            root,
            ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            )
        )
        setContentView(scroll)

        addText(root, "Quran Wall — Gate 0 PoC", 24f, bold = true)
        addText(root, "Deteksi foreground terbatas • belum memblokir aplikasi", 16f, bold = true)
        addText(
            root,
            "Target uji tunggal: " + TargetPackagePolicy.TEST_PACKAGE,
            14f
        )

        addText(root, "Pemberitahuan dan persetujuan", 18f, bold = true)
        addText(
            root,
            "Layanan ini hanya mengamati event perubahan jendela " +
                "(TYPE_WINDOW_STATE_CHANGED) dari paket uji Chrome yang disebut di atas " +
                "dan hanya membaca nama paketnya. Layanan tidak membaca teks layar, " +
                "hierarki jendela, isi notifikasi, audio, keyboard, atau screenshot. " +
                "Layanan tidak melakukan klik/gesture, tidak menampilkan overlay, " +
                "tidak membuka aplikasi lain, dan tidak memblokir aplikasi."
        )
        addText(
            root,
            "Hasil uji hanya berupa penghitung lokal dan waktu monoton sejak boot. " +
                "Data tidak dikirim ke server. Anda dapat menolak, menutup aplikasi, " +
                "atau mematikan layanan kapan saja melalui Pengaturan Android. " +
                "PoC ini bukan blocker produksi dan disclosure ini bukan persetujuan " +
                "Google Play atau pengganti peninjauan kebijakan."
        )

        consentCheckBox = CheckBox(this).apply {
            text = "Saya memahami penjelasan di atas dan setuju mengaktifkan layanan uji ini."
        }
        openSettingsButton = Button(this).apply {
            text = "Buka Pengaturan Aksesibilitas"
            isEnabled = false
            setOnClickListener {
                if (!consentCheckBox.isChecked) return@setOnClickListener
                startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS))
            }
        }

        val acceptedForCurrentDisclosure =
            preferences.getBoolean(KEY_CONSENT_ACCEPTED, false) &&
                preferences.getString(KEY_CONSENT_VERSION, null) == DISCLOSURE_VERSION
        consentCheckBox.isChecked = acceptedForCurrentDisclosure
        openSettingsButton.isEnabled = acceptedForCurrentDisclosure

        consentCheckBox.setOnCheckedChangeListener { _, checked ->
            preferences.edit()
                .putBoolean(KEY_CONSENT_ACCEPTED, checked)
                .putString(KEY_CONSENT_VERSION, DISCLOSURE_VERSION)
                .putLong(
                    KEY_CONSENT_TIME_ELAPSED,
                    if (checked) SystemClock.elapsedRealtime() else 0L
                )
                .apply()
            openSettingsButton.isEnabled = checked
        }

        root.addView(consentCheckBox)
        root.addView(openSettingsButton)

        addText(root, "Status PoC", 18f, bold = true)
        statusText = TextView(this).apply {
            textSize = 15f
            setPadding(0, dp(8), 0, dp(8))
        }
        root.addView(statusText)

        root.addView(Button(this).apply {
            text = "Perbarui status"
            setOnClickListener { refreshStatus() }
        })

        root.addView(Button(this).apply {
            text = "Reset hasil pengamatan lokal"
            setOnClickListener {
                PocObservationStore.reset(this@MainActivity)
                refreshStatus()
            }
        })

        addText(
            root,
            "Cara uji: setujui disclosure, buka Pengaturan Aksesibilitas secara manual, " +
                "aktifkan layanan uji ini, lalu buka Chrome. Kembali ke aplikasi PoC dan " +
                "tekan Perbarui status. Tidak ada aplikasi yang akan ditutup atau dibatasi."
        )
    }

    private fun refreshStatus() {
        val serviceEnabled = isPoCServiceEnabled()
        val targetInstalled = isTargetInstalled()
        val count = PocObservationStore.matchCount(this)
        val lastElapsed = PocObservationStore.lastMatchElapsed(this)
        val lastMatchAge = if (lastElapsed > 0L) {
            ((SystemClock.elapsedRealtime() - lastElapsed).coerceAtLeast(0L) / 1000L)
        } else {
            null
        }

        val serviceState = if (serviceEnabled) "AKTIF" else "NONAKTIF"
        val targetState = if (targetInstalled) "TERPASANG" else "TIDAK DITEMUKAN"
        val lastState = lastMatchAge?.let { "$it detik lalu (sejak boot)" } ?: "Belum ada"

        statusText.text = buildString {
            append("Layanan: ").append(serviceState).append('\n')
            append("Chrome: ").append(targetState).append('\n')
            append("Event paket target tercatat: ").append(count).append('\n')
            append("Pengamatan terakhir: ").append(lastState).append('\n')
            append("Enforcement: TIDAK ADA — semua aplikasi tetap dapat digunakan.")
        }
        openSettingsButton.isEnabled = consentCheckBox.isChecked
    }

    private fun isPoCServiceEnabled(): Boolean {
        val manager = getSystemService(ACCESSIBILITY_SERVICE) as AccessibilityManager
        val expected = TargetForegroundAccessibilityService::class.java.name
        return manager.getEnabledAccessibilityServiceList(
            AccessibilityServiceInfo.FEEDBACK_ALL_MASK
        ).any { serviceInfo ->
            val resolvedService = serviceInfo.resolveInfo?.serviceInfo
            resolvedService != null &&
                resolvedService.packageName == packageName &&
                resolvedService.name == expected
        }
    }

    @Suppress("DEPRECATION")
    private fun isTargetInstalled(): Boolean {
        return try {
            packageManager.getPackageInfo(TargetPackagePolicy.TEST_PACKAGE, 0)
            true
        } catch (_: PackageManager.NameNotFoundException) {
            false
        }
    }

    private fun addText(
        parent: LinearLayout,
        value: String,
        size: Float = 15f,
        bold: Boolean = false
    ) {
        val view = TextView(this).apply {
            text = value
            textSize = size
            if (bold) setTypeface(typeface, Typeface.BOLD)
            setPadding(0, dp(6), 0, dp(10))
        }
        parent.addView(view)
    }

    private fun dp(value: Int): Int {
        return (value * resources.displayMetrics.density).toInt()
    }

    companion object {
        private const val DISCLOSURE_VERSION = "gate0-detection-only-v1"
        private const val KEY_CONSENT_ACCEPTED = "consent_accepted"
        private const val KEY_CONSENT_VERSION = "consent_version"
        private const val KEY_CONSENT_TIME_ELAPSED = "consent_time_elapsed"
    }
}
