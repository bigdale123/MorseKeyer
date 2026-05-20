package com.morsekey.app

import android.app.Application
import android.content.Context
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import kotlinx.coroutines.*

class KeyerViewModel(application: Application) : AndroidViewModel(application) {

    companion object {
        const val PREF_FILE = "keyer_prefs"
        const val PREF_WPM = "wpm"
        const val PREF_TONE = "tone_hz"
        const val PREF_DIT_KEY = "dit_keycode"
        const val PREF_DAH_KEY = "dah_keycode"
        const val DEFAULT_WPM = 15
        const val DEFAULT_TONE = 700
    }

    private val prefs = application.getSharedPreferences(PREF_FILE, Context.MODE_PRIVATE)

    private val _wpm = MutableLiveData(prefs.getInt(PREF_WPM, DEFAULT_WPM))
    val wpm: LiveData<Int> = _wpm

    private val _toneHz = MutableLiveData(prefs.getInt(PREF_TONE, DEFAULT_TONE))
    val toneHz: LiveData<Int> = _toneHz

    private val _keyMapping = MutableLiveData(
        KeyMapping(
            ditKeyCode = prefs.getInt(PREF_DIT_KEY, android.view.KeyEvent.KEYCODE_CTRL_LEFT),
            dahKeyCode = prefs.getInt(PREF_DAH_KEY, android.view.KeyEvent.KEYCODE_CTRL_RIGHT)
        )
    )
    val keyMapping: LiveData<KeyMapping> = _keyMapping

    private val _keyerState = MutableLiveData(IambicKeyer.KeyerState.IDLE)
    val keyerState: LiveData<IambicKeyer.KeyerState> = _keyerState

    private val _decodedText = MutableLiveData("")
    val decodedText: LiveData<String> = _decodedText

    private val _currentSymbol = MutableLiveData("")
    val currentSymbol: LiveData<String> = _currentSymbol

    private val decoder = MorseDecoder()
    private val scope = CoroutineScope(Dispatchers.Main + SupervisorJob())
    private var charTimerJob: Job? = null
    private var wordTimerJob: Job? = null

    val keyer = IambicKeyer(
        wpm = _wpm.value!!,
        toneHz = _toneHz.value!!
    ) { state ->
        _keyerState.postValue(state)

        when (state) {
            IambicKeyer.KeyerState.SENDING_DIT -> {
                resetTimers()
                decoder.addDit()
                _currentSymbol.postValue(decoder.getCurrentSymbol())
            }
            IambicKeyer.KeyerState.SENDING_DAH -> {
                resetTimers()
                decoder.addDah()
                _currentSymbol.postValue(decoder.getCurrentSymbol())
            }
            IambicKeyer.KeyerState.IDLE -> {
                // Only start char timer if we actually have a symbol in progress
                if (decoder.getCurrentSymbol().isNotEmpty()) {
                    startCharTimer()
                }
            }
        }
    }

    private fun resetTimers() {
        charTimerJob?.cancel()
        wordTimerJob?.cancel()
    }

    private fun startCharTimer() {
        charTimerJob?.cancel()
        wordTimerJob?.cancel()
        val unitMs = (1200.0 / (_wpm.value ?: DEFAULT_WPM)).toLong()

        charTimerJob = scope.launch {
            // Wait 3 units total from last element end
            // Keyer already inserted 1 unit gap, so wait 2 more
            delay(unitMs * 2)
            android.util.Log.d("KEYER", "char timer fired → committing '${decoder.getCurrentSymbol()}'")
            val ch = decoder.commitCharacter()
            android.util.Log.d("KEYER", "committed → ch=$ch text='${decoder.getDecodedText()}'")
            if (ch != null) {
                _decodedText.value = decoder.getDecodedText()
                _currentSymbol.value = ""
            }


            wordTimerJob = launch {
                // Wait 4 more units for 7-unit word gap total
                delay(unitMs * 4)
                if (decoder.commitWord()) {
                    _decodedText.value = decoder.getDecodedText()
                }
            }
        }
    }

    fun setWpm(value: Int) {
        _wpm.value = value
        keyer.setWpm(value)
        prefs.edit().putInt(PREF_WPM, value).apply()
    }

    fun setTone(value: Int) {
        _toneHz.value = value
        keyer.setTone(value)
        prefs.edit().putInt(PREF_TONE, value).apply()
    }

    fun setDitKey(keyCode: Int) {
        val current = _keyMapping.value!!
        val updated = current.copy(ditKeyCode = keyCode)
        _keyMapping.value = updated
        prefs.edit().putInt(PREF_DIT_KEY, keyCode).apply()
    }

    fun setDahKey(keyCode: Int) {
        val current = _keyMapping.value!!
        val updated = current.copy(dahKeyCode = keyCode)
        _keyMapping.value = updated
        prefs.edit().putInt(PREF_DAH_KEY, keyCode).apply()
    }

    fun clearDecodedText() {
        decoder.clear()
        _decodedText.value = ""
        _currentSymbol.value = ""
    }

    override fun onCleared() {
        super.onCleared()
        keyer.release()
        scope.cancel()
    }
}
