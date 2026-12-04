package com.jarvis.assistant

import android.Manifest
import android.app.Activity
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Bundle
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import android.speech.tts.TextToSpeech
import android.view.Gravity
import android.view.View
import android.widget.*
import org.json.JSONArray
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.text.SimpleDateFormat
import java.util.*

class MainActivity : Activity(), TextToSpeech.OnInitListener {
    private lateinit var status: TextView
    private lateinit var conversation: TextView
    private lateinit var input: EditText
    private lateinit var tts: TextToSpeech
    private var recognizer: SpeechRecognizer? = null
    private var voiceLanguage = "en-PK"
    private val prefs by lazy { getSharedPreferences("jarvis", MODE_PRIVATE) }
    private val navy = 0xFF06111F.toInt()
    private val cyan = 0xFF36D9FF.toInt()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        tts = TextToSpeech(this, this)
        buildUi()
        if (checkSelfPermission(Manifest.permission.RECORD_AUDIO) != PackageManager.PERMISSION_GRANTED)
            requestPermissions(arrayOf(Manifest.permission.RECORD_AUDIO), 41)
        greet()
    }

    private fun buildUi() {
        val base = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER_HORIZONTAL
            setPadding(22, 32, 22, 20)
            setBackgroundColor(navy)
        }
        val title = TextView(this).apply {
            text = "J.A.R.V.I.S"
            textSize = 30f; letterSpacing = .22f; gravity = Gravity.CENTER
            setTextColor(cyan)
        }
        val sub = TextView(this).apply {
            text = "PERSONAL AI • ENGLISH / اردو"
            textSize = 11f; gravity = Gravity.CENTER; setTextColor(0xFF9DB8CA.toInt())
        }
        val orb = TextView(this).apply {
            text = "◉"; textSize = 82f; gravity = Gravity.CENTER
            setTextColor(cyan); setPadding(0, 14, 0, 0)
        }
        status = TextView(this).apply {
            text = "SYSTEM ONLINE"; textSize = 12f; gravity = Gravity.CENTER
            setTextColor(0xFF70F0C0.toInt()); setPadding(0, 4, 0, 14)
        }
        conversation = TextView(this).apply {
            text = "JARVIS: Hello. How can I help you?\nJARVIS: السلام علیکم، میں آپ کی کیا مدد کر سکتا ہوں؟"
            textSize = 15f; setTextColor(0xFFE7F4FF.toInt()); setPadding(14, 14, 14, 14)
            setBackgroundColor(0xFF102337.toInt())
        }
        val scroll = ScrollView(this).apply { addView(conversation) }
        input = EditText(this).apply {
            hint = "Ask JARVIS / یہاں لکھیں"; setHintTextColor(0xFF7893A8.toInt())
            setTextColor(-1); setSingleLine(true)
        }
        val row = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL; gravity = Gravity.CENTER }
        val send = Button(this).apply { text = "SEND"; setOnClickListener { handle(input.text.toString()); input.text.clear() } }
        val mic = Button(this).apply { text = "🎙 TALK"; setOnClickListener { listen() } }
        val lang = Button(this).apply {
            text = "EN"
            setOnClickListener {
                voiceLanguage = if (voiceLanguage == "en-PK") "ur-PK" else "en-PK"
                text = if (voiceLanguage == "en-PK") "EN" else "اردو"
                status.text = if (voiceLanguage == "en-PK") "VOICE: ENGLISH" else "VOICE: URDU"
            }
        }
        row.addView(lang, LinearLayout.LayoutParams(0, -2, .75f))
        row.addView(mic, LinearLayout.LayoutParams(0, -2, 1.2f))
        row.addView(send, LinearLayout.LayoutParams(0, -2, 1f))
        val settings = Button(this).apply {
            text = "AI SETTINGS"
            setOnClickListener { configureAi() }
        }
        base.addView(title); base.addView(sub); base.addView(orb); base.addView(status)
        base.addView(scroll, LinearLayout.LayoutParams(-1, 0, 1f))
        base.addView(input, LinearLayout.LayoutParams(-1, -2))
        base.addView(row); base.addView(settings)
        setContentView(base)
    }

    private fun greet() { status.text = "READY • TAP TALK TO SPEAK" }

    private fun listen() {
        if (!SpeechRecognizer.isRecognitionAvailable(this)) { say("Speech recognition is not available on this phone."); return }
        if (checkSelfPermission(Manifest.permission.RECORD_AUDIO) != PackageManager.PERMISSION_GRANTED) {
            requestPermissions(arrayOf(Manifest.permission.RECORD_AUDIO), 41); return
        }
        recognizer?.destroy()
        recognizer = SpeechRecognizer.createSpeechRecognizer(this)
        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            putExtra(RecognizerIntent.EXTRA_LANGUAGE, voiceLanguage)
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_PREFERENCE, voiceLanguage)
            putExtra(RecognizerIntent.EXTRA_PROMPT, "Speak to JARVIS / بولیں")
        }
        recognizer?.setRecognitionListener(object : android.speech.RecognitionListener {
            override fun onReadyForSpeech(params: Bundle?) { status.text = "LISTENING..." }
            override fun onBeginningOfSpeech() {}
            override fun onRmsChanged(rmsdB: Float) {}
            override fun onBufferReceived(buffer: ByteArray?) {}
            override fun onEndOfSpeech() { status.text = "THINKING..." }
            override fun onError(error: Int) { status.text = "READY • TRY AGAIN" }
            override fun onResults(results: Bundle?) {
                val words = results?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)?.firstOrNull().orEmpty()
                input.setText(words); handle(words)
            }
            override fun onPartialResults(partialResults: Bundle?) {}
            override fun onEvent(eventType: Int, params: Bundle?) {}
        })
        recognizer?.startListening(intent)
    }

    private fun handle(raw: String) {
        val q = raw.trim()
        if (q.isEmpty()) return
        addLine("YOU", q)
        val s = q.lowercase(Locale.ROOT)
        when {
            s.contains("time") || q.contains("وقت") -> reply("The time is " + SimpleDateFormat("hh:mm a", Locale.getDefault()).format(Date()))
            s.contains("date") || q.contains("تاریخ") || q.contains("آج") -> reply("Today is " + SimpleDateFormat("EEEE, dd MMMM yyyy", Locale.getDefault()).format(Date()))
            s.contains("open whatsapp") || q.contains("واٹس ایپ کھولو") -> launch("com.whatsapp", "WhatsApp")
            s.contains("open youtube") || q.contains("یوٹیوب کھولو") -> launch("com.google.android.youtube", "YouTube")
            s.contains("open chrome") || q.contains("کروم کھولو") -> launch("com.android.chrome", "Chrome")
            s.startsWith("search ") || q.startsWith("سرچ ") -> {
                val term = q.substringAfter(" ").trim()
                startActivity(Intent(Intent.ACTION_VIEW, android.net.Uri.parse("https://www.google.com/search?q=" + android.net.Uri.encode(term))))
                reply("Searching the internet now.")
            }
            else -> askAi(q)
        }
    }

    private fun launch(pkg: String, label: String) {
        val i = packageManager.getLaunchIntentForPackage(pkg)
        if (i != null) { startActivity(i); reply("Opening $label.") } else reply("$label is not installed.")
    }

    private fun askAi(q: String) {
        val key = prefs.getString("api_key", "").orEmpty()
        if (key.isBlank()) {
            reply("AI connection is not configured yet. Tap AI Settings and add your API key. You can still use phone commands.")
            return
        }
        status.text = "JARVIS IS THINKING..."
        Thread {
            try {
                val url = URL("https://api.openai.com/v1/chat/completions")
                val conn = url.openConnection() as HttpURLConnection
                conn.requestMethod = "POST"; conn.connectTimeout = 20000; conn.readTimeout = 30000
                conn.setRequestProperty("Authorization", "Bearer $key")
                conn.setRequestProperty("Content-Type", "application/json")
                conn.doOutput = true
                val body = JSONObject().put("model", "gpt-4o-mini").put("messages", JSONArray()
                    .put(JSONObject().put("role", "system").put("content", "You are JARVIS, a helpful Android voice assistant. Reply naturally in English or Urdu matching the user's language."))
                    .put(JSONObject().put("role", "user").put("content", q))).toString()
                conn.outputStream.use { it.write(body.toByteArray(Charsets.UTF_8)) }
                val stream = if (conn.responseCode in 200..299) conn.inputStream else conn.errorStream
                val result = stream.bufferedReader().use { it.readText() }
                val answer = JSONObject(result).optJSONArray("choices")?.optJSONObject(0)?.optJSONObject("message")?.optString("content")
                    ?: "I couldn't get a response. Please check your API settings."
                runOnUiThread { reply(answer) }
                conn.disconnect()
            } catch (e: Exception) { runOnUiThread { reply("Connection problem. Please check your internet and API key.") } }
        }.start()
    }

    private fun configureAi() {
        val box = EditText(this).apply {
            hint = "OpenAI API key (starts with sk-)"
            setText(prefs.getString("api_key", ""))
        }
        AlertDialogBuilder.show(this, box) {
            prefs.edit().putString("api_key", box.text.toString().trim()).apply()
            say("AI settings saved.")
        }
    }

    private fun reply(message: String) { addLine("JARVIS", message); speak(message); status.text = "READY" }
    private fun addLine(who: String, message: String) {
        conversation.append("\n\n$who: $message")
        (conversation.parent as? ScrollView)?.post { (conversation.parent as ScrollView).fullScroll(View.FOCUS_DOWN) }
    }
    private fun speak(message: String) {
        if (!::tts.isInitialized) return
        val lang = if (message.any { it in '\u0600'..'\u06FF' }) Locale("ur", "PK") else Locale.US
        val result = tts.setLanguage(lang)
        if (result == TextToSpeech.LANG_MISSING_DATA || result == TextToSpeech.LANG_NOT_SUPPORTED) tts.language = Locale.US
        tts.speak(message, TextToSpeech.QUEUE_FLUSH, null, "jarvis_reply")
    }
    private fun say(message: String) = reply(message)
    override fun onInit(statusCode: Int) { if (statusCode == TextToSpeech.SUCCESS) tts.language = Locale.US }
    override fun onDestroy() { recognizer?.destroy(); if (::tts.isInitialized) tts.shutdown(); super.onDestroy() }
}

private object AlertDialogBuilder {
    fun show(activity: Activity, input: EditText, save: () -> Unit) {
        android.app.AlertDialog.Builder(activity)
            .setTitle("Connect JARVIS AI")
            .setMessage("Paste your OpenAI API key. It is stored on this phone. API usage may cost money.")
            .setView(input)
            .setPositiveButton("Save") { _, _ -> save() }
            .setNegativeButton("Cancel", null).show()
    }
}
