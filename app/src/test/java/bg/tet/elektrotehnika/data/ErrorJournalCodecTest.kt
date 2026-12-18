package bg.tet.elektrotehnika.data

import org.junit.Assert.assertEquals
import org.junit.Test

class ErrorJournalCodecTest {

    @Test
    fun roundTripPreservesDelimitersNewlinesAndBackslashes() {
        val entries = listOf(
            ErrorJournalEntry(
                id = "id-1",
                taskRef = "Задача 2.17 | Ом",
                mistake = "Сложих\n---\nв текста и ||| разделител \\ тест",
                correction = "Ред 1\nРед 2 | R = U/I"
            ),
            ErrorJournalEntry(
                id = "id-2",
                taskRef = "Изпит В.4",
                mistake = "Обърках X_L и X_C",
                correction = "X_L = 2πfL, X_C = 1/(2πfC)"
            )
        )
        val encoded = ErrorJournalCodec.encode(entries)
        val decoded = ErrorJournalCodec.decode(encoded)
        assertEquals(entries, decoded)
    }

    @Test
    fun legacyV1FormatStillDecodesCleanly() {
        val legacy = "1001|||Задача 1.1|||Грешка 1|||Поправка 1\n---\n1002|||Задача 1.2|||Грешка 2|||Поправка 2"
        val decoded = ErrorJournalCodec.decode(legacy)
        assertEquals(2, decoded.size)
        assertEquals("Задача 1.1", decoded[0].taskRef)
        assertEquals("Поправка 2", decoded[1].correction)
    }
}
