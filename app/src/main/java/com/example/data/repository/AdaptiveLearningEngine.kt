package com.example.data.repository

import com.example.data.model.CameraMode
import com.example.data.model.GenerativeStyle
import com.example.data.model.SceneTag
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.Calendar

data class UserHabitsProfile(
    val nightShotCount: Int = 18,
    val dayShotCount: Int = 42,
    val preferredIso: Int = 160,
    val preferredEv: Float = -0.3f,
    val topStyle: GenerativeStyle = GenerativeStyle.MATRIX_GOLD,
    val autoNightModeRecommended: Boolean = true,
    val totalCapturesLearned: Int = 60,
    val currentRecommendation: String = "Modo Noche Neuronal pre-cargado por horario habitual (19:00 - 23:00)"
)

class AdaptiveLearningEngine {
    private val _habitsProfile = MutableStateFlow(UserHabitsProfile())
    val habitsProfile: StateFlow<UserHabitsProfile> = _habitsProfile.asStateFlow()

    init {
        evaluateCurrentContext()
    }

    fun evaluateCurrentContext() {
        val hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
        val isNightTime = hour >= 19 || hour < 6

        val currentRec = if (isNightTime) {
            "Horario nocturno detectado ($hour:00 h). Sensibilidad ISO ajustada a 400 y Modo Noche Neuronal listo."
        } else {
            "Luz diurna detectada ($hour:00 h). Optimización de Alto Rango Dinámico y reducción de reflejos activa."
        }

        _habitsProfile.value = _habitsProfile.value.copy(
            autoNightModeRecommended = isNightTime,
            currentRecommendation = currentRec
        )
    }

    fun recordCapture(
        scene: SceneTag,
        style: GenerativeStyle,
        iso: Int,
        ev: Float,
        mode: CameraMode
    ) {
        val current = _habitsProfile.value
        val hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
        val isNight = hour >= 19 || hour < 6

        val newNightCount = if (isNight) current.nightShotCount + 1 else current.nightShotCount
        val newDayCount = if (!isNight) current.dayShotCount + 1 else current.dayShotCount
        val total = current.totalCapturesLearned + 1

        // Exponential moving average for preferred ISO and EV
        val updatedIso = ((current.preferredIso * 4 + iso) / 5)
        val updatedEv = ((current.preferredEv * 4 + ev) / 5f)

        _habitsProfile.value = current.copy(
            nightShotCount = newNightCount,
            dayShotCount = newDayCount,
            preferredIso = updatedIso,
            preferredEv = (updatedEv * 10).toInt() / 10f,
            topStyle = style,
            totalCapturesLearned = total,
            currentRecommendation = "Preferencia aprendida: Estilo ${style.title} con ISO $updatedIso sugerido."
        )
    }

    fun getSuggestedPresetForTime(): Pair<CameraMode, Int> {
        val hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
        return if (hour >= 19 || hour < 6) {
            Pair(CameraMode.NOCHE_AI, 400)
        } else {
            Pair(CameraMode.FOTO, 100)
        }
    }
}
