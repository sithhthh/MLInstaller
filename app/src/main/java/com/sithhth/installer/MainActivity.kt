package com.sithhth.installer

import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.provider.DocumentsContract
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.view.Gravity
import android.view.ViewGroup
import android.widget.FrameLayout
import android.widget.LinearLayout
import android.widget.ProgressBar
import android.widget.TextView
import androidx.documentfile.provider.DocumentFile
import java.util.zip.ZipInputStream

class MainActivity : Activity() {
    private lateinit var btn: TextView
    private lateinit var status: TextView
    private lateinit var progress: ProgressBar
    private var busy = false

    private val prefs by lazy { getSharedPreferences("p", MODE_PRIVATE) }

    private fun dp(v: Int) = (v * resources.displayMetrics.density).toInt()

    private fun grad(c1: Int, c2: Int, r: Float = 0f, oval: Boolean = false,
                     orient: GradientDrawable.Orientation = GradientDrawable.Orientation.TL_BR) =
        GradientDrawable(orient, intArrayOf(c1, c2)).apply {
            if (oval) shape = GradientDrawable.OVAL else cornerRadius = r
        }

    override fun onCreate(b: Bundle?) {
        super.onCreate(b)
        window.statusBarColor = Color.parseColor("#0B1026")
        window.navigationBarColor = Color.parseColor("#1A0B3B")

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER_HORIZONTAL
            setPadding(dp(24), dp(64), dp(24), dp(24))
            background = grad(Color.parseColor("#0B1026"), Color.parseColor("#2A0F4F"),
                orient = GradientDrawable.Orientation.TOP_BOTTOM)
        }

        root.addView(TextView(this).apply {
            text = "DRONE VIEW"
            textSize = 30f
            setTextColor(Color.WHITE)
            typeface = Typeface.create("sans-serif-black", Typeface.NORMAL)
            letterSpacing = 0.12f
            gravity = Gravity.CENTER
        })
        root.addView(TextView(this).apply {
            text = "Camera 1.5x  •  Mobile Legends"
            textSize = 14f
            setTextColor(Color.parseColor("#9FA8DA"))
            gravity = Gravity.CENTER
            setPadding(0, dp(6), 0, dp(48))
        })

        // ប៊ូតុងមូលធំ មានរង្វង់ពន្លឺ
        val glow = FrameLayout(this).apply {
            background = GradientDrawable().apply {
                shape = GradientDrawable.OVAL
                setColor(Color.TRANSPARENT)
                setStroke(dp(3), Color.parseColor("#4400E5FF"))
            }
        }
        btn = TextView(this).apply {
            text = "🚁\nចុចដើម្បីចាប់ផ្តើម"
            textSize = 17f
            setTextColor(Color.WHITE)
            typeface = Typeface.DEFAULT_BOLD
            gravity = Gravity.CENTER
            background = grad(Color.parseColor("#00E5FF"), Color.parseColor("#7C4DFF"), oval = true)
            elevation = dp(12).toFloat()
            setOnClickListener { onTap() }
        }
        glow.addView(btn, FrameLayout.LayoutParams(dp(190), dp(190), Gravity.CENTER))
        root.addView(glow, LinearLayout.LayoutParams(dp(230), dp(230)))

        progress = ProgressBar(this, null, android.R.attr.progressBarStyleHorizontal).apply {
            isIndeterminate = true
            visibility = android.view.View.INVISIBLE
        }
        root.addView(progress, LinearLayout.LayoutParams(dp(230), dp(8)).apply { topMargin = dp(28) })

