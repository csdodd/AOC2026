import kotlin.test.Test
import kotlin.test.assertEquals

class MainTest {
    private val example = listOf("[9] [*9] [/2] [1->9] [oct] [bksp]")

    // Sum of every distinct number reachable in at most three presses, starting from 0.
    @Test
    fun part1Example() {
        assertEquals(4268L, part1(example))
    }

    // Any number of presses, with a four-digit display.
    @Test
    fun part2Example() {
        assertEquals(35332647L, part2(example))
    }

    @Test
    fun cappedPressDoesNothingPastFourDigits() {
        assertEquals(8192L, pressCapped("*2", 4096))
        assertEquals(8192L, pressCapped("*2", 8192))
        assertEquals(9999L, pressCapped("oct", 9999)) // 23417 would be five digits
    }

    // Each button's behaviour, from the examples in the puzzle text.
    @Test
    fun appendReplacesZeroThenAppends() {
        assertEquals(3L, press("3", 0))
        assertEquals(33L, press("3", 3))
    }

    @Test
    fun multiply() {
        assertEquals(0L, press("*11", 0))
        assertEquals(1353L, press("*11", 123))
    }

    @Test
    fun divideRoundsDown() {
        assertEquals(16L, press("/7", 118))
        assertEquals(2L, press("/7", 16))
    }

    @Test
    fun replaceDigit() {
        assertEquals(808L, press("1->8", 101))
        assertEquals(8L, press("0->8", 0))
    }

    @Test
    fun octal() {
        assertEquals(173L, press("oct", 123))
        assertEquals(255L, press("oct", 173))
    }

    @Test
    fun backspaceStopsAtZero() {
        assertEquals(2L, press("bksp", 26))
        assertEquals(0L, press("bksp", 2))
        assertEquals(0L, press("bksp", 0))
    }
}
