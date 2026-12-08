import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertTrue

class MainTest {
    private val example = listOf(
        "Seed: abcde",
        "Password start: 60",
        "Password length: 8",
    )

    // Positions 60-67 (counting from 1) of the string after 11 steps.
    @Test
    fun part1Example() {
        assertEquals("dceacbed", part1(example))
    }

    // Same input, start moved on by 100,000,000,000,000: far too long a string to build.
    @Test
    fun part2Example() {
        assertEquals("edebcaac", part2(example))
    }

    // Blank lines, extra spaces and any field order are fine.
    @Test
    fun parsingIsForgiving() {
        val messy = listOf("", "  Password length:   8 ", "Seed:abcde", "Password start: 60", "", "")
        assertEquals(Puzzle("abcde", 60, 8), parse(messy))
    }

    // Tracing must agree with building the string, at every position, for several seeds.
    @Test
    fun tracingMatchesSimulation() {
        for (seed in listOf("ab", "xyz", "abcde", "qwertyui", "aaaaab")) {
            val s = extend(seed, 120)
            for (p in 1..s.length) {
                assertEquals(s[p - 1], letterAt(seed, p.toLong()), "seed $seed, position $p")
            }
        }
    }

    // Far beyond anything that could be built: must finish quickly without overflowing.
    @Test
    fun hugePositions() {
        val s = extend("abcde", 50)
        val letters = s.toSet()
        for (p in listOf(1_000_000_000_000L, 4_000_000_000_000_000_000L, Long.MAX_VALUE - 10)) {
            assertTrue(letterAt("abcde", p) in letters)
        }
    }

    @Test
    fun seedTooShortIsAnError() {
        assertFailsWith<IllegalArgumentException> { letterAt("a", 10) }
    }

    // Step N copies the N letters starting at letter N to the end, reversed.
    @Test
    fun extensionSteps() {
        val expected = listOf(
            "abcde",
            "abcdea",
            "abcdeacb",
            "abcdeacbedc",
            "abcdeacbedccaed",
            "abcdeacbedccaedebcae",
            "abcdeacbedccaedebcaecdebca",
            "abcdeacbedccaedebcaecdebcaaccdebc",
            "abcdeacbedccaedebcaecdebcaaccdebcdeaccdeb",
            "abcdeacbedccaedebcaecdebcaaccdebcdeaccdebbedeaccde",
            "abcdeacbedccaedebcaecdebcaaccdebcdeaccdebbedeaccdeacbedeaccd",
            "abcdeacbedccaedebcaecdebcaaccdebcdeaccdebbedeaccdeacbedeaccdceacbedeacc",
        )
        for ((step, s) in expected.withIndex()) {
            assertEquals(s, extend("abcde", step), "after step $step")
        }
    }
}
