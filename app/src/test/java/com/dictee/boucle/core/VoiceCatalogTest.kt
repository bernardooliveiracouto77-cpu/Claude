package com.dictee.boucle.core

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class VoiceCatalogTest {

    @Test
    fun geminiRequestHasInstructionsAndWav() {
        val m = VoiceCatalog.model("google/gemini-2.5-pro-tts")
        val json = VoiceCatalog.requestJson(m, "Kore", "Hallo \"Welt\"\nZeile 2", "ruhig")
        assertEquals(
            "{\"model\":\"google/gemini-2.5-pro-tts\",\"input\":\"Hallo \\\"Welt\\\"\\nZeile 2\"," +
                "\"voice\":\"Kore\",\"response_format\":\"wav\",\"instructions\":\"ruhig\"}",
            json
        )
    }

    @Test
    fun otherModelsGetNoInstructions() {
        val m = VoiceCatalog.model("elevenlabs/eleven-multilingual-v2")
        val json = VoiceCatalog.requestJson(m, "george", "Hallo", "ruhig")
        assertFalse(json.contains("instructions"))
        assertTrue(json.contains("\"response_format\":\"mp3\""))
    }

    @Test
    fun unknownModelFallsBackToDefault() {
        assertEquals(VoiceCatalog.models.first(), VoiceCatalog.model("inconnu"))
        val m = VoiceCatalog.models.first()
        assertEquals(m.defaultVoice, m.voice("inconnue").id)
    }

    @Test
    fun cacheKeyDependsOnTextVoiceAndInstructions() {
        val g = VoiceCatalog.model("google/gemini-2.5-pro-tts")
        val base = VoiceCatalog.cacheKey(g, "Kore", "Hallo", "ruhig")
        assertEquals(base, VoiceCatalog.cacheKey(g, "Kore", "Hallo", "ruhig"))
        assertNotEquals(base, VoiceCatalog.cacheKey(g, "Kore", "Hallo!", "ruhig"))
        assertNotEquals(base, VoiceCatalog.cacheKey(g, "Charon", "Hallo", "ruhig"))
        assertNotEquals(base, VoiceCatalog.cacheKey(g, "Kore", "Hallo", "schnell"))
        // Les consignes n'influencent pas un modèle qui les ignore.
        val e = VoiceCatalog.model("elevenlabs/eleven-multilingual-v2")
        assertEquals(VoiceCatalog.cacheKey(e, "george", "Hallo", "a"), VoiceCatalog.cacheKey(e, "george", "Hallo", "b"))
    }

    @Test
    fun jsonEscapesControlCharacters() {
        assertEquals("\"a\\tb\\u0001\\\\\"", VoiceCatalog.jsonString("a\tb\u0001\\"))
    }
}
