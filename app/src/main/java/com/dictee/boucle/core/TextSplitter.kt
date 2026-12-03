package com.dictee.boucle.core

import java.text.BreakIterator
import java.util.Locale

/** Une phrase : intervalle [start, end) dans le texte brut. */
data class Sentence(val start: Int, val end: Int)

/** Une partie à dicter : quelques phrases consécutives d'un même paragraphe. */
data class Part(val start: Int, val end: Int, val sentences: List<Sentence>)

object TextSplitter {

    /** Abréviations après lesquelles un point ne termine pas la phrase. */
    private val ABBREVIATIONS = setOf(
        "m", "mm", "mme", "mmes", "mlle", "mlles", "dr", "drs", "pr", "me", "mgr",
        "st", "ste", "p", "pp", "cf", "ex", "n°", "no", "nos", "chap", "vol", "fig",
        "art", "env", "coll", "éd", "ed", "t", "vs", "c.-à-d", "ibid", "op", "etc",
        "av", "apr", "hab", "min", "max", "approx", "réf", "ref", "tél", "tel", "sq", "sqq",
        // Allemand
        "z", "d", "u", "v", "s", "usw", "bzw", "nr", "ca", "evtl", "vgl", "ggf", "inkl", "zzgl",
        "hr", "fr", "frl", "prof", "str", "jh", "jhd", "abs", "bd", "hrsg", "dt", "engl", "franz",
        "geb", "gest", "allg", "bspw", "sog", "u.a", "z.b", "d.h", "o.ä", "u.ä", "usf", "etw", "mio", "mrd"
    )

    fun isSpace(c: Char): Boolean =
        Character.isWhitespace(c) || c == ' ' || c == ' ' || c == ' ' || c == '￼'

    private fun isLineBreak(c: Char): Boolean = c == '\n' || c == ' ' || c == ' '

    /**
     * Découpe le texte en paragraphes, chacun étant une liste de phrases.
     * Une ligne vide sépare deux paragraphes ; un retour à la ligne simple termine une phrase.
     */
    fun paragraphs(text: String): List<List<Sentence>> {
        val result = mutableListOf<List<Sentence>>()
        var current = mutableListOf<Sentence>()
        var lineStart = 0
        val n = text.length
        while (lineStart <= n) {
            var lineEnd = lineStart
            while (lineEnd < n && !isLineBreak(text[lineEnd])) lineEnd++
            val sentences = sentencesInLine(text, lineStart, lineEnd)
            if (sentences.isEmpty()) {
                // Ligne vide (ou sans mot) : fin de paragraphe.
                if (current.isNotEmpty()) {
                    result += current
                    current = mutableListOf()
                }
            } else {
                current.addAll(sentences)
            }
            lineStart = lineEnd + 1
        }
        if (current.isNotEmpty()) result += current
        return result
    }

    /** Phrases d'une seule ligne [from, to). */
    fun sentencesInLine(text: String, from: Int, to: Int): List<Sentence> {
        if (from >= to) return emptyList()
        val line = text.substring(from, to)
        val bi = BreakIterator.getSentenceInstance(Locale.FRENCH)
        bi.setText(line)
        val raw = mutableListOf<Sentence>()
        var s = bi.first()
        var e = bi.next()
        while (e != BreakIterator.DONE) {
            var a = s
            var b = e
            while (a < b && isSpace(line[a])) a++
            while (b > a && isSpace(line[b - 1])) b--
            if (a < b) {
                val hasWord = (a until b).any { Character.isLetterOrDigit(line[it]) }
                if (hasWord) {
                    raw += Sentence(from + a, from + b)
                } else if (raw.isNotEmpty()) {
                    // Ponctuation isolée (guillemet fermant, etc.) : rattachée à la phrase précédente.
                    raw[raw.size - 1] = Sentence(raw.last().start, from + b)
                }
            }
            s = e
            e = bi.next()
        }
        // Recolle les fausses coupures (abréviations, initiales, minuscule après le point).
        val merged = mutableListOf<Sentence>()
        for (snt in raw) {
            val prev = merged.lastOrNull()
            if (prev != null && shouldJoin(text, prev, snt)) {
                merged[merged.size - 1] = Sentence(prev.start, snt.end)
            } else {
                merged += snt
            }
        }
        return merged
    }

    private fun shouldJoin(text: String, prev: Sentence, next: Sentence): Boolean {
        val firstChar = (next.start until next.end).map { text[it] }.firstOrNull { Character.isLetterOrDigit(it) }
            ?: return true
        if (Character.isLetter(firstChar) && Character.isLowerCase(firstChar)) return true
        val prevText = text.substring(prev.start, prev.end)
        if (!prevText.endsWith(".") || prevText.endsWith("..")) return false
        val body = prevText.dropLast(1)
        var i = body.length
        while (i > 0 && !isSpace(body[i - 1]) && body[i - 1] != '(' && body[i - 1] != '«' &&
            body[i - 1] != '"' && body[i - 1] != '\'' && body[i - 1] != '’' && body[i - 1] != '['
        ) i--
        val token = body.substring(i)
        if (token.isEmpty()) return false
        // Initiale : « J. Dupont ».
        if (token.length == 1 && Character.isUpperCase(token[0])) return true
        val lower = token.lowercase(Locale.FRENCH)
        if (lower == "etc") return Character.isDigit(firstChar)
        return lower in ABBREVIATIONS
    }
}
