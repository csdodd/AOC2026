import kotlin.test.Test
import kotlin.test.assertEquals

class MainTest {
    private fun grid(s: String) = s.trimIndent().lines()

    @Test
    fun oneSquareExamples() {
        assertEquals(1L, part1(grid("""
            #...#
            .....
            .....
            .....
            #...#
        """)))
        assertEquals(1L, part1(grid("""
            .#..#
            .....
            .....
            .#..#
            .....
        """)))
        assertEquals(1L, part1(grid("""
            .....
            .....
            .##..
            .##..
            .....
        """)))
        assertEquals(1L, part1(grid("""
            #.###
            .##.#
            ##.##
            .#.#.
            .##.#
        """)))
    }

    @Test
    fun twoSquareExamples() {
        assertEquals(2L, part1(grid("""
            #..#
            .##.
            .##.
            #..#
        """)))
        assertEquals(2L, part1(grid("""
            #...#
            .....
            ..#.#
            .....
            #.#.#
        """)))
        assertEquals(2L, part1(grid("""
            #...#..
            .......
            ..#...#
            .......
            #...#..
            .......
            ..#...#
        """)))
        assertEquals(2L, part1(grid("""
            .##..
            .##.#
            .....
            #.##.
            ..##.
        """)))
    }

    // Catches "nearest tree only": the large square's corner has a nearer tree to its right.
    @Test
    fun fourSmallOneLarge() {
        assertEquals(5L, part1(grid("""
            #.#.#
            .....
            #.#.#
            .....
            #.#.#
        """)))
    }

    @Test
    fun part2OneSquareExamples() {
        assertEquals(1L, part2(grid("""
            #...#
            .....
            .....
            .....
            #...#
        """)))
        assertEquals(1L, part2(grid("""
            .#...
            ....#
            .....
            #....
            ...#.
        """)))
        assertEquals(1L, part2(grid("""
            ..#..
            .....
            #...#
            .....
            ..#..
        """)))
        assertEquals(1L, part2(grid("""
            ....#..
            .......
            #......
            .......
            ......#
            .......
            ..#....
        """)))
    }

    @Test
    fun part2SixSquareExamples() {
        assertEquals(6L, part2(grid("""
            #..#..#
            .......
            .......
            #..#..#
            .......
            .......
            #..#..#
        """)))
        assertEquals(6L, part2(grid("""
            ..#....
            ....#..
            .#....#
            ...#...
            #....#.
            ..#....
            ....#..
        """)))
    }

    // 1 grid-aligned square in Part 1, plus 4 rotated ones.
    @Test
    fun part2MixedExample() {
        assertEquals(5L, part2(grid("""
            #.###
            .##.#
            ##.##
            .#.#.
            .##.#
        """)))
    }

    // Sum over k=1..6 of k * (7-k)^2: a k x k bounding box holds k squares at different tilts.
    @Test
    fun part2AllTrees() {
        assertEquals(196L, part2(List(7) { "#######" }))
    }

    // Overlapping squares of every size: 16 + 9 + 4 + 1.
    @Test
    fun allTrees() {
        assertEquals(30L, part1(grid("""
            #####
            #####
            #####
            #####
            #####
        """)))
    }
}
