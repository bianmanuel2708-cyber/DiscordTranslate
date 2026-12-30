package com.discordtranslate

import android.accessibilityservice.AccessibilityService
import android.graphics.PixelFormat
import android.os.Build
import android.view.Gravity
import android.view.WindowManager
import android.view.accessibility.AccessibilityEvent
import android.view.accessibility.AccessibilityNodeInfo
import android.widget.Button
import android.widget.Toast
import com.google.mlkit.nl.translate.TranslateLanguage
import com.google.mlkit.nl.translate.Translation
import com.google.mlkit.nl.translate.TranslatorOptions

class TranslationAccessibilityService : AccessibilityService() {
    private lateinit var wm: WindowManager
    private var bubble: Button? = null
    @Volatile private var latestText: String = ""

    override fun onServiceConnected() {
        super.onServiceConnected()
        wm = getSystemService(WINDOW_SERVICE) as WindowManager
        val b = Button(this).apply {
            text = "ES"
            textSize = 13f
            setOnClickListener { translateLatest() }
        }
        val type = if (Build.VERSION.SDK_INT >= 26) WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
                   else WindowManager.LayoutParams.TYPE_PHONE
        val params = WindowManager.LayoutParams(
            WindowManager.LayoutParams.WRAP_CONTENT, WindowManager.LayoutParams.WRAP_CONTENT,
            type, WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
            PixelFormat.TRANSLUCENT
        ).apply { gravity = Gravity.END or Gravity.CENTER_VERTICAL; x = 12; y = 0 }
        try { wm.addView(b, params); bubble = b } catch (_: Exception) { }
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        if (event?.packageName?.toString() != "com.discord" && event?.packageName?.toString() != "com.discord.mobile") return
        val root = rootInActiveWindow ?: return
        val found = mutableListOf<String>()
        collectText(root, found, 0)
        latestText = found.lastOrNull { it.length in 3..1200 && it.any(Char::isLetter) } ?: latestText
    }

    private fun collectText(node: AccessibilityNodeInfo?, out: MutableList<String>, depth: Int) {
        if (node == null || depth > 35) return
        node.text?.toString()?.trim()?.takeIf { it.isNotEmpty() }?.let(out::add)
        for (i in 0 until node.childCount) collectText(node.getChild(i), out, depth + 1)
    }

    private fun translateLatest() {
        val text = latestText
        if (text.isBlank()) {
            Toast.makeText(this, "No se detectó texto visible. Desplázate por Discord e inténtalo otra vez.", Toast.LENGTH_LONG).show()
            return
        }
        val options = TranslatorOptions.Builder().setSourceLanguage(TranslateLanguage.ENGLISH)
            .setTargetLanguage(TranslateLanguage.SPANISH).build()
        val translator = Translation.getClient(options)
        translator.downloadModelIfNeeded().addOnSuccessListener {
            translator.translate(text).addOnSuccessListener { result ->
                Toast.makeText(this, result, Toast.LENGTH_LONG).show()
                translator.close()
            }.addOnFailureListener {
                Toast.makeText(this, "No se pudo traducir este texto.", Toast.LENGTH_LONG).show()
                translator.close()
            }
        }.addOnFailureListener {
            Toast.makeText(this, "No se pudo descargar el modelo de traducción.", Toast.LENGTH_LONG).show()
            translator.close()
        }
    }

    override fun onInterrupt() {}
    override fun onDestroy() {
        bubble?.let { try { wm.removeView(it) } catch (_: Exception) {} }
        bubble = null
        super.onDestroy()
    }
}
