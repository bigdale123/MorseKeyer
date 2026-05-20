package com.morsekey.app

import android.content.Intent
import android.os.Bundle
import android.view.KeyEvent
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import com.morsekey.app.databinding.ActivityMainBinding

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private val vm: KeyerViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        vm.keyer.start()

        // Keyer state → LED indicators
        vm.keyerState.observe(this) { state ->
            val isDit = state == IambicKeyer.KeyerState.SENDING_DIT
            val isDah = state == IambicKeyer.KeyerState.SENDING_DAH
            binding.ditIndicator.alpha = if (isDit) 1f else 0.15f
            binding.dahIndicator.alpha = if (isDah) 1f else 0.15f
        }

        // Decoded text display
        vm.decodedText.observe(this) { text ->
            binding.decodedTextView.text = text.ifEmpty { getString(R.string.decoded_placeholder) }
        }

        vm.currentSymbol.observe(this) { sym ->
            binding.currentSymbolView.text = sym
        }

        // WPM display
        vm.wpm.observe(this) { wpm ->
            binding.wpmValue.text = wpm.toString()
        }

        // Tone display
        vm.toneHz.observe(this) { hz ->
            binding.toneValue.text = getString(R.string.hz_format, hz)
        }

        // Key mapping display
        vm.keyMapping.observe(this) { mapping ->
            binding.ditKeyLabel.text = KeyMapping.keyName(mapping.ditKeyCode)
            binding.dahKeyLabel.text = KeyMapping.keyName(mapping.dahKeyCode)
        }

        // On-screen touch paddles
        binding.ditPaddle.setOnTouchListener { _, event ->
            when (event.action) {
                android.view.MotionEvent.ACTION_DOWN -> vm.keyer.ditPressed = true
                android.view.MotionEvent.ACTION_UP,
                android.view.MotionEvent.ACTION_CANCEL -> vm.keyer.ditPressed = false
            }
            true
        }

        binding.dahPaddle.setOnTouchListener { _, event ->
            when (event.action) {
                android.view.MotionEvent.ACTION_DOWN -> vm.keyer.dahPressed = true
                android.view.MotionEvent.ACTION_UP,
                android.view.MotionEvent.ACTION_CANCEL -> vm.keyer.dahPressed = false
            }
            true
        }

        binding.clearButton.setOnClickListener { vm.clearDecodedText() }

        binding.settingsButton.setOnClickListener {
            startActivity(Intent(this, SettingsActivity::class.java))
        }
    }

    override fun onKeyDown(keyCode: Int, event: KeyEvent): Boolean {
        android.util.Log.d("VBAND", "keyCode=$keyCode source=${event.source}")

        val mapping = vm.keyMapping.value ?: return super.onKeyDown(keyCode, event)
        return when {
            mapping.isDit(keyCode) -> { vm.keyer.ditPressed = true; true }
            mapping.isDah(keyCode) -> { vm.keyer.dahPressed = true; true }
            else -> super.onKeyDown(keyCode, event)
        }
    }

    override fun onKeyUp(keyCode: Int, event: KeyEvent): Boolean {
        val mapping = vm.keyMapping.value ?: return super.onKeyUp(keyCode, event)
        return when {
            mapping.isDit(keyCode) -> { vm.keyer.ditPressed = false; true }
            mapping.isDah(keyCode) -> { vm.keyer.dahPressed = false; true }
            else -> super.onKeyUp(keyCode, event)
        }
    }

    override fun onPause() {
        super.onPause()
        // Release paddles when app goes to background
        vm.keyer.ditPressed = false
        vm.keyer.dahPressed = false
    }

}
