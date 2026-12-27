package com.elman.jarvis

import android.app.*
import android.content.Intent
import android.os.*
import android.speech.*
import android.content.Context
import android.speech.tts.TextToSpeech
import java.util.Locale

class JarvisService : Service(), TextToSpeech.OnInitListener {
    private val channel = "jarvis_listener"
    private var recognizer: SpeechRecognizer? = null
    private var tts: TextToSpeech? = null
    private val handler = Handler(Looper.getMainLooper())
    private var commandMode = false
    private var ready = false

    override fun onCreate() {
        super.onCreate()
        createChannel()
        val notification = Notification.Builder(this, channel)
            .setContentTitle("JARVIS فعال است")
            .setContentText("برای بیدارکردن بگو: جارویس")
            .setSmallIcon(android.R.drawable.ic_btn_speak_now)
            .setOngoing(true).build()
        startForeground(41, notification)
        tts = TextToSpeech(this, this)
        if (SpeechRecognizer.isRecognitionAvailable(this)) listen()
    }
    override fun onInit(status: Int) {
        if (status == TextToSpeech.SUCCESS) {
            tts?.language = Locale("fa", "IR")
            ready = true
        }
    }
    private fun listen() {
        handler.postDelayed({
            try {
                recognizer?.destroy()
                recognizer = SpeechRecognizer.createSpeechRecognizer(this)
                recognizer?.setRecognitionListener(object : RecognitionListener {
                    override fun onReadyForSpeech(params: Bundle?) {}
                    override fun onBeginningOfSpeech() {}
                    override fun onRmsChanged(rmsdB: Float) {}
                    override fun onBufferReceived(buffer: ByteArray?) {}
                    override fun onEndOfSpeech() {}
                    override fun onError(error: Int) { listen() }
                    override fun onResults(results: Bundle?) { handle(results); }
                    override fun onPartialResults(partialResults: Bundle?) { handle(partialResults) }
                    override fun onEvent(eventType: Int, params: Bundle?) {}
                })
                val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                    putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
                    putExtra(RecognizerIntent.EXTRA_LANGUAGE, "fa-IR")
                    putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, true)
                    putExtra(RecognizerIntent.EXTRA_MAX_RESULTS, 3)
                }
                recognizer?.startListening(intent)
            } catch (_: Exception) { listen() }
        }, 500)
    }
    private fun handle(bundle: Bundle?) {
        val texts = bundle?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION) ?: return
        val heard = texts.joinToString(" ").lowercase(Locale.ROOT)
        if (!commandMode && (heard.contains("جارویس") || heard.contains("jarvis"))) {
            commandMode = true
            tts?.speak("بله، گوش می‌کنم", TextToSpeech.QUEUE_FLUSH, null, "wake")
            handler.removeCallbacksAndMessages(null)
            handler.postDelayed({
                commandMode = false
                listen()
            }, 10_000)
            listen()
        } else if (commandMode && !heard.isBlank()) {
            tts?.speak("فرمان دریافت شد", TextToSpeech.QUEUE_FLUSH, null, "ack")
            commandMode = false
            handler.removeCallbacksAndMessages(null)
            listen()
        }
    }
    private fun createChannel() {
        if (Build.VERSION.SDK_INT >= 26) {
            val c = NotificationChannel(channel, "JARVIS voice service", NotificationManager.IMPORTANCE_LOW)
            getSystemService(NotificationManager::class.java).createNotificationChannel(c)
        }
    }
    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int = START_STICKY
    override fun onDestroy() {
        handler.removeCallbacksAndMessages(null)
        recognizer?.destroy()
        tts?.shutdown()
        super.onDestroy()
    }
    override fun onBind(intent: Intent?) = null
}
