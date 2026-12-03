package com.dictee.boucle.core

/**
 * Découpe le texte en paragraphes à faire lire par la voix. Le texte n'est pas « découpé » pour
 * l'utilisateur : la lecture enchaîne tous les paragraphes en continu, puis recommence.
 * Un paragraphe trop long pour une seule requête est coupé entre deux phrases.
 */
object TextChunker {

    const val MAX_CHARS = 1000

    fun chunks(text: String, maxChars: Int = MAX_CHARS): List<Part> {
        val out = mutableListOf<Part>()
        for (para in TextSplitter.paragraphs(text)) {
            var group = mutableListOf<Sentence>()
            for (sentence in para) {
                val pieces = if (sentence.end - sentence.start > maxChars) splitLong(text, sentence, maxChars)
                else listOf(sentence)
                for (piece in pieces) {
                    if (group.isNotEmpty() && piece.end - group.first().start > maxChars) {
                        out += Part(group.first().start, group.last().end, group.toList())
                        group = mutableListOf()
                    }
                    group += piece
                }
            }
            if (group.isNotEmpty()) out += Part(group.first().start, group.last().end, group.toList())
        }
        return out
    }

    /** Phrase géante : coupée après une virgule (ou à défaut un espace) avant la limite. */
    private fun splitLong(text: String, s: Sentence, maxChars: Int): List<Sentence> {
        val out = mutableListOf<Sentence>()
        var start = s.start
        while (s.end - start > maxChars) {
            val limit = start + maxChars
            var cut = -1
            for (i in limit - 1 downTo start + maxChars / 2) {
                val c = text[i]
                if ((c == ',' || c == ';' || c == ':') && i + 1 < s.end && TextSplitter.isSpace(text[i + 1])) {
                    cut = i + 1
                    break
                }
            }
            if (cut < 0) {
                for (i in limit - 1 downTo start + 1) {
                    if (TextSplitter.isSpace(text[i])) {
                        cut = i
                        break
                    }
                }
            }
            if (cut < 0) cut = limit
            var end = cut
            while (end > start && TextSplitter.isSpace(text[end - 1])) end--
            out += Sentence(start, end)
            start = cut
            while (start < s.end && TextSplitter.isSpace(text[start])) start++
        }
        if (start < s.end) out += Sentence(start, s.end)
        return out
    }

    /** Texte envoyé à la synthèse vocale : espaces normalisés, retours à la ligne conservés. */
    fun speechText(text: String, part: Part): String =
        text.substring(part.start, part.end)
            .replace(Regex("[ \\t\\u00A0\\u202F\\u2007]+"), " ")
            .replace(Regex(" *\\n+ *"), "\n")
            .replace("￼", "")
            .trim()
}
