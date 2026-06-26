package com.tomatoclock.app.ui.components

import android.app.Application
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.*

data class TimerState(
    val remainingSeconds: Int = 25 * 60,
    val totalSeconds: Int = 25 * 60,
    val isRunning: Boolean = false,
    val isBreak: Boolean = false,
    val completedSessions: Int = 0,
)

class TimerViewModel(application: Application) : AndroidViewModel(application) {

    companion object {
        const val WORK_SECONDS = 25 * 60
        const val SHORT_BREAK_SECONDS = 5 * 60
        const val LONG_BREAK_SECONDS = 15 * 60
        const val SESSIONS_BEFORE_LONG = 4
    }

    private val _state = MutableStateFlow(TimerState())
    val state: StateFlow<TimerState> = _state.asStateFlow()

    private var timerJob: Job? = null
    private val vibrator: Vibrator by lazy {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            val manager = getApplication<Application>()
                .getSystemService(VibratorManager::class.java)
            manager.defaultVibrator
        } else {
            @Suppress("DEPRECATION")
            getApplication<Application>()
                .getSystemService(android.content.Context.VIBRATOR_SERVICE) as Vibrator
        }
    }

    fun toggleTimer() {
        val s = _state.value
        if (s.isRunning) pause() else start()
    }

    fun reset() {
        timerJob?.cancel()
        _state.update {
            TimerState(
                remainingSeconds = WORK_SECONDS,
                totalSeconds = WORK_SECONDS,
            )
        }
    }

    fun setPreset(minutes: Int) {
        timerJob?.cancel()
        val seconds = minutes * 60
        _state.update {
            TimerState(
                remainingSeconds = seconds,
                totalSeconds = seconds,
            )
        }
    }

    private fun start() {
        _state.update { it.copy(isRunning = true) }
        timerJob = viewModelScope.launch {
            while (isActive) {
                delay(1000L)
                val current = _state.value
                if (current.remainingSeconds <= 1) {
                    timerFinished()
                    return@launch
                }
                _state.update { it.copy(remainingSeconds = it.remainingSeconds - 1) }
            }
        }
    }

    private fun pause() {
        timerJob?.cancel()
        _state.update { it.copy(isRunning = false) }
    }

    private fun timerFinished() {
        _state.update { it.copy(isRunning = false) }
        vibrate()

        val current = _state.value
        if (current.isBreak) {
            _state.update {
                it.copy(
                    isBreak = false,
                    remainingSeconds = WORK_SECONDS,
                    totalSeconds = WORK_SECONDS,
                )
            }
        } else {
            val newSessions = current.completedSessions + 1
            _state.update {
                it.copy(
                    isBreak = true,
                    completedSessions = newSessions,
                    remainingSeconds = if (newSessions % SESSIONS_BEFORE_LONG == 0) LONG_BREAK_SECONDS else SHORT_BREAK_SECONDS,
                    totalSeconds = if (newSessions % SESSIONS_BEFORE_LONG == 0) LONG_BREAK_SECONDS else SHORT_BREAK_SECONDS,
                )
            }
        }
    }

    private fun vibrate() {
        try {
            val pattern = if (_state.value.isBreak) {
                // break → work: gentle
                longArrayOf(0, 100, 50, 100, 50, 300)
            } else {
                // work → break: more noticeable
                longArrayOf(0, 200, 80, 200, 80, 500)
            }
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                val effect = VibrationEffect.createWaveform(pattern, -1)
                vibrator.vibrate(effect)
            } else {
                @Suppress("DEPRECATION")
                vibrator.vibrate(pattern, -1)
            }
        } catch (_: Exception) {}
    }

    override fun onCleared() {
        super.onCleared()
        timerJob?.cancel()
    }
}