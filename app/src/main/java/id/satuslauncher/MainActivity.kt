package id.satuslauncher

import android.app.Activity
import android.os.Bundle
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.view.Gravity
import android.widget.*

class MainActivity : Activity() {
    private lateinit var content: LinearLayout
    private val pages = listOf("Home", "Versions", "Mods", "Shaders", "Packs", "Settings")

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = Color.rgb(9, 13, 24)
        window.navigationBarColor = Color.rgb(9, 13, 24)
        showPage("Home")
    }

    private fun dp(v: Int) = (v * resources.displayMetrics.density).toInt()

    private fun glass(bg: Int = 0x24FFFFFF): GradientDrawable =
        GradientDrawable().apply {
            cornerRadius = dp(22).toFloat()
            setColor(bg)
            setStroke(dp(1), 0x55FFFFFF)
        }

    private fun text(value: String, size: Float, color: Int = Color.WHITE, bold: Boolean = false) =
        TextView(this).apply {
            text = value
            textSize = size
            setTextColor(color)
            if (bold) setTypeface(typeface, Typeface.BOLD)
        }

    private fun showPage(page: String) {
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(18), dp(18), dp(18), dp(12))
            background = GradientDrawable(
                GradientDrawable.Orientation.TL_BR,
                intArrayOf(0xFF101D38.toInt(), 0xFF090D18.toInt(), 0xFF17213A.toInt())
            )
        }
        val header = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        header.addView(text("JAVA EDITION  /  ANDROID", 12f, 0xFF9DDCFF.toInt(), true))
        header.addView(text("Satus Launcher", 28f, Color.WHITE, true))
        header.addView(text("LIQUID GLASS EXPERIENCE", 11f, 0xFFB7C8E8.toInt()))
        root.addView(header)

        val nav = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(0, dp(14), 0, dp(14))
        }
        pages.forEach { item ->
            val b = TextView(this).apply {
                text = item
                textSize = 10f
                setTextColor(if (item == page) Color.WHITE else 0xFFB8C5DC.toInt())
                gravity = Gravity.CENTER
                setPadding(dp(7), dp(10), dp(7), dp(10))
                background = if (item == page) glass(0x5549BFFF) else glass(0x18FFFFFF)
                setOnClickListener { showPage(item) }
            }
            val lp = LinearLayout.LayoutParams(0, dp(42), 1f).apply { marginEnd = dp(3) }
            nav.addView(b, lp)
        }
        root.addView(nav)

        content = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        val scroll = ScrollView(this).apply { addView(content) }
        root.addView(scroll, LinearLayout.LayoutParams(-1, 0, 1f))

        when (page) {
            "Home" -> {
                card("WELCOME", "Your Minecraft Java library, with a fluid liquid-glass interface.")
                card("QUICK PLAY", "Choose a game profile here. Game launching will be enabled after runtime integration.")
                card("DEVICE TARGET", "Realme Note 50 • Android 15 • 4 GB RAM")
                card("PROJECT STATUS", "UI starter is ready. Minecraft engine, account sign-in and game downloads are the next development milestones.")
            }
            "Versions" -> {
                card("GAME VERSIONS", "Manage Vanilla, Fabric, Forge, NeoForge and Quilt profiles.")
                card("INSTALL VERSIONS", "Version metadata and download/install engine are not connected yet.")
            }
            "Mods" -> {
                card("MOD LIBRARY", "Organize .jar mods by game profile.")
                card("MOD DOWNLOADS", "Import and provider downloads will be implemented with profile storage and compatibility checks.")
            }
            "Shaders" -> {
                card("SHADER STUDIO", "Manage shader packs for compatible renderer and mod combinations.")
                card("SHADER DOWNLOADS", "Shader catalog and installation pipeline are not connected yet.")
            }
            "Packs" -> {
                card("RESOURCE PACKS", "Organize textures, UI packs and resource packs.")
                card("PACK IMPORT", "ZIP import and pack activation will be implemented with profile storage.")
            }
            "Settings" -> settings()
        }
        setContentView(root)
    }

    private fun card(title: String, body: String) {
        val box = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(17), dp(16), dp(17), dp(16))
            background = glass()
        }
        box.addView(text(title, 12f, 0xFF9DDCFF.toInt(), true))
        val t = text(body, 15f, Color.WHITE)
        t.setPadding(0, dp(8), 0, 0)
        box.addView(t)
        content.addView(box, LinearLayout.LayoutParams(-1, -2).apply { bottomMargin = dp(12) })
    }

    private fun settings() {
        card("PERFORMANCE", "Settings layout preview. Runtime controls become active after engine integration.")
        settingRow("Memory allocation", "1024 MB • starter value")
        settingRow("Game resolution", "1280 × 720")
        settingRow("Renderer", "Auto / supported renderer")
        settingRow("Java runtime", "Runtime manager • planned")
        settingRow("JVM arguments", "Custom arguments • planned")
        settingRow("Controls", "Touch layout and keyboard mapping • planned")
        settingRow("Logs", "Launch logs and crash reports • planned")
    }

    private fun settingRow(label: String, value: String) {
        val box = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(15), dp(13), dp(15), dp(13))
            background = glass(0x20FFFFFF)
        }
        box.addView(text(label, 14f, Color.WHITE, true))
        box.addView(text(value, 12f, 0xFFB9C9E3.toInt()))
        content.addView(box, LinearLayout.LayoutParams(-1, -2).apply { bottomMargin = dp(9) })
    }
}
