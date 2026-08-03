package com.jorge.runcoach.wear

/**
 * Lógica pura do coach — sem dependência de Android, fácil de testar com JUnit.
 *
 * Compara o pace atual com a zona-alvo e decide se deve avisar.
 * Aplica um intervalo mínimo entre avisos pra não virar papagaio.
 */
class CoachEngine(
    /** Pace alvo mínimo em segundos por km (mais rápido que isso => desacelerar). Ex: 330 = 5:30/km */
    var targetPaceMinSecPerKm: Int = 330,
    /** Pace alvo máximo em segundos por km (mais lento que isso => acelerar). Ex: 360 = 6:00/km */
    var targetPaceMaxSecPerKm: Int = 360,
    /** Intervalo mínimo entre avisos, em ms */
    private val minIntervalMs: Long = 20_000,
) {
    enum class Advice { SPEED_UP, SLOW_DOWN, ON_PACE }

    private var lastAdviceAt: Long = 0
    private var lastAdvice: Advice? = null

    /**
     * @param speedMetersPerSec velocidade atual vinda do Health Services
     * @param nowMs relógio atual (injetável pra teste)
     * @return conselho a anunciar, ou null se não deve falar nada agora
     */
    fun evaluate(speedMetersPerSec: Double, nowMs: Long = System.currentTimeMillis()): Advice? {
        if (speedMetersPerSec < 0.5) return null // parado ou GPS ruim, ignora

        val paceSecPerKm = (1000.0 / speedMetersPerSec).toInt()
        val advice = when {
            paceSecPerKm > targetPaceMaxSecPerKm -> Advice.SPEED_UP
            paceSecPerKm < targetPaceMinSecPerKm -> Advice.SLOW_DOWN
            else -> Advice.ON_PACE
        }

        // Só fala "no ritmo" quando acabou de voltar pra zona
        if (advice == Advice.ON_PACE && lastAdvice == Advice.ON_PACE) return null

        if (nowMs - lastAdviceAt < minIntervalMs) return null

        lastAdviceAt = nowMs
        lastAdvice = advice
        return advice
    }
}
