import java.io.File
import java.nio.charset.Charset
import java.nio.charset.CodingErrorAction
import java.nio.ByteBuffer

fun main() {
    val inputFile = File("input.txt")
    val outputFile = File("output.txt")

    if (!inputFile.exists()) {
        println("Файл input.txt не найден в проекте sss")
        return
    }

    val bytes = inputFile.readBytes()
    val charset = detectCharset(bytes)

    println("Кодировка файла: ${charset.name()}")
    println("===== ТЕКСТ =====")

    val text = String(bytes, charset)
    println(text)

    outputFile.writeText(text, Charset.forName("windows-1251"))
    println("=================")
    println("Сохранено в output.txt (Windows-1251)")
}

fun detectCharset(bytes: ByteArray): Charset {
    if (bytes.startsWith(0xEF.toByte(), 0xBB.toByte(), 0xBF.toByte()))
        return Charsets.UTF_8
    if (bytes.startsWith(0xFF.toByte(), 0xFE.toByte()))
        return Charsets.UTF_16LE
    if (bytes.startsWith(0xFE.toByte(), 0xFF.toByte()))
        return Charsets.UTF_16BE

    return try {
        val decoder = Charsets.UTF_8.newDecoder()
        decoder.onMalformedInput(CodingErrorAction.REPORT)
        decoder.decode(ByteBuffer.wrap(bytes))
        Charsets.UTF_8
    } catch (e: Exception) {
        Charset.defaultCharset()
    }
}

fun ByteArray.startsWith(vararg bytes: Byte): Boolean =
    size >= bytes.size && bytes.indices.all { this[it] == bytes[it] }