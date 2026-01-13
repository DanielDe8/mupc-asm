import Util.regToInt
import Util.strToInt

object BinGenerator {
    fun generate(irArray: Array<IR.Node>): ByteArray {
        val ir = irArray.toCollection(ArrayList())
        val eat: () -> IR.Node = { ir.removeAt(0) }
        var out = byteArrayOf()

        val labels = mutableMapOf<String, Int>()

        // 1st cycle: read labels
        var pc = 0
        var origin = 0
        ir.forEach {
            when (it) {
                is IR.Label -> labels += Pair(it.name, origin + pc)
                is IR.Origin -> origin = it.value
                else -> pc += it.size
            }
        }

        // 2nd cycle: generate bin
        while (ir.isNotEmpty()) {
            when (ir[0]) {
                is IR.Instruction -> {
                    val inst = eat() as IR.Instruction
                    val instType = Instructions.array.find { it.mnemonic.lowercase() == inst.mnemonic }!!

                    var r1: Int
                    var r2: Int

                    if (instType.isSub) {
                        r1 = instType.subOpcode
                        r2 = regToInt(inst.r1 ?: 'a')

                        if (inst.r2 != null) println("WARN: unused r2: ${inst.r2} (in ${inst.mnemonic})")
                    } else {
                        r1 = regToInt(inst.r1 ?: 'a')
                        r2 = regToInt(inst.r2 ?: 'a')
                    }

                    val bin = (instType.opcode * 16) + (r1 * 4) + r2

                    out += bin.toByte()
                }
                is IR.Data -> {
                    val data = eat() as IR.Data

                    when (data.type) {
                        Lexer.TokenType.NumericLiteral -> {
                            out += strToInt(data.value).toByte()
                        }
                        Lexer.TokenType.CharLiteral -> {
                            out += data.value[0].code.toByte()
                        }
                        Lexer.TokenType.StringLiteral -> {
                            data.value.forEach {
                                out += it.code.toByte()
                            }
                        }

                        else -> {}
                    }
                }
                is IR.LabelReference -> {
                    val label = (eat() as IR.LabelReference)
                    val address = labels[label.name] ?: error("Error: label not found: ${label.name}")

                    out += 0b11110010.toByte()
                    out += ((address and 0xFF00) / 0xFF).toByte()
                    out += 0b11110011.toByte()
                    out += (address and 0x00FF).toByte()
                }
                else -> eat()
            }
        }

        return out
    }
}