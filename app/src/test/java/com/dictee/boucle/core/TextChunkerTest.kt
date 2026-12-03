package com.dictee.boucle.core

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class TextChunkerTest {

    private fun chunkTexts(text: String, max: Int = TextChunker.MAX_CHARS) =
        TextChunker.chunks(text, max).map { text.substring(it.start, it.end) }

    @Test
    fun oneChunkPerParagraph() {
        val text = "Titel\n\nErster Satz. Zweiter Satz, mit Komma. Dritter Satz.\n\nLetzter Absatz."
        assertEquals(
            listOf("Titel", "Erster Satz. Zweiter Satz, mit Komma. Dritter Satz.", "Letzter Absatz."),
            chunkTexts(text)
        )
    }

    @Test
    fun poemLinesStayInOneChunk() {
        val text = "Erste Zeile\nzweite Zeile\ndritte Zeile"
        assertEquals(listOf(text), chunkTexts(text))
    }

    @Test
    fun longParagraphIsSplitBetweenSentences() {
        val sentence = "Dies ist ein Satz mit ungefähr fünfzig Zeichen Länge. "
        val text = sentence.repeat(10).trim()
        val chunks = TextChunker.chunks(text, 120)
        assertTrue(chunks.size >= 4)
        for (c in chunks) {
            assertTrue("trop long : ${c.end - c.start}", c.end - c.start <= 120)
            assertTrue(text.substring(c.start, c.end).endsWith("."))
        }
        // Tout le texte est couvert, dans l'ordre.
        assertEquals(text.replace(" ", ""), chunks.joinToString("") { text.substring(it.start, it.end) }.replace(" ", ""))
    }

    @Test
    fun giantSentenceIsSplitAtCommas() {
        val text = (1..40).joinToString(", ") { "Teil Nummer $it" } + "."
        val chunks = TextChunker.chunks(text, 100)
        assertTrue(chunks.size > 1)
        for (c in chunks) assertTrue(c.end - c.start <= 100)
        assertEquals(text.replace(" ", ""), chunks.joinToString("") { text.substring(it.start, it.end) }.replace(" ", ""))
    }

    @Test
    fun speechTextNormalizesSpaces() {
        val text = "  Hallo  Welt ,  wie geht's ?\n  Gut.  "
        val part = TextChunker.chunks(text).single()
        assertEquals("Hallo Welt , wie geht's ?\nGut.", TextChunker.speechText(text, part))
    }

    @Test
    fun emptyText() {
        assertTrue(TextChunker.chunks("").isEmpty())
        assertTrue(TextChunker.chunks(" \n\n ").isEmpty())
    }
}
