import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

class MainTest {
    @Test
    fun part1Examples() {
        assertEquals(16L, part1(listOf("obbvb")))
        assertEquals(11L, part1(listOf("roygbv")))
        assertEquals(30L, part1(listOf("vbgyor")))
        assertEquals(35L, part1(listOf("vvvvvv")))
    }

    @Test
    fun part2Examples() {
        assertEquals(32L, part2(listOf("rybryb")))
        assertEquals(33L, part2(listOf("vrvbvg")))
        assertEquals(55L, part2(listOf("groovyyoyo")))
        assertEquals(103L, part2(listOf("roygbvroygbvroygbv")))
    }

    @Test
    fun part2SkipsMissingColours() {
        // r, then v -> g (b is missing, so distance 4), then y
        assertEquals(6L + 5 + 4 + 5, part2(listOf("ygvr")))
    }

    @Test
    fun part1IgnoresWhitespaceAndLineBreaks() {
        assertEquals(16L, part1(listOf("ob b", "vb ", "")))
    }

    @Test
    fun part1RejectsUnknownColour() {
        assertFailsWith<IllegalArgumentException> { part1(listOf("rox")) }
    }
}
