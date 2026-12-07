package com.navi.gfxboost

import android.app.Activity
import android.os.Bundle
import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.graphics.Typeface
import android.provider.Settings
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.*

class MainActivity : Activity() {

    private val bg = Color.rgb(7, 10, 17)
    private val card = Color.rgb(17, 25, 39)
    private val blue = Color.rgb(40, 130, 255)
    private val white = Color.WHITE

    private lateinit var root: LinearLayout
    private lateinit var status: TextView
    private lateinit var selectedGame: TextView

    private var game = "FREE FIRE"

    private val prefs by lazy {
        getSharedPreferences("navi", Context.MODE_PRIVATE)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        window.statusBarColor = bg
        window.navigationBarColor = bg

        game = prefs.getString("selected_game", "FREE FIRE") ?: "FREE FIRE"

        val scroll = ScrollView(this)
        root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(20), dp(24), dp(20), dp(24))
            setBackgroundColor(bg)
        }

        scroll.addView(root)
        setContentView(scroll)

        addText(root, "NAVI GFX BOOST", 27, white, true)
        addText(root, "BLACK EDITION  •  BY NAVI", 12, blue)
        addSpace(root, 24)

        panel("SYSTEM STATUS") { box ->
            status = addText(box, "NAVI SYSTEM READY", 14, blue, true)
            addText(box, "Android ${android.os.Build.VERSION.RELEASE}", 14, white)
            addText(box, "Refresh rate: ${getRefreshRate()} Hz", 14, white)
            addText(box, "This is display refresh rate, not in-game FPS.", 11, Color.LTGRAY)
        }

        panel("SELECT GAME") { box ->
            selectedGame = addText(box, game, 22, blue, true)
            addButton(box, "FREE FIRE") { selectGame("FREE FIRE") }
            addButton(box, "ROBLOX") { selectGame("ROBLOX") }
        }

        panel("BLACK MODE") { box ->
            addText(box, "Save a visual/performance preference profile.", 13, Color.LTGRAY)

            val toggle = Switch(this).apply {
                text = "Activate BLACK MODE"
                setTextColor(white)
                isChecked = prefs.getBoolean("black_mode", false)
                setOnCheckedChangeListener { _, checked ->
                    prefs.edit().putBoolean("black_mode", checked).apply()
                    status.text = if (checked) {
                        "BLACK MODE PREFERENCE ENABLED"
                    } else {
                        "BLACK MODE PREFERENCE DISABLED"
                    }
                }
            }
            box.addView(toggle)

            addButton(box, "SAVE LOW GRAPHICS PROFILE") { saveProfile() }
        }

        panel("PERFORMANCE TOOLS") { box ->
            addButton(box, "DISPLAY SETTINGS") { openDisplaySettings() }
            addButton(box, "OPEN SELECTED GAME") { openGame() }
            addButton(box, "CHECK THERMAL STATUS") { checkTemperature() }
            addButton(box, "RESTORE NAVI PROFILE") { restoreProfile() }
        }

        addSpace(root, 12)
        addText(root, "NAVI GFX BOOST BLACK  •  VERSION 1.0", 11, Color.GRAY, false, Gravity.CENTER)
    }

    private fun panel(heading: String, content: (LinearLayout) -> Unit) {
        val box = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(17), dp(17), dp(17), dp(17))
            setBackgroundColor(card)
        }
        root.addView(box, LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.WRAP_CONTENT
        ).apply {
            bottomMargin = dp(16)
        })
        addText(box, heading, 15, blue, true)
        addSpace(box, 10)
        content(box)
    }

    private fun addText(
        parent: LinearLayout,
        value: String,
        size: Int,
        color: Int,
        bold: Boolean = false,
        gravity: Int = Gravity.START
    ): TextView {
        val view = TextView(this).apply {
            text = value
            textSize = size.toFloat()
            setTextColor(color)
            this.gravity = gravity
            if (bold) setTypeface(null, Typeface.BOLD)
            setPadding(0, dp(6), 0, dp(6))
        }
        parent.addView(view)
        return view
    }

    private fun addSpace(parent: LinearLayout, height: Int) {
        parent.addView(View(this), LinearLayout.LayoutParams(1, dp(height)))
    }

    private fun addButton(parent: LinearLayout, label: String, action: () -> Unit) {
        val button = Button(this).apply {
            text = label
            textSize = 12f
            isAllCaps = false
            setTextColor(white)
            setBackgroundColor(blue)
            setOnClickListener { action() }
        }
        parent.addView(button, LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.WRAP_CONTENT
        ).apply {
            bottomMargin = dp(8)
        })
    }

    private fun selectGame(name: String) {
        game = name
        selectedGame.text = name
        status.text = "SELECTED: $name"
        prefs.edit().putString("selected_game", name).apply()
    }

    private fun saveProfile() {
        prefs.edit()
            .putString("selected_game", game)
            .putBoolean("low_profile", true)
            .apply()

        status.text = "$game PROFILE SAVED"
        Toast.makeText(this, "Profile saved", Toast.LENGTH_SHORT).show()
    }

    private fun openGame() {
        val packages = if (game == "ROBLOX") {
            listOf("com.roblox.client")
        } else {
            listOf("com.dts.freefireth", "com.dts.freefiremax")
        }

        for (pkg in packages) {
            val launchIntent = packageManager.getLaunchIntentForPackage(pkg)
            if (launchIntent != null) {
                startActivity(launchIntent)
                return
            }
        }
        status.text = "GAME NOT FOUND"
        Toast.makeText(this, "No se encontró el juego instalado", Toast.LENGTH_SHORT).show()
    }

    private fun openDisplaySettings() {
        try {
            startActivity(Intent(Settings.ACTION_DISPLAY_SETTINGS))
        } catch (_: Exception) {
            status.text = "DISPLAY SETTINGS UNAVAILABLE"
        }
    }

    private fun getRefreshRate(): Int {
        return try {
            if (android.os.Build.VERSION.SDK_INT >= 30) {
                display?.mode?.refreshRate?.toInt() ?: 60
            } else {
                @Suppress("DEPRECATION")
                windowManager.defaultDisplay.refreshRate.toInt()
            }
        } catch (_: Exception) {
            60
        }
    }

    private fun checkTemperature() {
        if (android.os.Build.VERSION.SDK_INT >= 29) {
            val power = getSystemService(Context.POWER_SERVICE) as android.os.PowerManager
            status.text = when (power.currentThermalStatus) {
                0 -> "THERMAL: NORMAL"
                1 -> "THERMAL: LIGHT"
                2 -> "THERMAL: MODERATE"
                3 -> "THERMAL: HIGH"
                else -> "THERMAL: CRITICAL"
            }
        } else {
            status.text = "THERMAL API UNAVAILABLE"
        }
    }

    private fun restoreProfile() {
        prefs.edit()
            .remove("low_profile")
            .remove("black_mode")
            .apply()

        status.text = "NAVI PROFILE RESTORED"
        Toast.makeText(this, "NAVI preferences restored", Toast.LENGTH_SHORT).show()
    }

    private fun dp(value: Int): Int =
        (value * resources.displayMetrics.density).toInt()
}
