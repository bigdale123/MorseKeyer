package com.morsekey.app

/**
 * Decodes a stream of dit/dah elements into characters and words.
 * Called after each element is sent, and after timeouts.
 */
class MorseDecoder {

    private val table = mapOf(
        ".-"    to 'A', "-..."  to 'B', "-.-."  to 'C', "-.."   to 'D',
        "."     to 'E', "..-."  to 'F', "--."   to 'G', "...."  to 'H',
        ".."    to 'I', ".---"  to 'J', "-.-"   to 'K', ".-.."  to 'L',
        "--"    to 'M', "-."    to 'N', "---"   to 'O', ".--."  to 'P',
        "--.-"  to 'Q', ".-."   to 'R', "..."   to 'S', "-"     to 'T',
        "..-"   to 'U', "...-"  to 'V', ".--"   to 'W', "-..-"  to 'X',
        "-.--"  to 'Y', "--.."  to 'Z',
        "-----" to '0', ".----" to '1', "..---" to '2', "...--" to '3',
        "....-" to '4', "....." to '5', "-...." to '6', "--..." to '7',
        "---.." to '8', "----." to '9',
        ".-.-.-" to '.', "--..--" to ',', "..--.." to '?',
        ".----." to '\'', "-.-.--" to '!', "-..-."  to '/',
        "-.--." to '(', "-.--.-" to ')', ".-..."  to '&',
        "---..." to ':', "-.-.-." to ';', "-...-"  to '=',
        ".-.-." to '+', "-....-" to '-', "..--.-" to '_',
        ".-..-." to '"', "...-..-" to '$', ".--.-." to '@',
        "...---..." to ' ' // SOS → space as special
    )

    private val currentSymbol = StringBuilder()
    private val decodedText = StringBuilder()

    fun addDit() { currentSymbol.append('.') }
    fun addDah() { currentSymbol.append('-') }

    /** Call when inter-character gap detected (3 units of silence) */
    fun commitCharacter(): Char? {
        if (currentSymbol.isEmpty()) return null
        val sym = currentSymbol.toString()
        currentSymbol.clear()
        val ch = table[sym] ?: '?'
        decodedText.append(ch)
        return ch
    }

    /** Call when inter-word gap detected (7 units of silence) */
    fun commitWord(): Boolean {
        commitCharacter()
        if (decodedText.isNotEmpty() && decodedText.last() != ' ') {
            decodedText.append(' ')
            return true
        }
        return false
    }

    fun getCurrentSymbol(): String = currentSymbol.toString()
    fun getDecodedText(): String = decodedText.toString()

    fun clear() {
        currentSymbol.clear()
        decodedText.clear()
    }

    fun clearCurrentSymbol() {
        currentSymbol.clear()
    }
}
