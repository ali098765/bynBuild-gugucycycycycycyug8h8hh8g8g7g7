package com.alad.app.data.repository

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.*
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map

val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "alad_settings")

class UserPreferencesRepository(private val context: Context) {

    companion object {
        val WS_URL = stringPreferencesKey("ws_url")
        val API_KEY = stringPreferencesKey("api_key")
        val SOURCE_LANG = stringPreferencesKey("source_lang")
        val TARGET_LANG = stringPreferencesKey("target_lang")
        val TARGET_DIALECT = stringPreferencesKey("target_dialect")
        val VOLUME_RATIO = floatPreferencesKey("volume_ratio") // Dubbing volume
        val IS_DUBBING_MUTED = booleanPreferencesKey("is_dubbing_muted")
        val ORIGINAL_VOLUME = floatPreferencesKey("original_volume")
        val IS_ORIGINAL_MUTED = booleanPreferencesKey("is_original_muted")
        val VOICE_PERSONA = stringPreferencesKey("voice_persona")
        val DUBBING_MODE = stringPreferencesKey("dubbing_mode")
        val SHOW_DUAL_SUBTITLES = booleanPreferencesKey("show_dual_subtitles")
        val SUBTITLE_DELAY_MS = intPreferencesKey("subtitle_delay_ms")
        val OVERLAY_SCALE = floatPreferencesKey("overlay_scale")
        val SUBTITLE_FONT_SP = floatPreferencesKey("subtitle_font_sp")
        val SUBTITLE_LINES = intPreferencesKey("subtitle_lines")
        val TEXT_ALPHA = floatPreferencesKey("text_alpha")
        val BACKGROUND_ALPHA = floatPreferencesKey("background_alpha")
        val SUBTITLE_DISPLAY_MODE = stringPreferencesKey("subtitle_display_mode")

        const val MODE_HYBRID = "HYBRID"               // Voice dubbing + Live subtitles
        const val MODE_AUDIO_ONLY = "AUDIO_ONLY"       // Voice dubbing only
        const val MODE_SUBTITLE_ONLY = "SUBTITLE_ONLY" // Live subtitles only (silent mode)

        // Gemini voices with feminine voice characteristics
        val AVAILABLE_VOICES = listOf("Aoede", "Kore")
    }

    val wsUrlFlow: Flow<String> = context.dataStore.data.map { it[WS_URL] ?: "ws://192.168.1.100:8000/ws/dub" }.distinctUntilChanged()
    val apiKeyFlow: Flow<String> = context.dataStore.data.map { it[API_KEY] ?: "" }.distinctUntilChanged()
    val sourceLangFlow: Flow<String> = context.dataStore.data.map { it[SOURCE_LANG] ?: "en" }.distinctUntilChanged()
    val targetLangFlow: Flow<String> = context.dataStore.data.map { it[TARGET_LANG] ?: "fa" }.distinctUntilChanged()
    val targetDialectFlow: Flow<String> = context.dataStore.data.map { it[TARGET_DIALECT] ?: "" }.distinctUntilChanged()
    val volumeRatioFlow: Flow<Float> = context.dataStore.data.map { it[VOLUME_RATIO] ?: 1.0f }.distinctUntilChanged()
    val isDubbingMutedFlow: Flow<Boolean> = context.dataStore.data.map { it[IS_DUBBING_MUTED] ?: false }.distinctUntilChanged()
    val originalVolumeFlow: Flow<Float> = context.dataStore.data.map { it[ORIGINAL_VOLUME] ?: 0.30f }.distinctUntilChanged()
    val isOriginalMutedFlow: Flow<Boolean> = context.dataStore.data.map { it[IS_ORIGINAL_MUTED] ?: false }.distinctUntilChanged()
    val voicePersonaFlow: Flow<String> = context.dataStore.data.map { stored -> stored[VOICE_PERSONA]?.takeIf { it in AVAILABLE_VOICES } ?: "Kore" }.distinctUntilChanged()
    val dubbingModeFlow: Flow<String> = context.dataStore.data.map { it[DUBBING_MODE] ?: MODE_HYBRID }.distinctUntilChanged()
    val showDualSubtitlesFlow: Flow<Boolean> = context.dataStore.data.map { it[SHOW_DUAL_SUBTITLES] ?: true }.distinctUntilChanged()
    val subtitleDelayMsFlow: Flow<Int> = context.dataStore.data.map { it[SUBTITLE_DELAY_MS] ?: 0 }.distinctUntilChanged()
    val overlayScaleFlow: Flow<Float> = context.dataStore.data.map { it[OVERLAY_SCALE] ?: 1f }.distinctUntilChanged()
    val subtitleFontSpFlow: Flow<Float> = context.dataStore.data.map { it[SUBTITLE_FONT_SP] ?: 15f }.distinctUntilChanged()
    val subtitleLinesFlow: Flow<Int> = context.dataStore.data.map { it[SUBTITLE_LINES] ?: 3 }.distinctUntilChanged()
    val textAlphaFlow: Flow<Float> = context.dataStore.data.map { it[TEXT_ALPHA] ?: 1f }.distinctUntilChanged()
    val backgroundAlphaFlow: Flow<Float> = context.dataStore.data.map { it[BACKGROUND_ALPHA] ?: 0.95f }.distinctUntilChanged()
    val subtitleDisplayModeFlow: Flow<String> = context.dataStore.data.map { it[SUBTITLE_DISPLAY_MODE] ?: "TRANSLATION" }.distinctUntilChanged()

