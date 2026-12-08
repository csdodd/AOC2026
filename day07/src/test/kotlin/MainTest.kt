import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

class MainTest {
    // Rebuilt from the puzzle's three line forms and its listed values; the page text wasn't copied
    // word for word, so check this against the real example if the wording differs.
    // Lines are out of dependency order, and G refers to H, which is never defined but isn't needed.
    private val example = """
        A is at 10606,13707
        B is +17,-161 from A
        C is -91,+60 from D
        E is at 10379,13888
        G is +0,-0 from H
        SHOVEL is between F and C
        F is at 9960,13817
        D is between E and B
    """.trimIndent().lines()

    // B = 10623,13546; D = 10501,13717; C = 10410,13777; SHOVEL = halfway between F and C.
    @Test
    fun part1Example() {
        assertEquals("10185,13797", part1(example))
    }

    @Test
    fun negativeCoordinatesAndOffsets() {
        assertEquals("-7,4", part1(listOf("A is at -5,10", "SHOVEL is -2,-6 from A")))
    }

    // A deep chain, listed backwards, must not overflow the stack.
    @Test
    fun longChain() {
        val lines = (1..100_000).map { "L${letters(it)} is +1,+0 from L${letters(it - 1)}" }.reversed() +
            "L${letters(0)} is at 0,0" + "SHOVEL is +0,+1 from L${letters(100_000)}"
        assertEquals("100000,1", part1(lines))
    }

    @Test
    fun loopIsAnError() {
        assertFailsWith<IllegalArgumentException> {
            part1(listOf("A is +1,+1 from B", "B is +1,+1 from A", "SHOVEL is between A and B"))
        }
    }

    @Test
    fun fractionalHalfwayIsAnError() {
        assertFailsWith<IllegalArgumentException> {
            part1(listOf("A is at 0,0", "B is at 1,2", "SHOVEL is between A and B"))
        }
    }

    // Part 2: X can only be found by treating every line as an equation and solving them together.

    @Test
    fun part2AgreesWithPart1OnTheExample() {
        assertEquals("10185,13797", locateExactly(example, "SHOVEL"))
    }

    // A known midpoint and one known end give the other end.
    @Test
    fun part2SolvesBackwards() {
        val lines = listOf("A is at 0,0", "M is at 5,7", "M is between A and B", "X is +1,+1 from B")
        assertEquals("11,15", part2(lines))
    }

    // The input's actual trick: X and N are halfway between the same two unknown points, so X = N.
    @Test
    fun part2SharedMidpoint() {
        val lines = listOf("W is at 10,20", "N is +4,+6 from W", "N is between P and Q", "X is between Q and P")
        assertEquals("14,26", part2(lines))
    }

    // 2A = C + B and 2B = A + D: no single line has one unknown, so only solving together works.
    // A = 2, B = 4 on the x axis.
    @Test
    fun part2SimultaneousEquations() {
        val lines = listOf(
            "C is at 0,0", "D is at 6,0",
            "A is between C and B", "B is between A and D",
            "X is +0,+1 from A",
        )
        assertEquals("2,1", part2(lines))
    }

    @Test
    fun part2UndeterminedIsAnError() {
        assertFailsWith<IllegalArgumentException> { part2(listOf("A is at 0,0", "X is between P and Q")) }
    }

    @Test
    fun part2ContradictionIsAnError() {
        assertFailsWith<IllegalArgumentException> { part2(listOf("A is at 0,0", "A is at 1,1", "X is at 2,2")) }
    }

    @Test
    fun part2FractionalIsAnError() {
        assertFailsWith<IllegalArgumentException> { part2(listOf("A is at 0,0", "B is at 1,2", "X is between A and B")) }
    }

    // Names are capital letters only, so number the chain with letters: 0 -> A, 1 -> B, 26 -> BA...
    private fun letters(i: Int): String = i.toString(26).map { if (it.isDigit()) 'A' + (it - '0') else 'A' + (it - 'a' + 10) }.joinToString("")
}
