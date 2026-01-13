object Util {
    fun stringToInt(str: String): Int {
        return if (str.startsWith("0b")) str.substringAfter("0b").toInt(2)
        else if (str.startsWith("0x")) str.substringAfter("0x").toInt(16)
        else str.toInt()
    }

    fun regToInt(reg: Char) = when (reg) {
        'a' -> 0
        'b' -> 1
        'c' -> 2
        'd' -> 3
        else -> error("THIS SHOULD NEVER HAPPEN: wrong register char")
    }

    fun strToInt(str: String): Int {
        return if (str.getOrNull(1) == 'x') {
            str.substring(2).toInt(16)
        } else if (str.getOrNull(1) == 'b') {
            str.substring(2).toInt(2)
        } else {
            str.toInt(10)
        }
    }

    fun escapeOrNull(char: Char) = when (char) {
        'n' -> '\n'
        't' -> '\t'
        'r' -> '\r'
        'b' -> '\b'
        else -> null
    }
}