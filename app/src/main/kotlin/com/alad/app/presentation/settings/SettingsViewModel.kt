package com.alad.app.presentation.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.alad.app.data.repository.UserPreferencesRepository
import android.util.Log
import kotlinx.coroutines.CoroutineExceptionHandler
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

class SettingsViewModel(private val repository: UserPreferencesRepository) : ViewModel() {
    private val exceptionHandler = CoroutineExceptionHandler { _, throwable ->
        Log.e("SettingsViewModel", "Unhandled coroutine error", throwable)
    }

    private val _userApiKey = MutableStateFlow("")
    val userApiKey: StateFlow<String> = _userApiKey.asStateFlow()

    private val _volumeRatio = MutableStateFlow(1.0f)
    val volumeRatio: StateFlow<Float> = _volumeRatio.asStateFlow()

    private val _originalVolume = MutableStateFlow(0.30f)
    val originalVolume: StateFlow<Float> = _originalVolume.asStateFlow()

    private val _voicePersona = MutableStateFlow("Puck")
    val voicePersona: StateFlow<String> = _voicePersona.asStateFlow()

    private val _dubbingMode = MutableStateFlow(UserPreferencesRepository.MODE_HYBRID)
    val dubbingMode: StateFlow<String> = _dubbingMode.asStateFlow()

    private val _showDualSubtitles = MutableStateFlow(true)
    val showDualSubtitles: StateFlow<Boolean> = _showDualSubtitles.asStateFlow()
    private val _subtitleDelayMs = MutableStateFlow(0)
    val subtitleDelayMs: StateFlow<Int> = _subtitleDelayMs.asStateFlow()
    private val _overlayScale = MutableStateFlow(1f)
    val overlayScale: StateFlow<Float> = _overlayScale.asStateFlow()
    private val _subtitleFontSp = MutableStateFlow(15f)
    val subtitleFontSp: StateFlow<Float> = _subtitleFontSp.asStateFlow()
    private val _subtitleLines = MutableStateFlow(3)
    val subtitleLines: StateFlow<Int> = _subtitleLines.asStateFlow()
    private val _textAlpha = MutableStateFlow(1f)
    val textAlpha: StateFlow<Float> = _textAlpha.asStateFlow()
    private val _backgroundAlpha = MutableStateFlow(0.95f)
    val backgroundAlpha: StateFlow<Float> = _backgroundAlpha.asStateFlow()
    private val _displayMode = MutableStateFlow("TRANSLATION")
    val displayMode: StateFlow<String> = _displayMode.asStateFlow()

    init {
        viewModelScope.launch(exceptionHandler) {
            try {
                _userApiKey.value = repository.apiKeyFlow.first()
                _volumeRatio.value = repository.volumeRatioFlow.first()
                _originalVolume.value = repository.originalVolumeFlow.first()
                _voicePersona.value = repository.voicePersonaFlow.first()
                _dubbingMode.value = repository.dubbingModeFlow.first()
                _showDualSubtitles.value = repository.showDualSubtitlesFlow.first()
                _subtitleDelayMs.value = repository.subtitleDelayMsFlow.first()
                _overlayScale.value = repository.overlayScaleFlow.first()
                _subtitleFontSp.value = repository.subtitleFontSpFlow.first()
                _subtitleLines.value = repository.subtitleLinesFlow.first()
                _textAlpha.value = repository.textAlphaFlow.first()
                _backgroundAlpha.value = repository.backgroundAlphaFlow.first()
                _displayMode.value = repository.subtitleDisplayModeFlow.first()
            } catch (e: Exception) {
                Log.e("SettingsViewModel", "Failed to load preferences", e)
            }
        }
    }

    fun updateApiKey(key: String) {
        _userApiKey.value = key
        viewModelScope.launch(exceptionHandler) {
            repository.updateApiKey(key)
        }
    }

    fun updateVoicePersona(voice: String) {
        _voicePersona.value = voice
        viewModelScope.launch(exceptionHandler) {
            repository.updateVoicePersona(voice)
        }
    }

    fun updateDubbingMode(mode: String) {
        _dubbingMode.value = mode
        viewModelScope.launch(exceptionHandler) {
            repository.updateDubbingMode(mode)
        }
    }

    fun updateShowDualSubtitles(show: Boolean) {
        _showDualSubtitles.value = show
        viewModelScope.launch(exceptionHandler) {
            repository.updateShowDualSubtitles(show)
            com.alad.app.data.repository.DubbingSessionRepository.setShowDualSubtitles(show)
        }
    }


    fun updateSubtitleDelayMs(v: Int) { _subtitleDelayMs.value = v; viewModelScope.launch(exceptionHandler) { repository.updateSubtitleDelayMs(v) } }
    fun updateOverlayScale(v: Float) { _overlayScale.value = v; viewModelScope.launch(exceptionHandler) { repository.updateOverlayScale(v) } }
    fun updateSubtitleFontSp(v: Float) { _subtitleFontSp.value = v; viewModelScope.launch(exceptionHandler) { repository.updateSubtitleFontSp(v) } }
    fun updateSubtitleLines(v: Int) { _subtitleLines.value = v; viewModelScope.launch(exceptionHandler) { repository.updateSubtitleLines(v) } }
    fun updateTextAlpha(v: Float) { _textAlpha.value = v; viewModelScope.launch(exceptionHandler) { repository.updateTextAlpha(v) } }
    fun updateBackgroundAlpha(v: Float) { _backgroundAlpha.value = v; viewModelScope.launch(exceptionHandler) { repository.updateBackgroundAlpha(v) } }
    fun updateDisplayMode(v: String) { _displayMode.value = v; viewModelScope.launch(exceptionHandler) { repository.updateSubtitleDisplayMode(v) } }

    fun saveSettings() {
        viewModelScope.launch(exceptionHandler) {
            try {
                repository.updateApiKey(_userApiKey.value)
                repository.updateVoicePersona(_voicePersona.value)
                repository.updateDubbingMode(_dubbingMode.value)
                repository.updateShowDualSubtitles(_showDualSubtitles.value)
            } catch (e: Exception) {
                Log.e("SettingsViewModel", "Failed to save preferences", e)
            }
        }
    }
}

class SettingsViewModelFactory(private val repository: UserPreferencesRepository) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(SettingsViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return SettingsViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
