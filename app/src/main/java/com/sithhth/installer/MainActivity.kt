package com.sithhth.installer

import android.Manifest
import android.app.Activity
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.os.Environment
import android.provider.Settings
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.FrameLayout
import android.widget.LinearLayout
import android.widget.ProgressBar
import android.widget.TextView
import rikka.shizuku.Shizuku
import java.io.File
import java.io.IOException

class MainActivity : Activity() {

    companion object {
        const val SRC = "com.mobile.legends"
        const val DATA = "/storage/emulated/0/Android/data"
        const val REQ_SHIZUKU = 100
        const val REQ_STORAGE = 1
    }

    private lateinit var btn: TextView
    private lateinit var status: TextView
    private lateinit var progress: ProgressBar
    private var busy = false

    private var count = 0
    private val report = StringBuilder()
    private val expected = mutableListOf<Pair<String, Long>>()
    private lateinit var base: File

    private val shizukuListener =
        Shizuku.OnRequestPermissionResultListener { code, result ->
            if (code == REQ_SHIZUKU) {
                if (result == PackageManager.PERMISSION_GRANTED) startInstall()
                else say("❌ មិនបានអនុញ្ញាត Shizuku")
            }
        }

    // ---------------- UI ----------------

    private fun dp(v: Int) = (v * resources.displayMetrics.density).toInt()

