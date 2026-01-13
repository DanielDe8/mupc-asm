object Instructions {
    val array = arrayOf<Instruction>(
            Instruction(0x0, "MOV", false, 0),
            Instruction(0x1, "ADD", false, 0),
            Instruction(0x2, "SUB", false, 0),
            Instruction(0x3, "AND", false, 0),
            Instruction(0x4, "OR", false, 0),
            Instruction(0x5, "XOR", false, 0),
            Instruction(0x6, "SHR", false, 0),
            Instruction(0x7, "IDC", false, 0),
            Instruction(0x8, "SJM", false, 0),
            Instruction(0x9, "JE", false, 0),
            Instruction(0xA, "JG", false, 0),
            Instruction(0xB, "JL", false, 0),
            Instruction(0xC, "MST", false, 0),
            Instruction(0xD, "IO", false, 0),
            Instruction(0xE, "MSC", false, 0),
            Instruction(0xF, "IMM", false, 0),

            Instruction(0x7, "INC", true, 0b00),
            Instruction(0x7, "DEC", true, 0b01),
            Instruction(0x7, "ADC", true, 0b10),
            Instruction(0x7, "SBC", true, 0b11),

            Instruction(0x8, "JMP", true, 0b00),
            Instruction(0x8, "JZ", true, 0b01),
            Instruction(0x8, "JNZ", true, 0b10),
            Instruction(0x8, "JC", true, 0b11),

            Instruction(0xC, "RDM", true, 0b00),
            Instruction(0xC, "WRM", true, 0b01),
            Instruction(0xC, "POP", true, 0b10),
            Instruction(0xC, "PUSH", true, 0b11),

            Instruction(0xD, "IN", true, 0b00),
            Instruction(0xD, "OUT", true, 0b01),

            Instruction(0xE, "LDO", true, 0b00),
            Instruction(0xE, "RND", true, 0b01),
            Instruction(0xE, "SDW", true, 0b10),
            Instruction(0xE, "RBT", true, 0b11),

            Instruction(0xF, "LDI", true, 0b00),
            Instruction(0xF, "ADI", true, 0b01),
    )

    data class Instruction(val opcode: Int, val mnemonic: String, val isSub: Boolean, val subOpcode: Int)
}