    suspend fun updateWsUrl(url: String) { context.dataStore.edit { it[WS_URL] = url } }
    suspend fun updateApiKey(key: String) { context.dataStore.edit { it[API_KEY] = key } }
    suspend fun updateSourceLang(lang: String) { context.dataStore.edit { it[SOURCE_LANG] = lang } }
    suspend fun updateTargetLang(lang: String) { context.dataStore.edit { it[TARGET_LANG] = lang } }
    suspend fun updateTargetDialect(dialect: String) { context.dataStore.edit { it[TARGET_DIALECT] = dialect } }
    suspend fun updateVolumeRatio(ratio: Float) { context.dataStore.edit { it[VOLUME_RATIO] = ratio } }
    suspend fun updateDubbingMuted(muted: Boolean) { context.dataStore.edit { it[IS_DUBBING_MUTED] = muted } }
    suspend fun updateOriginalVolume(volume: Float) { context.dataStore.edit { it[ORIGINAL_VOLUME] = volume } }
    suspend fun updateOriginalMuted(muted: Boolean) { context.dataStore.edit { it[IS_ORIGINAL_MUTED] = muted } }
    suspend fun updateVoicePersona(voice: String) { context.dataStore.edit { it[VOICE_PERSONA] = voice } }
    suspend fun updateDubbingMode(mode: String) { context.dataStore.edit { it[DUBBING_MODE] = mode } }
    suspend fun updateShowDualSubtitles(show: Boolean) { context.dataStore.edit { it[SHOW_DUAL_SUBTITLES] = show } }
    suspend fun updateSubtitleDelayMs(value: Int) { context.dataStore.edit { it[SUBTITLE_DELAY_MS] = value.coerceIn(0, 5000) } }
    suspend fun updateOverlayScale(value: Float) { context.dataStore.edit { it[OVERLAY_SCALE] = value.coerceIn(0.7f, 1.6f) } }
    suspend fun updateSubtitleFontSp(value: Float) { context.dataStore.edit { it[SUBTITLE_FONT_SP] = value.coerceIn(10f, 30f) } }
    suspend fun updateSubtitleLines(value: Int) { context.dataStore.edit { it[SUBTITLE_LINES] = value.coerceIn(1, 8) } }
    suspend fun updateTextAlpha(value: Float) { context.dataStore.edit { it[TEXT_ALPHA] = value.coerceIn(0.2f, 1f) } }
    suspend fun updateBackgroundAlpha(value: Float) { context.dataStore.edit { it[BACKGROUND_ALPHA] = value.coerceIn(0.1f, 1f) } }
    suspend fun updateSubtitleDisplayMode(value: String) { context.dataStore.edit { it[SUBTITLE_DISPLAY_MODE] = value } }
}
