package com.dictee.boucle.core

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class TextSplitterTest {

    private fun sentencesOf(text: String): List<String> =
        TextSplitter.paragraphs(text).flatten().map { text.substring(it.start, it.end) }

    @Test
    fun simpleSentences() {
        assertEquals(
            listOf("Le chat dort.", "Le chien aboie !", "Où est la souris ?"),
            sentencesOf("Le chat dort. Le chien aboie ! Où est la souris ?")
        )
    }

    @Test
    fun abbreviationsAreNotSentenceEnds() {
        val text = "M. Dupont et Mme. Durand voient le Dr. Martin. Voir p. 12 et cf. chap. 3. Fin."
        assertEquals(
            listOf("M. Dupont et Mme. Durand voient le Dr. Martin.", "Voir p. 12 et cf. chap. 3.", "Fin."),
            sentencesOf(text)
        )
    }

    @Test
    fun moreAbbreviations() {
        val text = "Prenez par ex. Une pomme. Le n° 5 gagne. J. Dupont arrive."
        assertEquals(
            listOf("Prenez par ex. Une pomme.", "Le n° 5 gagne.", "J. Dupont arrive."),
            sentencesOf(text)
        )
    }

    @Test
    fun etcEndsSentenceBeforeCapital() {
        assertEquals(
            listOf("Des pommes, des poires, etc.", "Ensuite on mange."),
            sentencesOf("Des pommes, des poires, etc. Ensuite on mange.")
        )
    }

    @Test
    fun singleLineBreakEndsSentence() {
        val poem = "Le vent se lève\nil faut tenter de vivre\nL'air immense ouvre et referme mon livre"
        assertEquals(3, sentencesOf(poem).size)
        assertEquals(listOf(3), TextSplitter.paragraphs(poem).map { it.size })
    }

    @Test
    fun germanAbbreviations() {
        val text = "Wir brauchen z. B. Äpfel, Birnen usw. und Nr. 5. Dr. Müller kommt um 8 Uhr."
        assertEquals(
            listOf("Wir brauchen z. B. Äpfel, Birnen usw. und Nr. 5.", "Dr. Müller kommt um 8 Uhr."),
            sentencesOf(text)
        )
    }

    @Test
    fun blankLinesWithSpacesAndCrlf() {
        val text = "Erster Absatz. Noch ein Satz.\r\n \r\n\u00A0\nZweiter Absatz."
        assertEquals(2, TextSplitter.paragraphs(text).size)
    }

    @Test
    fun emptyText() {
        assertTrue(TextSplitter.paragraphs("").isEmpty())
        assertTrue(TextSplitter.paragraphs("\n\n   \n").isEmpty())
    }
}
