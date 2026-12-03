package com.dictee.boucle

import android.content.Context
import android.content.SharedPreferences
import com.dictee.boucle.core.TapDetector
import com.dictee.boucle.core.TtsModel
import com.dictee.boucle.core.VoiceCatalog

/** Texte, réglages et position, sauvegardés dans les SharedPreferences. */
class Prefs(context: Context) {

    val sp: SharedPreferences =
        context.applicationContext.getSharedPreferences("dictee_en_boucle", Context.MODE_PRIVATE)

    companion object {
        const val K_CONTENT = "content"
        const val K_IS_HTML = "is_html"
        const val K_PART_INDEX = "part_index"
        const val K_API_KEY = "openrouter_api_key"
        const val K_MODEL = "tts_model"
        const val K_VOICE = "tts_voice"
        const val K_INSTRUCTIONS = "tts_instructions"
        const val K_SPEED = "playback_speed"
        const val K_LOOP_PAUSE = "loop_pause_ms"
        const val K_TRIPLE_FIRST = "triple_goes_to_first"
        const val K_SENSITIVITY = "sensitivity"
        const val K_ASKED_NOTIF = "asked_notifications"
        const val K_ASKED_BATTERY = "asked_battery"
    }

    /** Texte source : HTML (si collé depuis une source riche) ou texte brut. */
    val content: String get() = sp.getString(K_CONTENT, "") ?: ""
    val isHtml: Boolean get() = sp.getBoolean(K_IS_HTML, false)

    fun setText(content: String, isHtml: Boolean) {
        sp.edit().putString(K_CONTENT, content).putBoolean(K_IS_HTML, isHtml).apply()
    }

    /** Paragraphe en cours. */
    var partIndex: Int
        get() = sp.getInt(K_PART_INDEX, 0)
        set(v) = sp.edit().putInt(K_PART_INDEX, v).apply()

    var apiKey: String
        get() = sp.getString(K_API_KEY, "")?.trim() ?: ""
        set(v) = sp.edit().putString(K_API_KEY, v.trim()).apply()

    var model: TtsModel
        get() = VoiceCatalog.model(sp.getString(K_MODEL, null))
        set(v) = sp.edit().putString(K_MODEL, v.id).apply()

    /** Voix du modèle choisi (la voix par défaut du modèle si la voix enregistrée n'existe pas). */
    var voice: String
        get() = model.voice(sp.getString(K_VOICE, null)).id
        set(v) = sp.edit().putString(K_VOICE, v).apply()

    /** Consignes de lecture (modèles Gemini). */
    var instructions: String
        get() = sp.getString(K_INSTRUCTIONS, null)
            ?.takeIf { it.isNotBlank() && it != VoiceCatalog.OLD_DEFAULT_INSTRUCTIONS }
            ?: VoiceCatalog.DEFAULT_INSTRUCTIONS
        set(v) = sp.edit().putString(K_INSTRUCTIONS, v).apply()

    /** Vitesse de lecture appliquée sur le téléphone (sans regénérer la voix). */
    var speed: Float
        get() = sp.getFloat(K_SPEED, 1.0f)
        set(v) = sp.edit().putFloat(K_SPEED, v).apply()

    var loopPauseMs: Int
        get() = sp.getInt(K_LOOP_PAUSE, 2000)
        set(v) = sp.edit().putInt(K_LOOP_PAUSE, v).apply()

    var tripleGoesToFirst: Boolean
        get() = sp.getBoolean(K_TRIPLE_FIRST, false)
        set(v) = sp.edit().putBoolean(K_TRIPLE_FIRST, v).apply()

    var sensitivity: Int
        get() = sp.getInt(K_SENSITIVITY, 6).coerceIn(1, 10)
        set(v) = sp.edit().putInt(K_SENSITIVITY, v.coerceIn(1, 10)).apply()

    val tapThreshold: Float get() = TapDetector.thresholdFor(sensitivity)

    var askedNotifications: Boolean
        get() = sp.getBoolean(K_ASKED_NOTIF, false)
        set(v) = sp.edit().putBoolean(K_ASKED_NOTIF, v).apply()

    var askedBattery: Boolean
        get() = sp.getBoolean(K_ASKED_BATTERY, false)
        set(v) = sp.edit().putBoolean(K_ASKED_BATTERY, v).apply()
}
