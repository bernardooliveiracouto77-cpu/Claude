package com.dictee.boucle.core

import java.security.MessageDigest

data class TtsVoice(val id: String, val label: String)

/** Un modèle de synthèse vocale d'OpenRouter (endpoint /api/v1/audio/speech). */
data class TtsModel(
    val id: String,
    val label: String,
    /** "wav" (Gemini) ou "mp3". */
    val format: String,
    /** Le modèle accepte des consignes de lecture (`instructions`). */
    val supportsInstructions: Boolean,
    val voices: List<TtsVoice>,
    val defaultVoice: String
) {
    fun voice(id: String?): TtsVoice = voices.firstOrNull { it.id == id } ?: voices.first { it.id == defaultVoice }
}

object VoiceCatalog {

    const val ENDPOINT = "https://openrouter.ai/api/v1/audio/speech"

    /**
     * Consignes par défaut : la voix souffle un discours en allemand dans une oreillette, et
     * l'orateur (qui ne parle pas allemand) répète chaque phrase juste après elle.
     */
    const val DEFAULT_INSTRUCTIONS =
        "Du bist die Souffleuse für einen mündlichen Vortrag auf Deutsch. Der Redner hört dich " +
            "über einen Ohrhörer und spricht alles unmittelbar nach dir laut nach – er selbst " +
            "spricht kein Deutsch. Lies den Text deshalb so vor, dass man ihn mühelos mitsprechen kann:\n" +
            "- klares, akzentfreies Hochdeutsch; jede Silbe und jede Wortendung deutlich aussprechen, nichts verschlucken;\n" +
            "- ruhiges, gleichmäßiges Tempo, etwas langsamer als im normalen Gespräch;\n" +
            "- lange Sätze hörbar in kurze Sinneinheiten gliedern, damit man Schritt halten kann;\n" +
            "- bei Kommas eine kurze Pause, bei Punkten, Frage- und Ausrufezeichen eine etwas " +
            "längere Pause – deutlich hörbar, aber nicht übertrieben, der Redefluss bleibt natürlich;\n" +
            "- korrekte Wortbetonung und Satzmelodie wie bei einem gut vorbereiteten Vortrag: " +
            "sachlich und überzeugend, aber nicht theatralisch und nicht roboterhaft;\n" +
            "- gleichbleibende Stimme und Lautstärke vom ersten bis zum letzten Satz;\n" +
            "- lies ausschließlich den Text vor, ohne etwas hinzuzufügen, zu kommentieren oder zu übersetzen."

    /** Anciennes consignes par défaut : remplacées automatiquement par les nouvelles. */
    const val OLD_DEFAULT_INSTRUCTIONS =
        "Lies den Text auf Deutsch vor: ruhig, klar und gut verständlich, in einem angenehmen, " +
            "eher gemäßigten Tempo. Mache bei Kommas eine kurze, natürliche Pause und bei Punkten " +
            "eine etwas längere Pause – deutlich hörbar, aber nicht übertrieben. Natürlicher " +
            "Erzählton, weder theatralisch noch roboterhaft."

    const val TEST_SENTENCE =
        "Guten Tag! Das ist ein kurzer Test der Stimme, mit einem Komma. Und hier kommt der zweite Satz."

    private val GEMINI_VOICES = listOf(
        "Kore" to "femme, ferme", "Charon" to "homme, informatif", "Erinome" to "femme, claire",
        "Iapetus" to "homme, clair", "Schedar" to "homme, posé", "Sulafat" to "femme, chaleureuse",
        "Vindemiatrix" to "femme, douce", "Achernar" to "femme, douce", "Rasalgethi" to "homme, informatif",
        "Sadaltager" to "homme, savant", "Gacrux" to "femme, mûre", "Despina" to "femme, fluide",
        "Algieba" to "homme, fluide", "Alnilam" to "homme, ferme", "Orus" to "homme, ferme",
        "Aoede" to "femme, légère", "Callirrhoe" to "femme, détendue", "Umbriel" to "homme, détendu",
        "Achird" to "homme, amical", "Autonoe" to "femme, vive", "Zephyr" to "femme, vive",
        "Leda" to "femme, jeune", "Laomedeia" to "femme, enjouée", "Pulcherrima" to "femme, affirmée",
        "Puck" to "homme, enjoué", "Fenrir" to "homme, énergique", "Enceladus" to "homme, soufflé",
        "Algenib" to "homme, grave", "Zubenelgenubi" to "homme, décontracté", "Sadachbia" to "homme, vif"
    ).map { (id, desc) -> TtsVoice(id, "$id ($desc)") }

