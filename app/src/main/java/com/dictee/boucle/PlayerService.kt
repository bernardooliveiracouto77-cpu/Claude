package com.dictee.boucle

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.SharedPreferences
import android.content.pm.ServiceInfo
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.media.AudioAttributes
import android.media.AudioFocusRequest
import android.media.AudioManager
import android.media.MediaPlayer
import android.media.PlaybackParams
import android.media.session.MediaSession
import android.media.session.PlaybackState
import android.os.Build
import android.os.Handler
import android.os.HandlerThread
import android.os.IBinder
import android.os.Looper
import android.os.PowerManager
import android.os.SystemClock
import android.view.KeyEvent
import android.widget.Toast
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.app.ServiceCompat
import androidx.core.content.ContextCompat
import androidx.core.content.IntentCompat
import com.dictee.boucle.core.BackAction
import com.dictee.boucle.core.TapDetector
import com.dictee.boucle.core.TapGesture
import com.dictee.boucle.core.backAction
import com.dictee.boucle.core.gestureFor
import java.io.File
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.util.concurrent.ExecutorService
import java.util.concurrent.Executors

/**
 * Service de premier plan (mediaPlayback) : lecture en boucle de tout le texte avec une voix
 * générée par OpenRouter, et détection des taps au dos du téléphone, y compris écran éteint.
 *
 * Le texte est lu paragraphe après paragraphe, sans interruption ; à la fin, une courte pause puis
 * la lecture reprend au début. Chaque paragraphe est généré une seule fois puis rejoué depuis le cache.
 */
class PlayerService : Service(), SensorEventListener {

    interface Listener {
        fun onPlayerState() {}
        fun onTapLevel(level: Float, threshold: Float) {}
        fun onTapSeries(count: Int) {}
    }

    companion object {
        const val ACTION_ATTACH = "com.dictee.boucle.ATTACH"
        const val ACTION_TOGGLE = "com.dictee.boucle.TOGGLE"
        const val ACTION_PLAY = "com.dictee.boucle.PLAY"
        const val ACTION_PAUSE = "com.dictee.boucle.PAUSE"
        const val ACTION_NEXT = "com.dictee.boucle.NEXT"
        const val ACTION_PREV = "com.dictee.boucle.PREV"
        const val ACTION_FIRST = "com.dictee.boucle.FIRST"
        const val ACTION_GOTO = "com.dictee.boucle.GOTO"

        /** Prépare la lecture sans la lancer : le bouton ▶︎ des écouteurs la démarrera. */
        const val ACTION_ARM = "com.dictee.boucle.ARM"

        /** Arrête la lecture et rend les boutons des écouteurs aux autres applications. */
        const val ACTION_STOP = "com.dictee.boucle.STOP"

        /** Gestes (taps au dos ou sur l'écran mains libres) : relancent toujours la lecture. */
        const val ACTION_GESTURE_NEXT = "com.dictee.boucle.GESTURE_NEXT"
        const val ACTION_GESTURE_BACK = "com.dictee.boucle.GESTURE_BACK"
        const val EXTRA_INDEX = "index"

        private const val CHANNEL_ID = "lecture"
        private const val NOTIF_ID = 1
        private const val IDLE_STOP_MS = 10 * 60 * 1000L
        private const val MAX_RETRIES = 3

        /** Délai pour compter les appuis sur le bouton des écouteurs (1, 2 ou 3 appuis). */
        private const val MEDIA_CLICK_MS = 450L

        private val mainHandler = Handler(Looper.getMainLooper())
        private val listeners = LinkedHashSet<Listener>()

        var instance: PlayerService? = null
            private set

        /** Lecture en cours (y compris pendant la génération de la voix) ? */
        var playing = false
            private set

        /**
         * Lecture prête pour les écouteurs : le bouton ▶︎/⏸ des écouteurs commande cette application
         * (et pas Spotify), même écran éteint.
         */
        var armed = false
            private set

        /** Numéro du tour de lecture du texte entier (1, 2, 3…). */
        var loopNumber = 1
            private set

        /** La voix du paragraphe en cours est en cours de génération. */
        var preparing = false
            private set

        /** Dernière erreur à afficher (null si tout va bien). */
        var errorMessage: String? = null
            private set

        private var clients = 0

        /**
         * Pendant le réglage de sensibilité : la jauge est alimentée et les gestes sont affichés
         * sans changer de paragraphe.
         */
        @Volatile
        var calibrating = false

        fun addListener(l: Listener) {
            listeners += l
        }

        fun removeListener(l: Listener) {
            listeners -= l
        }

        private fun notifyState() {
            for (l in listeners.toList()) l.onPlayerState()
        }

        /** Envoie une commande au service (le démarre si besoin ; à appeler depuis l'application au premier plan). */
        fun command(context: Context, action: String, index: Int = -1) {
            val s = instance
            if (s != null) {
                s.handle(action, index)
            } else {
                val intent = Intent(context, PlayerService::class.java).setAction(action)
                if (index >= 0) intent.putExtra(EXTRA_INDEX, index)
                try {
                    ContextCompat.startForegroundService(context, intent)
                } catch (e: Exception) {
                    // Démarrage refusé (application en arrière-plan) : rien à faire.
                }
            }
        }

        fun attach(context: Context) {
            clients++
            command(context, ACTION_ATTACH)
        }

        fun detach() {
            clients = (clients - 1).coerceAtLeast(0)
            instance?.updateLifecycle()
        }

        /** L'utilisateur touche l'écran : on ignore les taps au dos pendant 400 ms. */
        fun notifyTouch() {
            instance?.suppressTaps()
        }
    }

