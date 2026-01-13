import java.io.File

fun main(args: Array<String>) {
    val bin = BinGenerator.generate(IR.generateIR(Lexer.tokenize("""
        :text
        push c
        push d

        .loop
            pop d
            pop c

            rdm a

            inc d
            adc c

            push c
            push d

            :end
            jz a

            out a
            db 0

            :loop
            jmp

        .end
            sdw

        .text
            db "Hello, world!"
            db '\n'
            db 0
    """)).toTypedArray())

    val out = File("out.mupc")

    out.writeBytes(bin)
}
