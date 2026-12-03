package com.dictee.boucle

import android.content.Context
import com.dictee.boucle.core.TtsModel
import com.dictee.boucle.core.VoiceCatalog
import org.json.JSONObject
import java.io.File
import java.io.IOException
import java.net.HttpURLConnection
import java.net.SocketTimeoutException
import java.net.URL
import java.net.UnknownHostException
import java.util.concurrent.ConcurrentHashMap

/** Erreur de synthèse ; [retryable] : vaut la peine de réessayer (réseau, surcharge). */
class TtsException(message: String, val retryable: Boolean) : Exception(message)

/**
 * Synthèse vocale via OpenRouter (POST /api/v1/audio/speech) avec cache sur le téléphone :
 * chaque paragraphe n'est généré (et payé) qu'une seule fois pour une voix donnée.
 */
object OpenRouterTts {

    private val locks = ConcurrentHashMap<String, Any>()
    private const val CACHE_LIMIT_BYTES = 300L * 1024 * 1024

    fun cacheDir(context: Context): File = File(context.filesDir, "voix").also { it.mkdirs() }

    fun cacheFile(context: Context, model: TtsModel, voice: String, text: String, instructions: String?): File {
        val key = VoiceCatalog.cacheKey(model, voice, text, instructions)
        return File(cacheDir(context), "$key.${model.format}")
    }

    /** Renvoie le fichier audio du texte, en le générant si besoin (appel bloquant : pas sur le thread principal). */
    @Throws(TtsException::class)
    fun audioFile(context: Context, apiKey: String, model: TtsModel, voice: String, text: String, instructions: String?): File {
        val file = cacheFile(context, model, voice, text, instructions)
        if (file.length() > 0) return file
        val lock = locks.getOrPut(file.name) { Any() }
        synchronized(lock) {
            if (file.length() > 0) return file
            synthesize(apiKey, model, voice, text, instructions, file)
        }
        locks.remove(file.name)
        trimCache(context)
        return file
    }

    @Throws(TtsException::class)
    private fun synthesize(apiKey: String, model: TtsModel, voice: String, text: String, instructions: String?, out: File) {
        if (apiKey.isBlank()) throw TtsException("Ajoutez votre clé API OpenRouter dans les Réglages.", false)
        val body = VoiceCatalog.requestJson(model, voice, text, instructions).toByteArray(Charsets.UTF_8)
        var conn: HttpURLConnection? = null
        try {
            conn = (URL(VoiceCatalog.ENDPOINT).openConnection() as HttpURLConnection).apply {
                requestMethod = "POST"
                connectTimeout = 20_000
                readTimeout = 180_000
                doOutput = true
                setRequestProperty("Authorization", "Bearer $apiKey")
                setRequestProperty("Content-Type", "application/json")
                setRequestProperty("X-Title", "Dictee en boucle")
                setFixedLengthStreamingMode(body.size)
            }
            conn.outputStream.use { it.write(body) }
            val code = conn.responseCode
            if (code !in 200..299) {
                val err = try {
                    conn.errorStream?.bufferedReader()?.use { it.readText() }.orEmpty()
                } catch (e: IOException) {
                    ""
                }
                throw httpError(code, err)
            }
            val type = conn.contentType.orEmpty()
            if (type.startsWith("application/json")) {
                val txt = conn.inputStream.bufferedReader().use { it.readText() }
                throw TtsException("Réponse inattendue d'OpenRouter : ${txt.take(200)}", false)
            }
            val tmp = File(out.parentFile, out.name + ".part")
            conn.inputStream.use { input -> tmp.outputStream().use { input.copyTo(it) } }
            if (tmp.length() < 100) {
                tmp.delete()
                throw TtsException("OpenRouter a renvoyé un audio vide.", true)
            }
            if (!tmp.renameTo(out)) {
                tmp.delete()
                throw TtsException("Impossible d'enregistrer l'audio sur le téléphone.", false)
            }
        } catch (e: TtsException) {
            throw e
        } catch (e: UnknownHostException) {
            throw TtsException("Pas de connexion Internet.", true)
        } catch (e: SocketTimeoutException) {
            throw TtsException("OpenRouter ne répond pas (délai dépassé).", true)
        } catch (e: IOException) {
            throw TtsException("Erreur réseau : ${e.message ?: e.javaClass.simpleName}", true)
        } finally {
            conn?.disconnect()
        }
    }

    private fun httpError(code: Int, body: String): TtsException {
        val detail = try {
            val o = JSONObject(body)
            o.optJSONObject("error")?.optString("message")?.takeIf { it.isNotBlank() }
                ?: o.optString("message")
        } catch (e: Exception) {
            body.take(200)
        }.orEmpty()
        val msg = when (code) {
            401 -> "Clé API OpenRouter refusée. Vérifiez-la dans les Réglages."
            402 -> "Crédit OpenRouter insuffisant."
            403 -> "Accès refusé par OpenRouter."
            404 -> "Modèle ou voix introuvable sur OpenRouter."
            429 -> "Trop de requêtes : OpenRouter demande de patienter."
            else -> "Erreur OpenRouter ($code)."
        }
        val retry = code == 408 || code == 429 || code >= 500
        return TtsException(if (detail.isNotBlank()) "$msg\n$detail" else msg, retry)
    }

    /** Supprime les fichiers les plus anciens au-delà de 300 Mo. */
    private fun trimCache(context: Context) {
        val files = cacheDir(context).listFiles()?.filter { it.isFile } ?: return
        var total = files.sumOf { it.length() }
        if (total <= CACHE_LIMIT_BYTES) return
        for (f in files.sortedBy { it.lastModified() }) {
            if (total <= CACHE_LIMIT_BYTES) break
            total -= f.length()
            f.delete()
        }
    }

    fun clearCache(context: Context) {
        cacheDir(context).listFiles()?.forEach { it.delete() }
    }
}
