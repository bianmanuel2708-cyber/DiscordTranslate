package com.discordtranslate

import android.app.Activity
import android.app.AlertDialog
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.provider.Settings
import android.view.Gravity
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView

class MainActivity : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(28, 36, 28, 36)
        }
        layout.addView(TextView(this).apply {
            text = "Discord Translate\n\nTraduce al español el texto visible de Discord cuando tocas la burbuja."
            textSize = 18f
            gravity = Gravity.CENTER
        })
        layout.addView(Button(this).apply {
            text = "Activar accesibilidad"
            setOnClickListener { showAccessibilityDisclosure() }
        })
        layout.addView(Button(this).apply {
            text = "Permitir ventana flotante"
            setOnClickListener {
                if (!Settings.canDrawOverlays(this@MainActivity)) {
                    startActivity(Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION, Uri.parse("package:$packageName")))
                }
            }
        })
        setContentView(layout)
    }

    private fun showAccessibilityDisclosure() {
        AlertDialog.Builder(this)
            .setTitle("Uso del servicio de accesibilidad")
            .setMessage(
                "Discord Translate utiliza Accesibilidad únicamente para leer el texto que Android muestra en Discord y que puedas solicitar su traducción. " +
                "El texto detectado se mantiene temporalmente en memoria para traducirlo; esta app no lo guarda en un historial ni lo envía a un servidor propio. " +
                "El componente de traducción de Google ML Kit puede descargar el modelo de idioma. " +
                "Activa el servicio solo si estás de acuerdo."
            )
            .setNegativeButton("Cancelar", null)
            .setPositiveButton("Continuar") { _, _ ->
                startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS))
            }
            .show()
    }
}
