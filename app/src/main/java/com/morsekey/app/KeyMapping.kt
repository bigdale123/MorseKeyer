package com.morsekey.app

import android.view.KeyEvent

/**
 * Maps Android keycodes to dit/dah paddle functions.
 *
 * Default mapping uses Left Ctrl → dit, Right Ctrl → dah,
 * which works well with external USB/Bluetooth keyboards.
 */
data class KeyMapping(
    val ditKeyCode: Int = KeyEvent.KEYCODE_CTRL_LEFT,
    val dahKeyCode: Int = KeyEvent.KEYCODE_CTRL_RIGHT
) {
    fun isDit(keyCode: Int) = keyCode == ditKeyCode
    fun isDah(keyCode: Int) = keyCode == dahKeyCode

    companion object {
        /** Human-readable name for a keycode */
        fun keyName(keyCode: Int): String {
            return when (keyCode) {
                KeyEvent.KEYCODE_CTRL_LEFT   -> "Left Ctrl"
                KeyEvent.KEYCODE_CTRL_RIGHT  -> "Right Ctrl"
                KeyEvent.KEYCODE_ALT_LEFT    -> "Left Alt"
                KeyEvent.KEYCODE_ALT_RIGHT   -> "Right Alt"
                KeyEvent.KEYCODE_SHIFT_LEFT  -> "Left Shift"
                KeyEvent.KEYCODE_SHIFT_RIGHT -> "Right Shift"
                KeyEvent.KEYCODE_SPACE       -> "Space"
                KeyEvent.KEYCODE_Z           -> "Z"
                KeyEvent.KEYCODE_X           -> "X"
                KeyEvent.KEYCODE_C           -> "C"
                KeyEvent.KEYCODE_V           -> "V"
                KeyEvent.KEYCODE_PERIOD      -> "."
                KeyEvent.KEYCODE_COMMA       -> ","
                KeyEvent.KEYCODE_SLASH       -> "/"
                KeyEvent.KEYCODE_TAB         -> "Tab"
                KeyEvent.KEYCODE_GRAVE       -> "`"
                KeyEvent.KEYCODE_MINUS       -> "-"
                KeyEvent.KEYCODE_EQUALS      -> "="
                KeyEvent.KEYCODE_LEFT_BRACKET  -> "["
                KeyEvent.KEYCODE_RIGHT_BRACKET -> "]"
                KeyEvent.KEYCODE_BACKSLASH   -> "\\"
                KeyEvent.KEYCODE_SEMICOLON   -> ";"
                KeyEvent.KEYCODE_APOSTROPHE  -> "'"
                KeyEvent.KEYCODE_BUTTON_L1   -> "Button L1"
                KeyEvent.KEYCODE_BUTTON_R1   -> "Button R1"
                KeyEvent.KEYCODE_BUTTON_L2   -> "Button L2"
                KeyEvent.KEYCODE_BUTTON_R2   -> "Button R2"
                KeyEvent.KEYCODE_BUTTON_A    -> "Button A"
                KeyEvent.KEYCODE_BUTTON_B    -> "Button B"
                KeyEvent.KEYCODE_DPAD_LEFT   -> "D-Pad Left"
                KeyEvent.KEYCODE_DPAD_RIGHT  -> "D-Pad Right"
                KeyEvent.KEYCODE_VOLUME_UP   -> "Vol Up"
                KeyEvent.KEYCODE_VOLUME_DOWN -> "Vol Down"
                KeyEvent.KEYCODE_UNKNOWN     -> "(not set)"
                else -> KeyEvent.keyCodeToString(keyCode)
                    .removePrefix("KEYCODE_")
                    .replace('_', ' ')
                    .lowercase()
                    .replaceFirstChar { it.uppercase() }
            }
        }

        /** Keycodes that are safe/useful to assign as paddle keys */
        val ASSIGNABLE_KEYCODES = listOf(
            KeyEvent.KEYCODE_CTRL_LEFT,
            KeyEvent.KEYCODE_CTRL_RIGHT,
            KeyEvent.KEYCODE_ALT_LEFT,
            KeyEvent.KEYCODE_ALT_RIGHT,
            KeyEvent.KEYCODE_SHIFT_LEFT,
            KeyEvent.KEYCODE_SHIFT_RIGHT,
            KeyEvent.KEYCODE_SPACE,
            KeyEvent.KEYCODE_Z,
            KeyEvent.KEYCODE_X,
            KeyEvent.KEYCODE_C,
            KeyEvent.KEYCODE_V,
            KeyEvent.KEYCODE_PERIOD,
            KeyEvent.KEYCODE_COMMA,
            KeyEvent.KEYCODE_SLASH,
            KeyEvent.KEYCODE_TAB,
            KeyEvent.KEYCODE_GRAVE,
            KeyEvent.KEYCODE_MINUS,
            KeyEvent.KEYCODE_EQUALS,
            KeyEvent.KEYCODE_SEMICOLON,
            KeyEvent.KEYCODE_APOSTROPHE,
            KeyEvent.KEYCODE_LEFT_BRACKET,
            KeyEvent.KEYCODE_RIGHT_BRACKET,
            KeyEvent.KEYCODE_BACKSLASH,
            KeyEvent.KEYCODE_BUTTON_L1,
            KeyEvent.KEYCODE_BUTTON_R1,
            KeyEvent.KEYCODE_BUTTON_L2,
            KeyEvent.KEYCODE_BUTTON_R2,
            KeyEvent.KEYCODE_BUTTON_A,
            KeyEvent.KEYCODE_BUTTON_B,
            KeyEvent.KEYCODE_DPAD_LEFT,
            KeyEvent.KEYCODE_DPAD_RIGHT,
            KeyEvent.KEYCODE_VOLUME_UP,
            KeyEvent.KEYCODE_VOLUME_DOWN,
        )
    }
}
