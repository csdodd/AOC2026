import kotlin.test.Test
import kotlin.test.assertEquals

class MainTest {
    @Test
    fun part1MultipliesThreeMostFrequent() {
        // 5 x4, 3 x3, 7 x2, 9 x1 -> 5 * 3 * 7
        val input = listOf("5", "3", "7", "5", "9", "3", "5", "7", "3", "5")
        assertEquals(105L, part1(input))
    }

    @Test
    fun part2MultipliesThreeLeastFrequent() {
        // 5 x4, 3 x3, 7 x2, 9 x1 -> 9 * 7 * 3
        val input = listOf("5", "3", "7", "5", "9", "3", "5", "7", "3", "5")
        assertEquals(189L, part2(input))
    }

    @Test
    fun part1IgnoresBlankLines() {
        assertEquals(6L, part1(listOf("1", "2", "", "3", "2", "1", "1")))
    }
}