    private lateinit var prefs: Prefs
    private var player: MediaPlayer? = null
    private var generation = 0
    private var retries = 0

    /** Génération du paragraphe à lire tout de suite. */
    private val urgentExecutor: ExecutorService = Executors.newSingleThreadExecutor()

    /** Génération à l'avance des paragraphes suivants. */
    private val prefetchExecutor: ExecutorService = Executors.newSingleThreadExecutor()

    @Volatile
    private var prefetchGeneration = 0

    private var sensorManager: SensorManager? = null
    private var accelerometer: Sensor? = null
    private var sensorThread: HandlerThread? = null
    private var sensorHandler: Handler? = null
    private var sensorRegistered = false
    private lateinit var detector: TapDetector

    private var levelPeak = 0f
    private var lastLevelPost = 0L

    private var screenReceiverRegistered = false

    /**
     * Écran éteint/allumé : certains téléphones cessent d'envoyer les mesures de l'accéléromètre
     * à l'extinction de l'écran ; on réenregistre le capteur pour continuer à détecter les taps.
     */
    private val screenReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context?, intent: Intent?) {
            if (!sensorRegistered) return
            mainHandler.postDelayed({
                if (sensorRegistered) {
                    unregisterSensor()
                    registerSensor()
                }
            }, 300)
        }
    }

    private var wakeLock: PowerManager.WakeLock? = null
    private var toast: Toast? = null

    // ------------------------------------------------------------------ écouteurs

    private val mediaAttributes: AudioAttributes = AudioAttributes.Builder()
        .setUsage(AudioAttributes.USAGE_MEDIA)
        .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
        .build()

    private var session: MediaSession? = null
    private var silencePlayer: MediaPlayer? = null
    private var focusRequest: AudioFocusRequest? = null
    private var resumeOnFocusGain = false
    private var mediaClicks = 0

    /** Le service s'arrête : plus de notification à afficher. */
    private var stopping = false

    /** 1 appui : lecture/pause · 2 appuis : paragraphe suivant · 3 appuis : comme le triple tap. */
    private val resolveMediaClicks = Runnable {
        val c = mediaClicks
        mediaClicks = 0
        when {
            c <= 1 -> handle(ACTION_TOGGLE, -1)
            c == 2 -> handle(ACTION_GESTURE_NEXT, -1)
            else -> handle(ACTION_GESTURE_BACK, -1)
        }
    }

    private val sessionCallback = object : MediaSession.Callback() {
        override fun onMediaButtonEvent(mediaButtonIntent: Intent): Boolean {
            val ev = IntentCompat.getParcelableExtra(mediaButtonIntent, Intent.EXTRA_KEY_EVENT, KeyEvent::class.java)
                ?: return super.onMediaButtonEvent(mediaButtonIntent)
            val action = when (ev.keyCode) {
                KeyEvent.KEYCODE_HEADSETHOOK, KeyEvent.KEYCODE_MEDIA_PLAY_PAUSE -> null
                KeyEvent.KEYCODE_MEDIA_PLAY -> ACTION_PLAY
                KeyEvent.KEYCODE_MEDIA_PAUSE, KeyEvent.KEYCODE_MEDIA_STOP -> ACTION_PAUSE
                KeyEvent.KEYCODE_MEDIA_NEXT -> ACTION_GESTURE_NEXT
                KeyEvent.KEYCODE_MEDIA_PREVIOUS -> ACTION_GESTURE_BACK
                else -> return super.onMediaButtonEvent(mediaButtonIntent)
            }
            if (ev.action != KeyEvent.ACTION_DOWN || ev.repeatCount > 0) return true
            if (action != null) {
                handle(action, -1)
            } else {
                mediaClicks++
                mainHandler.removeCallbacks(resolveMediaClicks)
                mainHandler.postDelayed(resolveMediaClicks, MEDIA_CLICK_MS)
            }
            return true
        }

        override fun onPlay() = handle(ACTION_PLAY, -1)
        override fun onPause() = handle(ACTION_PAUSE, -1)
        override fun onStop() = handle(ACTION_PAUSE, -1)
        override fun onSkipToNext() = handle(ACTION_GESTURE_NEXT, -1)
        override fun onSkipToPrevious() = handle(ACTION_GESTURE_BACK, -1)
    }

    /** Une autre application prend le son (Spotify, appel…) : on se met en pause. */
    private val focusListener = AudioManager.OnAudioFocusChangeListener { change ->
        when (change) {
            AudioManager.AUDIOFOCUS_LOSS -> {
                resumeOnFocusGain = false
                if (playing) handle(ACTION_PAUSE, -1)
            }
            AudioManager.AUDIOFOCUS_LOSS_TRANSIENT -> if (playing) {
                resumeOnFocusGain = true
                handle(ACTION_PAUSE, -1)
            }
            AudioManager.AUDIOFOCUS_GAIN -> if (resumeOnFocusGain) {
                resumeOnFocusGain = false
                handle(ACTION_PLAY, -1)
            }
        }
    }

    private val restartLoopRunnable = Runnable { if (playing) playCurrent() }
    private val retryRunnable = Runnable { if (playing) playCurrent() }
    private val idleStopRunnable = Runnable { if (!playing && !armed && clients == 0) stopEverything() }

    private val prefsListener = SharedPreferences.OnSharedPreferenceChangeListener { _, key ->
        when (key) {
            Prefs.K_SENSITIVITY -> {
                val thr = prefs.tapThreshold
                sensorHandler?.post { detector.threshold = thr }
            }
            Prefs.K_SPEED -> applySpeed()
            Prefs.K_CONTENT -> {
                updateNotification()
                notifyState()
            }
            Prefs.K_MODEL, Prefs.K_VOICE, Prefs.K_INSTRUCTIONS, Prefs.K_API_KEY -> {
                errorMessage = null
                if (playing) startPrefetch()
                notifyState()
            }
        }
    }

    // ------------------------------------------------------------------ cycle de vie

    override fun onCreate() {
        super.onCreate()
        instance = this
        prefs = Prefs(this)
        createChannel()
        startInForeground()

        detector = TapDetector(prefs.tapThreshold) { count -> mainHandler.post { onTapSeries(count) } }
        sensorManager = getSystemService(Context.SENSOR_SERVICE) as SensorManager
        accelerometer = sensorManager?.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)
        session = MediaSession(this, "DicteeEnBoucle").also { it.setCallback(sessionCallback, mainHandler) }
        sensorThread = HandlerThread("taps").also { it.start() }
        sensorHandler = Handler(sensorThread!!.looper)
        prefs.sp.registerOnSharedPreferenceChangeListener(prefsListener)
        val filter = IntentFilter().apply {
            addAction(Intent.ACTION_SCREEN_OFF)
            addAction(Intent.ACTION_SCREEN_ON)
        }
        ContextCompat.registerReceiver(this, screenReceiver, filter, ContextCompat.RECEIVER_NOT_EXPORTED)
        screenReceiverRegistered = true
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        startInForeground()
        handle(intent?.action ?: ACTION_ATTACH, intent?.getIntExtra(EXTRA_INDEX, -1) ?: -1)
        return START_NOT_STICKY
    }

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onTaskRemoved(rootIntent: Intent?) {
        if (!playing && !armed) stopEverything()
        super.onTaskRemoved(rootIntent)
    }

    override fun onDestroy() {
        generation++
        prefetchGeneration++
        playing = false
        armed = false
        preparing = false
        mainHandler.removeCallbacks(restartLoopRunnable)
        mainHandler.removeCallbacks(retryRunnable)
        mainHandler.removeCallbacks(idleStopRunnable)
        mainHandler.removeCallbacks(resolveMediaClicks)
        releaseSilence()
        abandonFocus()
        session?.release()
        session = null
        prefs.sp.unregisterOnSharedPreferenceChangeListener(prefsListener)
        if (screenReceiverRegistered) {
            unregisterReceiver(screenReceiver)
            screenReceiverRegistered = false
        }
        unregisterSensor()
        sensorThread?.quitSafely()
        releasePlayer()
        urgentExecutor.shutdownNow()
        prefetchExecutor.shutdownNow()
        releaseWakeLock()
        instance = null
        notifyState()
        super.onDestroy()
    }

    private fun stopEverything() {
        ServiceCompat.stopForeground(this, ServiceCompat.STOP_FOREGROUND_REMOVE)
        stopSelf()
    }

    /** Capteur actif seulement si quelqu'un en a besoin ; arrêt différé du service si inutilisé. */
    fun updateLifecycle() {
        val needed = playing || armed || clients > 0
        if (needed) registerSensor() else unregisterSensor()
        mainHandler.removeCallbacks(idleStopRunnable)
        if (!needed) mainHandler.postDelayed(idleStopRunnable, IDLE_STOP_MS)
    }

    // ------------------------------------------------------------------ commandes

    fun handle(action: String, index: Int) {
        when (action) {
            ACTION_TOGGLE -> if (playing) pause() else play()
            ACTION_PLAY -> play()
            ACTION_PAUSE -> pause()
            ACTION_NEXT -> next()
            ACTION_PREV -> previous()
            ACTION_FIRST -> goTo(0)
            ACTION_GOTO -> if (index >= 0) goTo(index)
            ACTION_GESTURE_NEXT -> gestureNext()
            ACTION_GESTURE_BACK -> gestureBack()
            ACTION_ARM -> arm()
            ACTION_STOP -> stop()
        }
        updateLifecycle()
        updateNotification()
        notifyState()
    }

    private fun partCount(): Int = DocumentStore.get(this).parts.size

    private fun currentIndex(): Int {
        val n = partCount()
        return if (n == 0) 0 else prefs.partIndex.coerceIn(0, n - 1)
    }

    fun play() {
        if (partCount() == 0) return
        if (prefs.apiKey.isBlank()) {
            errorMessage = getString(R.string.error_no_key)
            showToast(errorMessage!!)
            return
        }
        playing = true
        errorMessage = null
        retries = 0
        acquireWakeLock()
        takeMediaButtons()
        playCurrent()
        startPrefetch()
    }

    /**
     * Prépare la lecture sans la lancer : génère la voix à l'avance, coupe Spotify et réserve le
     * bouton ▶︎/⏸ des écouteurs à cette application. Il suffit ensuite d'appuyer sur ▶︎.
     */
    fun arm() {
        if (partCount() == 0) return
        if (prefs.apiKey.isBlank()) {
            errorMessage = getString(R.string.error_no_key)
            showToast(errorMessage!!)
            return
        }
        errorMessage = null
        if (!playing) {
            takeMediaButtons()
            // Android envoie le bouton des écouteurs à la dernière application qui a joué du son :
            // une fraction de seconde de silence suffit pour que ce soit nous, et pas Spotify.
            playSilence()
            startPrefetch(includeCurrent = true)
        }
        showToast(getString(R.string.armed_toast))
    }

    /** Arrête tout et rend les boutons des écouteurs aux autres applications. */
    fun stop() {
        armed = false
        pause()
        releaseSilence()
        abandonFocus()
        session?.isActive = false
        if (clients == 0) {
            stopping = true
            stopEverything()
        }
    }

    /** La session média devient celle qui reçoit le bouton des écouteurs. */
    private fun takeMediaButtons() {
        armed = true
        acquireWakeLock()
        requestFocus()
        session?.isActive = true
        updateSession()
    }

    private fun requestFocus() {
        val am = getSystemService(Context.AUDIO_SERVICE) as AudioManager
        val req = focusRequest ?: AudioFocusRequest.Builder(AudioManager.AUDIOFOCUS_GAIN)
            .setAudioAttributes(mediaAttributes)
            .setOnAudioFocusChangeListener(focusListener, mainHandler)
            .build()
            .also { focusRequest = it }
        am.requestAudioFocus(req)
    }

    private fun abandonFocus() {
        val req = focusRequest ?: return
        (getSystemService(Context.AUDIO_SERVICE) as AudioManager).abandonAudioFocusRequest(req)
        focusRequest = null
        resumeOnFocusGain = false
    }

    private fun playSilence() {
        releaseSilence()
        try {
            val mp = MediaPlayer()
            mp.setAudioAttributes(mediaAttributes)
            mp.setDataSource(silenceFile().path)
            mp.setOnCompletionListener { releaseSilence() }
            mp.prepare()
            mp.start()
            silencePlayer = mp
        } catch (e: Exception) {
            releaseSilence()
        }
    }

    private fun releaseSilence() {
        silencePlayer?.let {
            try {
                it.setOnCompletionListener(null)
                it.stop()
            } catch (e: Exception) {
            }
            it.release()
        }
        silencePlayer = null
    }

    /** Une demi-seconde de silence (WAV 16 bits mono). */
    private fun silenceFile(): File {
        val f = File(cacheDir, "silence.wav")
        if (f.length() > 44) return f
        val rate = 16000
        val dataLen = rate // 0,5 s × 2 octets
        val buf = ByteBuffer.allocate(44 + dataLen).order(ByteOrder.LITTLE_ENDIAN)
        buf.put("RIFF".toByteArray()).putInt(36 + dataLen).put("WAVE".toByteArray())
        buf.put("fmt ".toByteArray()).putInt(16).putShort(1).putShort(1)
            .putInt(rate).putInt(rate * 2).putShort(2).putShort(16)
        buf.put("data".toByteArray()).putInt(dataLen)
        f.writeBytes(buf.array())
        return f
    }

    private fun updateSession() {
        val s = session ?: return
        val actions = PlaybackState.ACTION_PLAY or PlaybackState.ACTION_PAUSE or
            PlaybackState.ACTION_PLAY_PAUSE or PlaybackState.ACTION_SKIP_TO_NEXT or
            PlaybackState.ACTION_SKIP_TO_PREVIOUS or PlaybackState.ACTION_STOP
        s.setPlaybackState(
            PlaybackState.Builder()
                .setActions(actions)
                .setState(
                    if (playing) PlaybackState.STATE_PLAYING else PlaybackState.STATE_PAUSED,
                    PlaybackState.PLAYBACK_POSITION_UNKNOWN, 1f
                )
                .build()
        )
    }

    fun pause() {
        playing = false
        preparing = false
        generation++
        prefetchGeneration++
        mainHandler.removeCallbacks(restartLoopRunnable)
        mainHandler.removeCallbacks(retryRunnable)
        releasePlayer()
        // Prête pour les écouteurs : on garde le téléphone éveillé (taps au dos, bouton ▶︎).
        if (armed) acquireWakeLock() else releaseWakeLock()
    }

    /** Paragraphe suivant (après le dernier : retour au premier, la boucle continue). */
    fun next() {
        val n = partCount()
        if (n == 0) return
        val i = currentIndex()
        if (i >= n - 1) {
            loopNumber++
            goTo(0)
        } else {
            goTo(i + 1)
        }
    }

    fun previous() {
        goTo((currentIndex() - 1).coerceAtLeast(0))
    }

    fun goTo(index: Int) {
        val n = partCount()
        if (n == 0) return
        prefs.partIndex = index.coerceIn(0, n - 1)
        retries = 0
        if (playing) playCurrent()
    }

    // ------------------------------------------------------------------ lecture

    private data class Voice(val model: com.dictee.boucle.core.TtsModel, val voice: String, val instructions: String, val key: String)

    private fun voiceSettings() = Voice(prefs.model, prefs.voice, prefs.instructions, prefs.apiKey)

    /** Lit le paragraphe en cours : depuis le cache, ou après génération. */
    private fun playCurrent() {
        generation++
        val gen = generation
        mainHandler.removeCallbacks(restartLoopRunnable)
        mainHandler.removeCallbacks(retryRunnable)
        releasePlayer()
        val doc = DocumentStore.get(this)
        if (doc.parts.isEmpty()) {
            pause()
            publish()
            return
        }
        val index = currentIndex()
        val text = doc.speechText(index)
        val v = voiceSettings()
        val cached = OpenRouterTts.cacheFile(this, v.model, v.voice, text, v.instructions)
        if (cached.length() > 0) {
            preparing = false
            startPlayer(cached, gen)
            publish()
            return
        }
        preparing = true
        publish()
        val app = applicationContext
        urgentExecutor.execute {
            try {
                val file = OpenRouterTts.audioFile(app, v.key, v.model, v.voice, text, v.instructions)
                mainHandler.post {
                    if (gen == generation && playing) {
                        preparing = false
                        errorMessage = null
                        retries = 0
                        startPlayer(file, gen)
                        publish()
                    }
                }
            } catch (e: TtsException) {
                mainHandler.post { if (gen == generation && playing) onSynthesisError(e) }
            }
        }
    }

    private fun onSynthesisError(e: TtsException) {
        preparing = false
        errorMessage = e.message
        if (e.retryable && retries < MAX_RETRIES) {
            retries++
            mainHandler.postDelayed(retryRunnable, 5000L * retries)
        } else {
            showToast(e.message ?: getString(R.string.error_generic))
            pause()
        }
        publish()
    }

    private fun startPlayer(file: File, gen: Int) {
        try {
            releaseSilence()
            val mp = MediaPlayer()
            mp.setAudioAttributes(mediaAttributes)
            mp.setWakeMode(applicationContext, PowerManager.PARTIAL_WAKE_LOCK)
            mp.setDataSource(file.path)
            mp.setOnCompletionListener { if (gen == generation) onPartFinished() }
            mp.setOnErrorListener { _, _, _ ->
                if (gen == generation) {
                    // Fichier illisible : on le supprime pour le regénérer.
                    file.delete()
                    mainHandler.postDelayed(retryRunnable, 1000)
                }
                true
            }
            mp.prepare()
            player = mp
            mp.start()
            applySpeed()
            acquireWakeLock() // renouvelé régulièrement : la boucle peut durer très longtemps
        } catch (e: Exception) {
            file.delete()
            releasePlayer()
            onSynthesisError(TtsException(getString(R.string.error_audio), true))
        }
    }

    private fun applySpeed() {
        val mp = player ?: return
        try {
            if (mp.isPlaying) mp.playbackParams = PlaybackParams().setSpeed(prefs.speed)
        } catch (e: Exception) {
            // Vitesse non prise en charge par ce téléphone : lecture à vitesse normale.
        }
    }

    /** Fin d'un paragraphe : le suivant enchaîne ; après le dernier, pause puis retour au début. */
    private fun onPartFinished() {
        val n = partCount()
        if (n == 0) {
            pause()
            publish()
            return
        }
        val i = currentIndex()
        if (i < n - 1) {
            prefs.partIndex = i + 1
            playCurrent()
        } else {
            releasePlayer()
            loopNumber++
            prefs.partIndex = 0
            publish()
            mainHandler.postDelayed(restartLoopRunnable, prefs.loopPauseMs.toLong())
        }
    }

    /** Génère à l'avance tous les paragraphes (à partir du suivant), une seule fois chacun. */
    private fun startPrefetch(includeCurrent: Boolean = false) {
        prefetchGeneration++
        val pg = prefetchGeneration
        val doc = DocumentStore.get(this)
        val n = doc.parts.size
        if (n == 0 || (n == 1 && !includeCurrent)) return
        val start = currentIndex()
        val order = ((if (includeCurrent) 0 else 1) until n).map { (start + it) % n }
        val texts = order.map { doc.speechText(it) }
        val v = voiceSettings()
        val app = applicationContext
        prefetchExecutor.execute {
            for (t in texts) {
                if (pg != prefetchGeneration) return@execute
                try {
                    OpenRouterTts.audioFile(app, v.key, v.model, v.voice, t, v.instructions)
                } catch (e: TtsException) {
                    if (!e.retryable) return@execute
                }
            }
        }
    }

    private fun releasePlayer() {
        player?.let {
            try {
                it.setOnCompletionListener(null)
                it.setOnErrorListener(null)
                it.stop()
            } catch (e: Exception) {
            }
            it.release()
        }
        player = null
    }

    /** Position dans le paragraphe en cours (ms d'audio). */
    private fun positionMs(): Long = try {
        player?.currentPosition?.toLong() ?: 0L
    } catch (e: Exception) {
        0L
    }

    private fun publish() {
        updateNotification()
        notifyState()
    }

    // ------------------------------------------------------------------ gestes

    /** Double tap : paragraphe suivant, et la lecture continue (ou reprend) en boucle. */
    fun gestureNext() {
        if (partCount() == 0) return
        next()
        showToast(getString(R.string.toast_next))
        if (!playing) play()
    }

    /**
     * Triple tap, comme Spotify : début du paragraphe en cours, ou paragraphe précédent si la
     * lecture du paragraphe vient de commencer (moins de 3 s). Réglage possible : début du texte.
     */
    fun gestureBack() {
        if (partCount() == 0) return
        if (prefs.tripleGoesToFirst) {
            goTo(0)
            showToast(getString(R.string.toast_first))
        } else {
            val elapsed = if (player != null) (positionMs() / prefs.speed).toLong() else Long.MAX_VALUE
            when (backAction(currentIndex(), elapsed, playing)) {
                BackAction.RESTART_PART -> {
                    if (playing) playCurrent()
                    showToast(getString(R.string.toast_restart))
                }
                BackAction.PREVIOUS_PART -> {
                    previous()
                    showToast(getString(R.string.toast_previous))
                }
            }
        }
        if (!playing) play()
    }

    // ------------------------------------------------------------------ taps au dos

    private fun registerSensor() {
        if (sensorRegistered) return
        val sm = sensorManager ?: return
        val acc = accelerometer ?: return
        val h = sensorHandler ?: return
        h.post { detector.reset() }
        // maxReportLatency = 0 : pas de regroupement des mesures (sinon, écran éteint,
        // certains téléphones les livrent par paquets et le comptage des taps est faussé).
        sensorRegistered = sm.registerListener(this, acc, SensorManager.SENSOR_DELAY_FASTEST, 0, h)
    }

    private fun unregisterSensor() {
        if (!sensorRegistered) return
        sensorManager?.unregisterListener(this)
        sensorRegistered = false
    }

    fun suppressTaps() {
        sensorHandler?.post { detector.suppressForTouch() }
    }

    /** Appelé sur le thread « taps ». */
    override fun onSensorChanged(event: SensorEvent) {
        val tMs = event.timestamp / 1_000_000L
        val level = detector.process(tMs, event.values[2])
        if (calibrating) {
            if (level > levelPeak) levelPeak = level
            val now = SystemClock.uptimeMillis()
            if (now - lastLevelPost >= 40) {
                lastLevelPost = now
                val peak = levelPeak
                val thr = detector.threshold
                levelPeak = 0f
                mainHandler.post { for (l in listeners.toList()) l.onTapLevel(peak, thr) }
            }
        }
    }

    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {}

    private fun onTapSeries(count: Int) {
        for (l in listeners.toList()) l.onTapSeries(count)
        if (calibrating) return
        when (gestureFor(count)) {
            TapGesture.NEXT -> gestureNext()
            TapGesture.BACK -> gestureBack()
            TapGesture.NONE -> return
        }
        updateLifecycle()
        publish()
    }

    // ------------------------------------------------------------------ notification

    private fun createChannel() {
        val channel = NotificationChannel(
            CHANNEL_ID, getString(R.string.channel_name), NotificationManager.IMPORTANCE_LOW
        ).apply {
            description = getString(R.string.channel_desc)
            setShowBadge(false)
        }
        getSystemService(NotificationManager::class.java).createNotificationChannel(channel)
    }

    private fun startInForeground() {
        val type = if (Build.VERSION.SDK_INT >= 29) ServiceInfo.FOREGROUND_SERVICE_TYPE_MEDIA_PLAYBACK else 0
        ServiceCompat.startForeground(this, NOTIF_ID, buildNotification(), type)
    }

    private fun servicePending(action: String, code: Int): PendingIntent {
        val intent = Intent(this, PlayerService::class.java).setAction(action)
        return PendingIntent.getForegroundService(
            this, code, intent, PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )
    }

    /** Texte d'état : « Paragraphe 3 / 12 · lecture n° 2 ». */
    fun statusLine(): String {
        val n = partCount()
        return if (n == 0) getString(R.string.no_parts)
        else getString(R.string.status_format, currentIndex() + 1, n, loopNumber)
    }

    private fun buildNotification(): Notification {
        val doc = DocumentStore.get(this)
        val n = doc.parts.size
        val open = PendingIntent.getActivity(
            this, 0,
            Intent(this, ReaderActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP),
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )
        val detail = when {
            errorMessage != null -> errorMessage!!
            preparing -> getString(R.string.preparing_voice)
            armed && !playing -> getString(R.string.armed_notification)
            n == 0 -> ""
            else -> doc.partText(currentIndex()).replace(Regex("\\s+"), " ")
        }
        return NotificationCompat.Builder(this, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_notification)
            .setContentTitle(statusLine())
            .setContentText(detail)
            .setContentIntent(open)
            .setOnlyAlertOnce(true)
            .setSilent(true)
            .setOngoing(playing || armed)
            .setShowWhen(false)
            .setCategory(NotificationCompat.CATEGORY_TRANSPORT)
            .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
            .setForegroundServiceBehavior(NotificationCompat.FOREGROUND_SERVICE_IMMEDIATE)
            .addAction(R.drawable.ic_previous, getString(R.string.previous), servicePending(ACTION_PREV, 1))
            .addAction(
                if (playing) R.drawable.ic_pause else R.drawable.ic_play,
                getString(if (playing) R.string.pause else R.string.play),
                servicePending(ACTION_TOGGLE, 2)
            )
            .addAction(R.drawable.ic_next, getString(R.string.next), servicePending(ACTION_NEXT, 3))
            .addAction(R.drawable.ic_close, getString(R.string.stop), servicePending(ACTION_STOP, 4))
            .build()
    }

    private fun updateNotification() {
        if (instance == null || stopping) return
        updateSession()
        try {
            NotificationManagerCompat.from(this).notify(NOTIF_ID, buildNotification())
        } catch (e: SecurityException) {
            // Permission de notification refusée : le service continue sans notification visible.
        }
    }

    // ------------------------------------------------------------------ divers

    /** Wake lock non compté : chaque appel le (re)prend pour 4 h, ce qui prolonge son délai. */
    private fun acquireWakeLock() {
        val lock = wakeLock ?: (getSystemService(Context.POWER_SERVICE) as PowerManager)
            .newWakeLock(PowerManager.PARTIAL_WAKE_LOCK, "DicteeEnBoucle:lecture")
            .also {
                it.setReferenceCounted(false)
                wakeLock = it
            }
        lock.acquire(4 * 60 * 60 * 1000L)
    }

    private fun releaseWakeLock() {
        wakeLock?.let { if (it.isHeld) it.release() }
        wakeLock = null
    }

    private fun showToast(text: String) {
        toast?.cancel()
        toast = Toast.makeText(applicationContext, text, Toast.LENGTH_SHORT).also { it.show() }
    }
}