    private val ELEVEN_VOICES = listOf(
        "george" to "homme", "daniel" to "homme", "brian" to "homme", "bill" to "homme", "adam" to "homme",
        "callum" to "homme", "charlie" to "homme", "chris" to "homme", "eric" to "homme", "harry" to "homme",
        "liam" to "homme", "roger" to "homme", "will" to "homme", "sarah" to "femme", "alice" to "femme",
        "bella" to "femme", "jessica" to "femme", "laura" to "femme", "lily" to "femme", "matilda" to "femme",
        "river" to "neutre"
    ).map { (id, desc) -> TtsVoice(id, id.replaceFirstChar { it.uppercase() } + " ($desc)") }

    private val MAI_VOICES = listOf(
        "de-DE-Mia:MAI-Voice-2.1" to "Mia (femme, allemand natif)",
        "de-DE-Harper:MAI-Voice-2.1" to "Harper (femme, allemand natif)",
        "de-DE-Klaus:MAI-Voice-2.1" to "Klaus (homme, allemand natif)",
        "de-DE-Grant:MAI-Voice-2.1" to "Grant (homme, allemand natif)"
    ).map { (id, label) -> TtsVoice(id, label) }

    val models: List<TtsModel> = listOf(
        TtsModel(
            "google/gemini-2.5-pro-tts", "Google Gemini 2.5 Pro TTS (recommandé : suit les consignes de rythme)",
            "wav", true, GEMINI_VOICES, "Kore"
        ),
        TtsModel(
            "google/gemini-3.8-flash-tts", "Google Gemini 3.8 Flash TTS (plus récent, moins cher)",
            "wav", true, GEMINI_VOICES, "Kore"
        ),
        TtsModel(
            "elevenlabs/eleven-multilingual-v2", "ElevenLabs Multilingual v2 (narration très naturelle)",
            "mp3", false, ELEVEN_VOICES, "george"
        ),
        TtsModel(
            "microsoft/mai-voice-2.1", "Microsoft MAI-Voice 2.1 (voix allemandes natives)",
            "mp3", false, MAI_VOICES, "de-DE-Mia:MAI-Voice-2.1"
        )
    )

    fun model(id: String?): TtsModel = models.firstOrNull { it.id == id } ?: models.first()

    /** Corps JSON de la requête POST /api/v1/audio/speech. */
    fun requestJson(model: TtsModel, voice: String, text: String, instructions: String?): String {
        val sb = StringBuilder("{")
        sb.append("\"model\":").append(jsonString(model.id))
        sb.append(",\"input\":").append(jsonString(text))
        sb.append(",\"voice\":").append(jsonString(voice))
        sb.append(",\"response_format\":").append(jsonString(model.format))
        if (model.supportsInstructions && !instructions.isNullOrBlank()) {
            sb.append(",\"instructions\":").append(jsonString(instructions.trim()))
        }
        sb.append("}")
        return sb.toString()
    }

    /** Identifiant de cache : même texte + mêmes réglages de voix = même fichier audio. */
    fun cacheKey(model: TtsModel, voice: String, text: String, instructions: String?): String {
        val instr = if (model.supportsInstructions) instructions?.trim().orEmpty() else ""
        val raw = listOf(model.id, voice, model.format, instr, text).joinToString("\u0001")
        val digest = MessageDigest.getInstance("SHA-256").digest(raw.toByteArray(Charsets.UTF_8))
        return digest.joinToString("") { "%02x".format(it) }.take(40)
    }

    fun jsonString(s: String): String {
        val sb = StringBuilder(s.length + 2).append('"')
        for (c in s) {
            when (c) {
                '"' -> sb.append("\\\"")
                '\\' -> sb.append("\\\\")
                '\n' -> sb.append("\\n")
                '\r' -> sb.append("\\r")
                '\t' -> sb.append("\\t")
                '\b' -> sb.append("\\b")
                '\u000C' -> sb.append("\\f")
                else -> if (c < ' ' || c == ' ' || c == ' ') sb.append(String.format("\\u%04x", c.code)) else sb.append(c)
            }
        }
        return sb.append('"').toString()
    }
}
