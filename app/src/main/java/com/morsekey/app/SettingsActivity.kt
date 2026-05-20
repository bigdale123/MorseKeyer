package com.morsekey.app

import android.app.AlertDialog
import android.os.Bundle
import android.view.KeyEvent
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.activity.viewModels
import com.morsekey.app.databinding.ActivitySettingsBinding

class SettingsActivity : AppCompatActivity() {

    private lateinit var binding: ActivitySettingsBinding
    private val vm: KeyerViewModel by viewModels()

    private var pendingAssignment: String? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivitySettingsBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.backButton.setOnClickListener { finish() }

        // ── WPM slider ────────────────────────────────────────────────────
        binding.wpmSlider.value = vm.wpm.value!!.toFloat()
        binding.wpmSlider.addOnChangeListener { _, value, fromUser ->
            if (fromUser) vm.setWpm(value.toInt())
        }
        vm.wpm.observe(this) { binding.wpmLabel.text = getString(R.string.wpm_label, it) }

        // ── Tone slider ───────────────────────────────────────────────────
        binding.toneSlider.value = vm.toneHz.value!!.toFloat()
        binding.toneSlider.addOnChangeListener { _, value, fromUser ->
            if (fromUser) vm.setTone(value.toInt())
        }
        vm.toneHz.observe(this) { binding.toneLabel.text = getString(R.string.tone_label, it) }

        // ── Key mapping buttons ───────────────────────────────────────────
        vm.keyMapping.observe(this) { mapping ->
            binding.ditKeyButton.text = KeyMapping.keyName(mapping.ditKeyCode)
            binding.dahKeyButton.text = KeyMapping.keyName(mapping.dahKeyCode)
        }

        binding.ditKeyButton.setOnClickListener { startKeyCapture("dit") }
        binding.dahKeyButton.setOnClickListener { startKeyCapture("dah") }

        // ── Preset buttons ────────────────────────────────────────────────
        binding.presetSlowButton.setOnClickListener  { applyPreset(10, 600) }
        binding.presetMedButton.setOnClickListener   { applyPreset(20, 700) }
        binding.presetFastButton.setOnClickListener  { applyPreset(30, 800) }

        // ── Morse reference toggle ────────────────────────────────────────
        binding.morseReferenceHeader.setOnClickListener {
            val vis = binding.morseReferenceTable.visibility
            binding.morseReferenceTable.visibility =
                if (vis == android.view.View.VISIBLE) android.view.View.GONE
                else android.view.View.VISIBLE
        }
    }

    private fun applyPreset(wpm: Int, tone: Int) {
        vm.setWpm(wpm)
        vm.setTone(tone)
        binding.wpmSlider.value = wpm.toFloat()
        binding.toneSlider.value = tone.toFloat()
    }

    private fun startKeyCapture(paddle: String) {
        pendingAssignment = paddle
        val paddleName = if (paddle == "dit") "Dit (•)" else "Dah (—)"
        AlertDialog.Builder(this)
            .setTitle("Assign $paddleName Key")
            .setMessage("Press the key you want to use for $paddleName.\n\nAny hardware key will be captured.")
            .setNegativeButton("Cancel") { _, _ -> pendingAssignment = null }
            .show()
    }

    override fun onKeyDown(keyCode: Int, event: KeyEvent): Boolean {
        val pending = pendingAssignment ?: return super.onKeyDown(keyCode, event)

        // Block some keys from being assigned
        val blocked = setOf(
            KeyEvent.KEYCODE_BACK, KeyEvent.KEYCODE_HOME,
            KeyEvent.KEYCODE_MENU, KeyEvent.KEYCODE_POWER
        )
        if (keyCode in blocked) return super.onKeyDown(keyCode, event)

        // Dismiss any open dialog
        pendingAssignment = null

        val name = KeyMapping.keyName(keyCode)
        val mapping = vm.keyMapping.value!!

        // Prevent both paddles from sharing the same key
        if (pending == "dit" && keyCode == mapping.dahKeyCode) {
            Toast.makeText(this, "That key is already assigned to Dah", Toast.LENGTH_SHORT).show()
            return true
        }
        if (pending == "dah" && keyCode == mapping.ditKeyCode) {
            Toast.makeText(this, "That key is already assigned to Dit", Toast.LENGTH_SHORT).show()
            return true
        }

        when (pending) {
            "dit" -> { vm.setDitKey(keyCode); Toast.makeText(this, "Dit → $name", Toast.LENGTH_SHORT).show() }
            "dah" -> { vm.setDahKey(keyCode); Toast.makeText(this, "Dah → $name", Toast.LENGTH_SHORT).show() }
        }
        return true
    }
}
