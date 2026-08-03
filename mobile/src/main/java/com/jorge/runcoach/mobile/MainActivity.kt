package com.jorge.runcoach.mobile

import android.app.Activity
import android.os.Bundle
import android.widget.TextView

/**
 * Por enquanto só uma tela informativa.
 * Próximo passo: tela de configuração das zonas de pace/FC,
 * sincronizada com o relógio via DataClient.
 */
class MainActivity : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(TextView(this).apply {
            text = "RunCoach\n\nInicie a corrida pelo relógio.\nOs avisos de ritmo saem por aqui, no áudio do celular."
            setPadding(64, 128, 64, 64)
            textSize = 18f
        })
    }
}
