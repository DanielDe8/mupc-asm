import Util.escapeOrNull
import kotlin.system.exitProcess

object Lexer {
    var keywords = mapOf<String, TokenType>(
        "db" to TokenType.DefineByte,
        "dw" to TokenType.DefineWord,
        "org" to TokenType.Origin,

        "a" to TokenType.Register,
        "b" to TokenType.Register,
        "c" to TokenType.Register,
        "d" to TokenType.Register,
    )

    init {
        Instructions.array.forEach {
            keywords += Pair(it.mnemonic.lowercase(), TokenType.Instruction)
        }
    }

    fun tokenize(sourceCode: String): Array<Token> {
        val src = sourceCode.toCollection(ArrayList())
        val eat: () -> String = { src.removeAt(0).toString() }

        val tokens = arrayListOf<Token>()

        while (src.isNotEmpty()) {
            when (src[0]) {
                ',' -> tokens += Token(TokenType.Comma, eat())
                '.' -> {
                    eat()
                    var label = ""

                    while (src.isNotEmpty() && (src[0].isLetter() || src[0] == '_')) {
                        label += eat()
                    }

                    tokens += Token(TokenType.Label, label)
                }
                ':' -> {
                    eat()
                    var ref = ""

                    while (src.isNotEmpty() && (src[0].isLetter() || src[0] == '_')) {
                        ref += eat()
                    }

                    tokens += Token(TokenType.LabelReference, ref)
                }
                '\'' -> {
                    eat()

                    var char = eat()
                    if (char == "\\") {
                        char = (escapeOrNull(eat()[0]) ?: error("Error: incorrect escape")).toString()
                    }

                    tokens += Token(TokenType.CharLiteral, char)

                    if (eat() != "'") {
                        System.err.println("Error: incorrect character literal")
                        exitProcess(1)
                    }
                }
                '"' -> {
                    eat()
                    var literal = ""

                    while (src.isNotEmpty() && src[0] != '"' && literal.getOrNull(0) != '\\') {
                        literal += eat()
                    }

                    if (src.isEmpty()) {
                        System.err.println("Error: expecting \"")
                        exitProcess(1)
                    }
                    eat()

                    tokens += Token(TokenType.StringLiteral, literal)
                }
                ';' -> {
                    while (src.isNotEmpty() && src[0] != '\n') {
                        eat()
                    }
                }
                else -> {
                    if (src[0].isDigit()) {
                        var i = 0
                        var number = ""

                        while (
                            src.isNotEmpty() && (src[0].isDigit() || (i == 1 && (src[0] == 'b' || src[0] == 'x')) || (i > 1 && (
                                src[0] == 'a' ||
                                src[0] == 'b' ||
                                src[0] == 'c' ||
                                src[0] == 'd' ||
                                src[0] == 'e' ||
                                src[0] == 'f'
                            )))
                        ) {
                            i++

                            number += eat()
                        }

                        tokens += Token(TokenType.NumericLiteral, number)
                    } else if (src[0].isLetter()) {
                        var identifier = ""

                        while (src.isNotEmpty() && src[0].isLetter()) {
                            identifier += eat()
                        }

                        tokens += Token(keywords.getOrElse(identifier) {
                            System.err.println("Error: unresolved reference: $identifier")
                            exitProcess(1)
                        }, identifier)
                    } else if (src[0] == ' ' || src[0] == '\n' || src[0] == '\t') {
                        eat()
                    } else {
                        System.err.println("Error: unexpected character: ${src[0]}")
                        exitProcess(1)
                    }
                }
            }
        }

        tokens += Token(TokenType.EOF, "EOF")

        return tokens.toTypedArray()
    }

    data class Token(val type: TokenType, val value: String)

    enum class TokenType {
        DefineByte,
        DefineWord,
        Origin,
        Register,
        Instruction,

        Label,
        LabelReference,

        StringLiteral,
        CharLiteral,
        NumericLiteral,

        Comma,

        EOF,
    }
}