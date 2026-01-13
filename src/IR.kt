import kotlin.system.exitProcess

object IR {
    fun generateIR(tokenArray: Array<Lexer.Token>): ArrayList<Node> {
        val tokens = tokenArray.toCollection(ArrayList())
        fun eat(): Lexer.Token { return tokens.removeAt(0) }
        fun eatOrNull(): Lexer.Token? { return if (tokens[0].type == Lexer.TokenType.Register) eat() else null }
        val out = arrayListOf<Node>()

        while (tokens[0].type != Lexer.TokenType.EOF) {
            when (tokens[0].type) {
                Lexer.TokenType.Instruction -> {
                    val mnemonic = eat()
                    val r1 = eatOrNull()
                    var r2: Lexer.Token? = null

                    if (tokens[0].type == Lexer.TokenType.Comma && r1 != null) {
                        eat() // comma
                        r2 = eatOrNull()
                    }

                    out += Instruction(mnemonic.value, r1?.value[0], r2?.value[0])
                }
                Lexer.TokenType.DefineByte -> {
                    eat() // db
                    eat().apply { // data
                        if (this.type != Lexer.TokenType.NumericLiteral && this.type != Lexer.TokenType.StringLiteral && this.type != Lexer.TokenType.CharLiteral) {
                            System.err.println("Error: expected data, found \"${this.type}\"")
                            exitProcess(1)
                        }
                        out += Data(this.value, this.type, let {
                            return@let when (this.type) {
                                Lexer.TokenType.NumericLiteral -> 1
                                Lexer.TokenType.CharLiteral -> 1
                                Lexer.TokenType.StringLiteral -> this.value.length
                                else -> error("THIS SHOULD NEVER HAPPEN: if (this.type != literals) { error }")
                            }
                        })
                    }
                }
                Lexer.TokenType.DefineWord -> {
                    eat() // dw
                    eat().apply {
                        if (this.type != Lexer.TokenType.NumericLiteral) {
                            System.err.println("Error: expected numeric data, found \"${this.type}\"")
                            exitProcess(1)
                        }
                        out += Data(this.value, Lexer.TokenType.NumericLiteral, 2)
                    }
                }
                Lexer.TokenType.Label -> out += Label(eat().value)
                Lexer.TokenType.LabelReference -> out += LabelReference(eat().value)
                Lexer.TokenType.Origin -> {
                    eat() // org
                    out += Origin(Util.stringToInt(eat().value))
                }

                else -> {
                    System.err.println("Error: unexpected token: ${eat()}")
                    exitProcess(1)
                }
            }
        }

        return out
    }

    interface Node { val size: Int }
    data class Instruction(val mnemonic: String, val r1: Char?, val r2: Char?): Node { override val size = 1 }
    data class Data(val value: String, val type: Lexer.TokenType, override val size: Int): Node
    data class Label(val name: String): Node { override val size = 0 }
    data class LabelReference(val name: String): Node { override val size = 4 }
    data class Origin(val value: Int): Node { override val size = 0 }
}