    private fun grad(
        c1: Int, c2: Int, r: Float = 0f, oval: Boolean = false,
        orient: GradientDrawable.Orientation = GradientDrawable.Orientation.TL_BR
    ) = GradientDrawable(orient, intArrayOf(c1, c2)).apply {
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
            background = grad(
                Color.parseColor("#0B1026"), Color.parseColor("#2A0F4F"),
                orient = GradientDrawable.Orientation.TOP_BOTTOM
            )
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
            visibility = View.INVISIBLE
        }
        root.addView(progress, LinearLayout.LayoutParams(dp(230), dp(8)).apply { topMargin = dp(28) })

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
        root.addView(
            status,
            LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT
            ).apply { topMargin = dp(24) }
        )

        setContentView(root)
        try { Shizuku.addRequestPermissionResultListener(shizukuListener) } catch (_: Throwable) {}
    }

    override fun onDestroy() {
        try { Shizuku.removeRequestPermissionResultListener(shizukuListener) } catch (_: Throwable) {}
        super.onDestroy()
    }

    private fun say(s: String) = runOnUiThread { status.text = s }

    private fun setBtn(label: String, c1: String, c2: String, enabled: Boolean) = runOnUiThread {
        btn.text = label
        btn.background = grad(Color.parseColor(c1), Color.parseColor(c2), oval = true)
        btn.isEnabled = enabled
        btn.alpha = if (enabled) 1f else 0.6f
    }

    // ---------------- permissions / flow ----------------

    private fun shizukuAlive(): Boolean =
        try { Shizuku.pingBinder() } catch (_: Throwable) { false }

    private fun shizukuGranted(): Boolean =
        try { Shizuku.checkSelfPermission() == PackageManager.PERMISSION_GRANTED } catch (_: Throwable) { false }

    private fun onTap() {
        if (busy) return

        // វិធី Shizuku: ដំណើរការលើ Android 11+ រួមទាំង Android 13/14
        if (shizukuAlive()) {
            if (shizukuGranted()) startInstall()
            else {
                say("🔑 សូមអនុញ្ញាត Shizuku ឲ្យកម្មវិធីនេះ")
                try { Shizuku.requestPermission(REQ_SHIZUKU) } catch (ex: Throwable) {
                    say("❌ ស្នើសុំសិទ្ធិ Shizuku មិនបាន: ${ex.message}")
                }
            }
            return
        }

        // វិធីផ្ទាល់: ត្រូវការសិទ្ធិចូលប្រើឯកសារទាំងអស់
        if (Build.VERSION.SDK_INT >= 30) {
            if (!Environment.isExternalStorageManager()) {
                say("📂 សូមបើក «Allow access to all files» រួចត្រឡប់មកវិញ ហើយចុចម្តងទៀត")
                try {
                    startActivity(
                        Intent(
                            Settings.ACTION_MANAGE_APP_ALL_FILES_ACCESS_PERMISSION,
                            Uri.parse("package:$packageName")
                        )
                    )
                } catch (_: Exception) {
                    startActivity(Intent(Settings.ACTION_MANAGE_ALL_FILES_ACCESS_PERMISSION))
                }
                return
            }
        } else if (checkSelfPermission(Manifest.permission.WRITE_EXTERNAL_STORAGE)
            != PackageManager.PERMISSION_GRANTED
        ) {
            requestPermissions(arrayOf(Manifest.permission.WRITE_EXTERNAL_STORAGE), REQ_STORAGE)
            return
        }
        startInstall()
    }

    override fun onRequestPermissionsResult(rc: Int, p: Array<String>, r: IntArray) {
        super.onRequestPermissionsResult(rc, p, r)
        if (rc == REQ_STORAGE) {
            if (r.isNotEmpty() && r[0] == PackageManager.PERMISSION_GRANTED) startInstall()
            else say("❌ មិនបានអនុញ្ញាតចូលប្រើឯកសារ")
        }
    }

    private fun startInstall() {
        if (busy) return
        busy = true
        setBtn("⏳\nកំពុងដំឡើង...", "#546E7A", "#37474F", false)
        runOnUiThread { progress.visibility = View.VISIBLE }
        Thread { install() }.start()
    }

    // ---------------- install ----------------

    private fun install() {
        var stage: File? = null
        try {
            count = 0
            report.clear()
            expected.clear()
            if (assets.list(SRC).isNullOrEmpty()) throw IOException("រកមិនឃើញថត $SRC ក្នុងកម្មវិធី")

            val useShizuku = shizukuAlive() && shizukuGranted()

            if (useShizuku) {
                val ext = getExternalFilesDir(null) ?: throw IOException("គ្មានទីផ្ទុកបណ្តោះអាសន្ន")
                stage = File(ext, "stage")
                stage.deleteRecursively()
                base = stage
                extract(SRC, File(stage, SRC))

                say("កំពុងចម្លងចូល Android/data តាម Shizuku...")
                val src = File(stage, SRC).absolutePath
                val dst = "$DATA/$SRC"
                val (code, out) = sh("mkdir -p '$dst' && cp -rf '$src/.' '$dst/'")
                if (code != 0) throw IOException("Shizuku: $out")

                // ផ្ទៀងផ្ទាត់ទំហំឯកសារក្នុងថតគោលដៅ
                val (_, listing) = sh("find '$dst' -type f -exec stat -c '%s %n' {} +")
                val sizes = HashMap<String, Long>()
                for (line in listing.lines()) {
                    val sp = line.indexOf(' ')
                    if (sp > 0) line.substring(0, sp).toLongOrNull()?.let { sizes[line.substring(sp + 1)] = it }
                }
                for ((rel, size) in expected) {
                    val got = sizes["$DATA/$rel"] ?: throw IOException("រកមិនឃើញ: $rel")
                    if (got != size) throw IOException("ទំហំមិនត្រូវ: $rel ($got ≠ $size)")
                }
            } else {
                base = File(DATA)
                extract(SRC, File(DATA, SRC))
            }

            say("✅ ដំឡើងរួចរាល់ ($count ឯកសារ)\n$report\nបិទហ្គេមឲ្យអស់ រួចបើកឡើងវិញ")
            setBtn("✔\nរួចរាល់", "#00E676", "#00B0FF", true)
        } catch (ex: Throwable) {
            val hint = if (!shizukuAlive())
                "\n\nAndroid 11+ មិនអនុញ្ញាតចូល Android/data ដោយផ្ទាល់ទេ។ សូមដំឡើង និងបើក Shizuku ជាមុន រួចចុចម្តងទៀត។"
            else ""
            say("❌ កំហុស\n${ex.message}$hint")
            setBtn("🔁\nព្យាយាមម្តងទៀត", "#FF5252", "#FF9100", true)
        } finally {
            try { stage?.deleteRecursively() } catch (_: Throwable) {}
            busy = false
            runOnUiThread { progress.visibility = View.INVISIBLE }
        }
    }

    private fun isFile(path: String): Boolean =
        try { assets.open(path).close(); true } catch (e: IOException) { false }

    /** ចម្លងថត/ឯកសារពី assets ទៅ out (ជាន់លើឯកសារចាស់) */
    private fun extract(assetPath: String, out: File) {
        val children = assets.list(assetPath) ?: emptyArray()
        if (children.isEmpty() && isFile(assetPath)) {
            out.parentFile?.let { if (!it.exists() && !it.mkdirs()) throw IOException("បង្កើតថតមិនបាន: ${it.path}") }
            var n = 0L
            assets.open(assetPath).use { input ->
                out.outputStream().use { o -> n = input.copyTo(o) }
            }
            if (out.length() != n) throw IOException("ទំហំមិនត្រូវ: ${out.name} (${out.length()} ≠ $n)")
            count++
            expected.add(Pair(out.path.removePrefix(base.path + "/"), n))
            report.append("• ${out.name}  ${n / 1024} KB\n")
            say("កំពុងចម្លង  #$count\n${out.name}")
        } else {
            if (!out.exists() && !out.mkdirs()) throw IOException("បង្កើតថតមិនបាន: ${out.path}")
            for (c in children) extract("$assetPath/$c", File(out, c))
        }
    }

    /** រត់ពាក្យបញ្ជា shell តាម Shizuku */
    private fun sh(cmd: String): Pair<Int, String> {
        val m = Shizuku::class.java.getDeclaredMethod(
            "newProcess",
            Array<String>::class.java, Array<String>::class.java, String::class.java
        )
        m.isAccessible = true
        val p = m.invoke(null, arrayOf("sh", "-c", cmd), null, null) as Process
        val out = p.inputStream.bufferedReader().readText()
        val err = p.errorStream.bufferedReader().readText()
        val code = p.waitFor()
        return Pair(code, (out + err).trim())
    }
}
