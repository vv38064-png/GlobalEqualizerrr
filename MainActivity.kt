package com.example.globalequalizer

import android.app.Activity
import android.media.audiofx.BassBoost
import android.media.audiofx.Equalizer
import android.media.audiofx.Virtualizer
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.widget.*
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable

class MainActivity : Activity() {
    private var eq: Equalizer? = null
    private var bass: BassBoost? = null
    private var virtualizer: Virtualizer? = null
    private lateinit var status: TextView
    private val bandLabels = arrayOf("31", "62", "125", "250", "500", "1k", "2k", "4k", "8k", "16k")
    private val presets = arrayOf("Flat", "Bass", "Treble", "Rock", "Pop", "Classical", "Vocal")
    private val bg = Color.rgb(16, 21, 29)
    private val panel = Color.rgb(27, 35, 46)
    private val green = Color.rgb(54, 211, 153)
    private val white = Color.WHITE
    private val bars = mutableListOf<SeekBar>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        buildUi()
        initializeEffects()
    }

    private fun rounded(color: Int, radius: Float = 24f): GradientDrawable =
        GradientDrawable().apply { setColor(color); cornerRadius = radius }

    private fun buildUi() {
        val scroll = ScrollView(this).apply { setBackgroundColor(bg) }
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(22, 28, 22, 28)
        }
        scroll.addView(root)
        setContentView(scroll)

        val title = TextView(this).apply {
            text = "AUDIO EQUALIZER"
            textSize = 12f
            letterSpacing = .18f
            setTextColor(green)
        }
        root.addView(title)

        val heading = TextView(this).apply {
            text = "Make sound yours."
            textSize = 29f
            typeface = Typeface.DEFAULT_BOLD
            setTextColor(white)
            setPadding(0, 8, 0, 4)
        }
        root.addView(heading)
        status = TextView(this).apply {
            text = "Starting audio effects…"
            textSize = 13f
            setTextColor(Color.LTGRAY)
            setPadding(0, 0, 0, 20)
        }
        root.addView(status)

        val presetCard = card(root)
        addLabel(presetCard, "PRESETS")
        val spinner = Spinner(this)
        spinner.adapter = ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, presets)
        presetCard.addView(spinner)
        spinner.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onNothingSelected(parent: AdapterView<*>?) {}
            override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) {
                applyPreset(presets[position])
            }
        }

        val eqCard = card(root)
        addLabel(eqCard, "10-BAND EQUALIZER")
        val rangeText = TextView(this).apply {
            text = "Drag each slider to adjust the frequency"
            textSize = 12f
            setTextColor(Color.LTGRAY)
        }
        eqCard.addView(rangeText)
        val bandsRow = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER
        }
        eqCard.addView(bandsRow)
        for (i in bandLabels.indices) {
            val col = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL
                gravity = Gravity.CENTER
                layoutParams = LinearLayout.LayoutParams(0, 260, 1f)
            }
            val value = TextView(this).apply {
                text = "0"
                textSize = 10f
                setTextColor(green)
                gravity = Gravity.CENTER
            }
            val seek = SeekBar(this).apply {
                max = 30
                progress = 15
                rotation = -90f
                progressTintList = android.content.res.ColorStateList.valueOf(green)
                thumbTintList = android.content.res.ColorStateList.valueOf(green)
                progressBackgroundTintList = android.content.res.ColorStateList.valueOf(Color.DKGRAY)
                layoutParams = LinearLayout.LayoutParams(220, 36).apply {
                    gravity = Gravity.CENTER
                    topMargin = 80
                    bottomMargin = 80
                }
            }
            seek.setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
                override fun onProgressChanged(s: SeekBar?, p: Int, fromUser: Boolean) {
                    val db = p - 15
                    value.text = if (db > 0) "+$db" else db.toString()
                    setBand(i, db)
                }
                override fun onStartTrackingTouch(s: SeekBar?) {}
                override fun onStopTrackingTouch(s: SeekBar?) {}
            })
            val label = TextView(this).apply {
                text = bandLabels[i]
                textSize = 10f
                setTextColor(Color.LTGRAY)
                gravity = Gravity.CENTER
            }
            col.addView(value)
            col.addView(seek)
            col.addView(label)
            bandsRow.addView(col)
            bars.add(seek)
        }

        val effectsCard = card(root)
        addLabel(effectsCard, "SOUND ENHANCERS")
        addSwitch(effectsCard, "Bass Boost") { enabled ->
            try { bass?.setEnabled(enabled) } catch (_: Exception) {}
        }
        addSwitch(effectsCard, "Virtualizer") { enabled ->
            try { virtualizer?.setEnabled(enabled) } catch (_: Exception) {}
        }

        val reset = Button(this).apply {
            text = "RESET TO FLAT"
            setTextColor(bg)
            background = rounded(green, 40f)
            setOnClickListener {
                bars.forEach { it.progress = 15 }
                try { bass?.setStrength(0); virtualizer?.setStrength(0) } catch (_: Exception) {}
            }
        }
        root.addView(reset, LinearLayout.LayoutParams(-1, 54).apply { topMargin = 12 })
        val note = TextView(this).apply {
            text = "Compatibility note: Android devices may block global audio effects. If your phone does not expose an output-mix effect, this app cannot process audio from other apps without system-level support."
            textSize = 11f
            setTextColor(Color.GRAY)
            setPadding(4, 18, 4, 8)
        }
        root.addView(note)
    }

    private fun card(root: LinearLayout): LinearLayout {
        val box = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(16, 16, 16, 16)
            background = rounded(panel, 26f)
        }
        root.addView(box, LinearLayout.LayoutParams(-1, -2).apply { bottomMargin = 16 })
        return box
    }

    private fun addLabel(parent: LinearLayout, text: String) {
        parent.addView(TextView(this).apply {
            this.text = text
            textSize = 12f
            letterSpacing = .12f
            typeface = Typeface.DEFAULT_BOLD
            setTextColor(green)
            setPadding(0, 0, 0, 12)
        })
    }

    private fun addSwitch(parent: LinearLayout, label: String, callback: (Boolean) -> Unit) {
        val sw = Switch(this).apply {
            text = label
            textSize = 15f
            setTextColor(white)
            buttonTintList = android.content.res.ColorStateList.valueOf(green)
            setPadding(0, 8, 0, 8)
        }
        sw.setOnCheckedChangeListener { _, checked -> callback(checked) }
        parent.addView(sw)
    }

    private fun initializeEffects() {
        try {
            // Audio session 0 requests an output-mix effect; OEM support varies.
            eq = Equalizer(0, 0).apply { enabled = true }
            bass = BassBoost(0, 0)
            virtualizer = Virtualizer(0, 0)
            val supported = eq?.numberOfBands?.toInt() ?: 0
            status.text = if (supported > 0)
                "Output-mix equalizer initialized • $supported hardware bands reported"
            else "Audio effect initialized, but no bands were reported."
            if (supported > 0) {
                bars.forEachIndexed { index, seek ->
                    if (index < supported) {
                        val range = eq!!.bandLevelRange
                        val center = eq!!.getCenterFreq(index.toShort())
                        seek.contentDescription = "$center Hz"
                    }
                }
            }
        } catch (e: Exception) {
            status.text = "Global equalizer unavailable on this device: ${e.javaClass.simpleName}"
            status.setTextColor(Color.rgb(255, 170, 100))
        }
    }

    private fun setBand(index: Int, db: Int) {
        try {
            val effect = eq ?: return
            val count = effect.numberOfBands.toInt()
            if (count <= 0) return
            // Map the ten UI controls across however many bands the device exposes.
            val band = if (count == 1) 0 else (index * (count - 1) / 9)
            val range = effect.bandLevelRange
            val level = (db * 100).coerceIn(range[0].toInt(), range[1].toInt())
            effect.setBandLevel(band.toShort(), level.toShort())
        } catch (_: Exception) {}
    }

    private fun applyPreset(name: String) {
        val values = when (name) {
            "Bass" -> listOf(6, 5, 3, 1, 0, 0, 0, 0, 1, 2)
            "Treble" -> listOf(-2, -1, 0, 0, 0, 1, 2, 4, 5, 6)
            "Rock" -> listOf(4, 3, -1, -2, 1, 3, 4, 4, 3, 3)
            "Pop" -> listOf(-1, 1, 3, 4, 2, 0, -1, -1, 1, 2)
            "Classical" -> listOf(4, 3, 2, 1, -1, -1, 0, 2, 3, 4)
            "Vocal" -> listOf(-2, -1, 0, 2, 4, 4, 3, 1, 0, -1)
            else -> List(10) { 0 }
        }
        values.forEachIndexed { i, v -> if (i < bars.size) bars[i].progress = (v + 15).coerceIn(0, 30) }
    }

    override fun onDestroy() {
        try { eq?.release(); bass?.release(); virtualizer?.release() } catch (_: Exception) {}
        super.onDestroy()
    }
}
