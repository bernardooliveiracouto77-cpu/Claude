package com.dictee.boucle

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorManager
import android.media.AudioAttributes
import android.media.MediaPlayer
import android.media.PlaybackParams
import android.os.Bundle
import android.text.Editable
import android.text.InputType
import android.text.TextWatcher
import android.view.View
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.CheckBox
import android.widget.EditText
import android.widget.RadioGroup
import android.widget.SeekBar
import android.widget.Spinner
import android.widget.TextView
import android.widget.Toast
import com.dictee.boucle.core.TapDetector
import com.dictee.boucle.core.VoiceCatalog
import java.io.File
import java.util.Locale
import java.util.concurrent.Executors
import kotlin.math.roundToInt

class SettingsActivity : BaseActivity() {

    private lateinit var prefs: Prefs
    private lateinit var gauge: TapGaugeView
    private lateinit var lastTap: TextView
    private lateinit var sensitivityLabel: TextView
    private lateinit var modelSpinner: Spinner
    private lateinit var voiceSpinner: Spinner
    private lateinit var instructions: EditText
    private lateinit var testStatus: TextView

    private val executor = Executors.newSingleThreadExecutor()
    private var testPlayer: MediaPlayer? = null
    private var testGeneration = 0

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_settings)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        prefs = Prefs(this)
        gauge = findViewById(R.id.gauge)
        lastTap = findViewById(R.id.lastTap)
        sensitivityLabel = findViewById(R.id.sensitivityLabel)
        modelSpinner = findViewById(R.id.modelSpinner)
        voiceSpinner = findViewById(R.id.voiceSpinner)
        instructions = findViewById(R.id.instructions)
        testStatus = findViewById(R.id.testStatus)

        setupApiKey()
        setupModelAndVoice()
        setupInstructions()
        setupSliders()
        setupTaps()

        findViewById<Button>(R.id.testVoice).setOnClickListener { testVoice() }
        findViewById<Button>(R.id.clearCache).setOnClickListener {
            OpenRouterTts.clearCache(this)
            Toast.makeText(this, R.string.cache_cleared, Toast.LENGTH_SHORT).show()
        }
        findViewById<Button>(R.id.batteryButton).setOnClickListener { Battery.requestIgnore(this) }
    }

    override fun onStart() {
        PlayerService.calibrating = true
        super.onStart()
    }

    override fun onResume() {
        super.onResume()
        updateBatteryStatus()
    }

    override fun onPause() {
        saveInstructions()
        super.onPause()
    }

    override fun onStop() {
        PlayerService.calibrating = false
        stopTest()
        super.onStop()
    }

    override fun onDestroy() {
        executor.shutdownNow()
        super.onDestroy()
    }

    override fun onSupportNavigateUp(): Boolean {
        finish()
        return true
    }

    // ---------------------------------------------------------------- voix

    private fun afterChange(edit: EditText, onChange: (String) -> Unit) {
        edit.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
            override fun afterTextChanged(s: Editable?) = onChange(s?.toString().orEmpty())
        })
    }

    private fun setupApiKey() {
        val key = findViewById<EditText>(R.id.apiKey)
        key.setText(prefs.apiKey)
        afterChange(key) { prefs.apiKey = it }
        findViewById<CheckBox>(R.id.showKey).setOnCheckedChangeListener { _, show ->
            key.inputType = InputType.TYPE_CLASS_TEXT or
                if (show) InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD else InputType.TYPE_TEXT_VARIATION_PASSWORD
            key.setSelection(key.text.length)
        }
    }

    private fun setupModelAndVoice() {
        val models = VoiceCatalog.models
        modelSpinner.adapter = ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, models.map { it.label })
        modelSpinner.setSelection(models.indexOf(prefs.model).coerceAtLeast(0), false)
        fillVoices()
        modelSpinner.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) {
                val m = models[position]
                if (m == prefs.model) return
                prefs.model = m
                prefs.voice = m.defaultVoice
                fillVoices()
                updateInstructionsEnabled()
            }

            override fun onNothingSelected(parent: AdapterView<*>?) {}
        }
    }

    private fun fillVoices() {
        val m = prefs.model
        voiceSpinner.onItemSelectedListener = null
        voiceSpinner.adapter = ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, m.voices.map { it.label })
        voiceSpinner.setSelection(m.voices.indexOfFirst { it.id == prefs.voice }.coerceAtLeast(0), false)
        voiceSpinner.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) {
                val v = prefs.model.voices.getOrNull(position)?.id ?: return
                if (v != prefs.voice) prefs.voice = v
            }

            override fun onNothingSelected(parent: AdapterView<*>?) {}
        }
    }

    private fun setupInstructions() {
        // Enregistrées en quittant l'écran (ou avant un test), pas à chaque lettre : sinon, pendant
        // une lecture, des consignes à moitié tapées déclencheraient des générations payantes.
        instructions.setText(prefs.instructions)
        findViewById<Button>(R.id.instructionsReset).setOnClickListener {
            instructions.setText(VoiceCatalog.DEFAULT_INSTRUCTIONS)
            saveInstructions()
        }
        updateInstructionsEnabled()
    }

    private fun saveInstructions() {
        val text = instructions.text.toString().trim()
        val value = text.ifEmpty { VoiceCatalog.DEFAULT_INSTRUCTIONS }
        if (value != prefs.instructions) prefs.instructions = value
    }

    private fun updateInstructionsEnabled() {
        val on = prefs.model.supportsInstructions
        instructions.isEnabled = on
        findViewById<Button>(R.id.instructionsReset).isEnabled = on
        instructions.alpha = if (on) 1f else 0.5f
    }

    private fun fmt(v: Float, decimals: Int = 1): String = String.format(Locale.FRANCE, "%.${decimals}f", v)

    /** Curseur : valeur = min + progress × step. */
    private fun bindSeek(
        barId: Int, labelId: Int, min: Float, max: Float, step: Float, initial: Float,
        label: (Float) -> String, onChange: (Float) -> Unit
    ) {
        val bar = findViewById<SeekBar>(barId)
        val text = findViewById<TextView>(labelId)
        bar.max = ((max - min) / step).roundToInt()
        bar.progress = ((initial - min) / step).roundToInt().coerceIn(0, bar.max)
        text.text = label(initial)
        bar.setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
            override fun onProgressChanged(seekBar: SeekBar, progress: Int, fromUser: Boolean) {
                val v = min + progress * step
                text.text = label(v)
                if (fromUser) onChange(v)
            }

            override fun onStartTrackingTouch(seekBar: SeekBar) {}
            override fun onStopTrackingTouch(seekBar: SeekBar) {}
        })
    }

    private fun setupSliders() {
        bindSeek(R.id.speedBar, R.id.speedLabel, 0.6f, 1.4f, 0.05f, prefs.speed,
            { getString(R.string.speed_format, fmt(it, 2)) }) { prefs.speed = it }
        bindSeek(R.id.loopPauseBar, R.id.loopPauseLabel, 0f, 10f, 0.5f, prefs.loopPauseMs / 1000f,
            { getString(R.string.loop_pause_format, fmt(it)) }) { prefs.loopPauseMs = (it * 1000).roundToInt() }
    }

    /** Génère une courte phrase allemande avec les réglages actuels et la joue. */
    private fun testVoice() {
        val key = prefs.apiKey
        if (key.isBlank()) {
            testStatus.setText(R.string.error_no_key)
            return
        }
        saveInstructions()
        if (PlayerService.playing) PlayerService.instance?.handle(PlayerService.ACTION_PAUSE, -1)
        stopTest()
        val gen = ++testGeneration
        testStatus.setText(R.string.testing_voice)
        val model = prefs.model
        val voice = prefs.voice
        val instr = prefs.instructions
        val app = applicationContext
        executor.execute {
            try {
                val file = OpenRouterTts.audioFile(app, key, model, voice, VoiceCatalog.TEST_SENTENCE, instr)
                runOnUiThread { if (gen == testGeneration && !isFinishing) playTest(file) }
            } catch (e: TtsException) {
                runOnUiThread { if (gen == testGeneration && !isFinishing) testStatus.text = e.message }
            }
        }
    }

    private fun playTest(file: File) {
        try {
            val mp = MediaPlayer()
            mp.setAudioAttributes(
                AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_MEDIA)
                    .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                    .build()
            )
            mp.setDataSource(file.path)
            mp.prepare()
            mp.setOnCompletionListener { stopTest() }
            testPlayer = mp
            mp.start()
            try {
                mp.playbackParams = PlaybackParams().setSpeed(prefs.speed)
            } catch (e: Exception) {
            }
            testStatus.text = ""
        } catch (e: Exception) {
            file.delete()
            testStatus.setText(R.string.error_audio)
        }
    }

    private fun stopTest() {
        testPlayer?.let {
            try {
                it.stop()
            } catch (e: Exception) {
            }
            it.release()
        }
        testPlayer = null
    }

    // ---------------------------------------------------------------- taps

    private fun setupTaps() {
        val bar = findViewById<SeekBar>(R.id.sensitivityBar)
        bar.max = 9
        bar.progress = prefs.sensitivity - 1
        updateSensitivityLabel(prefs.sensitivity)
        gauge.setThreshold(prefs.tapThreshold)
        bar.setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
            override fun onProgressChanged(seekBar: SeekBar, progress: Int, fromUser: Boolean) {
                val s = progress + 1
                updateSensitivityLabel(s)
                gauge.setThreshold(TapDetector.thresholdFor(s))
                if (fromUser) prefs.sensitivity = s
            }

            override fun onStartTrackingTouch(seekBar: SeekBar) {}
            override fun onStopTrackingTouch(seekBar: SeekBar) {}
        })

        val group = findViewById<RadioGroup>(R.id.tripleGroup)
        group.check(if (prefs.tripleGoesToFirst) R.id.tripleFirst else R.id.triplePrev)
        group.setOnCheckedChangeListener { _, id -> prefs.tripleGoesToFirst = id == R.id.tripleFirst }

        val sm = getSystemService(Context.SENSOR_SERVICE) as SensorManager
        if (sm.getDefaultSensor(Sensor.TYPE_ACCELEROMETER) == null) {
            lastTap.setText(R.string.no_accelerometer)
        }
    }

    private fun updateSensitivityLabel(s: Int) {
        sensitivityLabel.text = getString(R.string.sensitivity_format, s, fmt(TapDetector.thresholdFor(s), 2))
    }

    private fun updateBatteryStatus() {
        val ok = Battery.isIgnoringOptimizations(this)
        findViewById<TextView>(R.id.batteryStatus).setText(if (ok) R.string.battery_ok else R.string.battery_needed)
        findViewById<Button>(R.id.batteryButton).visibility = if (ok) View.GONE else View.VISIBLE
    }

    override fun onTapLevel(level: Float, threshold: Float) {
        gauge.setLevel(level, threshold)
    }

    override fun onTapSeries(count: Int) {
        val what = when (count) {
            1 -> getString(R.string.tap_single)
            2 -> getString(R.string.tap_double)
            3 -> getString(R.string.tap_triple)
            else -> getString(R.string.tap_many, count)
        }
        lastTap.text = getString(R.string.last_tap_format, what)
    }
}
