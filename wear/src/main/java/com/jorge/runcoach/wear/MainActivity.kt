package com.jorge.runcoach.wear

import android.Manifest
import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.LinearLayout

/**
 * UI mínima no relógio: um botão iniciar/parar.
 * (Troque por Compose for Wear OS quando quiser caprichar.)
 */
class MainActivity : Activity() {

    private var running = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        requestPermissions(
            arrayOf(
                Manifest.permission.BODY_SENSORS,
                Manifest.permission.ACCESS_FINE_LOCATION,
                Manifest.permission.POST_NOTIFICATIONS,
            ),
            0
        )

        val button = Button(this).apply {
            text = "Iniciar corrida"
            setOnClickListener {
                running = !running
                val intent = Intent(this@MainActivity, RunTrackingService::class.java)
                if (running) {
                    startForegroundService(intent)
                    text = "Parar"
                } else {
                    stopService(intent)
                    text = "Iniciar corrida"
                }
            }
        }

        setContentView(LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(48, 96, 48, 48)
            addView(button)
        })
    }
}