        // កាតបង្ហាញស្ថានភាព
        status = TextView(this).apply {
            textSize = 15f
            setTextColor(Color.parseColor("#E8EAF6"))
            gravity = Gravity.CENTER
            setPadding(dp(20), dp(18), dp(20), dp(18))
            background = GradientDrawable().apply {
                cornerRadius = dp(18).toFloat()
                setColor(Color.parseColor("#22FFFFFF"))
                setStroke(dp(1), Color.parseColor("#33FFFFFF"))
            }
            text = "ត្រៀមខ្លួនរួចរាល់"
        }
        root.addView(status, LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT
        ).apply { topMargin = dp(24) })

        setContentView(root)
    }

    private fun setBtn(label: String, c1: String, c2: String, enabled: Boolean) = runOnUiThread {
        btn.text = label
        btn.background = grad(Color.parseColor(c1), Color.parseColor(c2), oval = true)
        btn.isEnabled = enabled
        btn.alpha = if (enabled) 1f else 0.6f
    }

    private fun savedDir(): Uri? {
        val s = prefs.getString("dir", null) ?: return null
        val u = Uri.parse(s)
        val ok = contentResolver.persistedUriPermissions.any { it.uri == u && it.isWritePermission }
        return if (ok) u else null
    }

    private fun onTap() {
        if (busy) return
        val u = savedDir()
        if (u != null) startInstall(u) else pickFolder()
    }

    private fun pickFolder() {
        say("📂 សូមជ្រើសថត Android/data រួចចុច «ប្រើថតនេះ»")
        val i = Intent(Intent.ACTION_OPEN_DOCUMENT_TREE).addFlags(
            Intent.FLAG_GRANT_READ_URI_PERMISSION or
            Intent.FLAG_GRANT_WRITE_URI_PERMISSION or
            Intent.FLAG_GRANT_PERSISTABLE_URI_PERMISSION or
            Intent.FLAG_GRANT_PREFIX_URI_PERMISSION
        )
        if (android.os.Build.VERSION.SDK_INT >= 26) {
            i.putExtra(
                DocumentsContract.EXTRA_INITIAL_URI,
                Uri.parse("content://com.android.externalstorage.documents/document/primary%3AAndroid%2Fdata")
            )
        }
        startActivityForResult(i, 2)
    }

    @Deprecated("Deprecated in Java")
    override fun onActivityResult(r: Int, c: Int, d: Intent?) {
        super.onActivityResult(r, c, d)
        val uri = d?.data
        if (r != 2 || c != RESULT_OK || uri == null) return
        try {
            contentResolver.takePersistableUriPermission(
                uri,
                Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_GRANT_WRITE_URI_PERMISSION
            )
        } catch (_: Exception) {}
        prefs.edit().putString("dir", uri.toString()).apply()
        startInstall(uri)   // ដំណើរការភ្លាមក្រោយផ្តល់សិទ្ធិ
    }

    private fun say(s: String) = runOnUiThread { status.text = s }

    private fun startInstall(dir: Uri) {
        busy = true
        setBtn("⏳\nកំពុងដំឡើង...", "#546E7A", "#37474F", false)
        runOnUiThread { progress.visibility = android.view.View.VISIBLE }
        Thread { install(dir) }.start()
    }

    private fun install(dir: Uri) {
        try {
            val root = DocumentFile.fromTreeUri(this, dir) ?: throw Exception("បើកថតមិនបាន")
            var count = 0
            ZipInputStream(assets.open("camera_1_5x.zip")).use { z ->
                var e = z.nextEntry
                while (e != null) {
                    val parts = e.name.split("/").filter { it.isNotEmpty() && it != ".." && it != "." }
                    var cur: DocumentFile = root
                    for ((i, p) in parts.withIndex()) {
                        val last = i == parts.size - 1
                        if (last && !e.isDirectory) {
                            cur.findFile(p)?.delete()
                            val f = cur.createFile("application/octet-stream", p)
                                ?: throw Exception("បង្កើតឯកសារមិនបាន: $p")
                            contentResolver.openOutputStream(f.uri)!!.use { out -> z.copyTo(out) }
                            count++
                            say("កំពុងចម្លង  #$count\n$p")
                        } else {
                            cur = cur.findFile(p) ?: cur.createDirectory(p)
                                ?: throw Exception("បង្កើតថតមិនបាន: $p")
                        }
                    }
                    e = z.nextEntry
                }
            }
            say("✅ ដំឡើងរួចរាល់ ($count ឯកសារ)\nបើក Mobile Legends ដើម្បីសាកល្បង")
            setBtn("✔\nរួចរាល់", "#00E676", "#00B0FF", true)
        } catch (ex: Exception) {
            prefs.edit().remove("dir").apply()
            say("❌ កំហុស\n${ex.message}")
            setBtn("🔁\nព្យាយាមម្តងទៀត", "#FF5252", "#FF9100", true)
        } finally {
            busy = false
            runOnUiThread { progress.visibility = android.view.View.INVISIBLE }
        }
    }
}
