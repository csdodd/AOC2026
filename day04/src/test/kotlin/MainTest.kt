import kotlin.test.Test
import kotlin.test.assertEquals

class MainTest {
    private val example = """
        rgbrgbrgbr
        ?rv
        o??v???y
        ??bg?v??
        ??b?????
        ???
    """.trimIndent().lines()

    @Test
    fun part1Example() {
        assertEquals(16L, part1(example))
    }

    // Kept verbatim from the puzzle, including the uneven lines and trailing blank line.
    private val part2Example = """
        rro??
        ?g
        ?g???
        ??r?????
        ??g?
        ??
        yy?v?o
        ???v
        b?g??
        ?y??v?or
        ????r?o
        ??
        ?????
        ?r??v?r

    """.trimIndent().lines()

    @Test
    fun part2JoinsLinesIntoOneBarcode() {
        assertEquals(
            "rro???g?g?????r???????g???yy?v?o???vb?g???y??v?or????r?o????????r??v?r",
            joinBarcode(part2Example),
        )
    }

    @Test
    fun part2Example() {
        assertEquals(16L, part2(part2Example))
    }

    // Each barcode's minimum instruction count, as worked through in the puzzle.
    @Test
    fun part1EachExampleBarcode() {
        assertEquals(3L, part1(listOf("rgbrgbrgbr")))
        assertEquals(2L, part1(listOf("?rv")))
        assertEquals(5L, part1(listOf("o??v???y")))
        assertEquals(4L, part1(listOf("??bg?v??")))
        assertEquals(1L, part1(listOf("??b?????")))
        assertEquals(1L, part1(listOf("???")))
    }
}
