import kotlin.test.Test
import kotlin.test.assertEquals

class MainTest {
    private val example = """
        7-8
        6-9,8
        1-4,6
        5-7,6,2
        9-2,4
        3-1
        8-3
    """.trimIndent().lines()

    // A 5x5 grid with scrambled IDs. The cell at index i gets ID (i * 7 % 25) + 1, a permutation
    // of 1..25 since 7 and 25 share no factors. Each line lists only the right and down neighbours,
    // so every wire is given once.
    private val n = 5
    private fun id(r: Int, c: Int) = (r * n + c) * 7 % (n * n) + 1
    private val fiveByFive = (0 until n).flatMap { r ->
        (0 until n).mapNotNull { c ->
            val links = listOfNotNull(
                if (c + 1 < n) id(r, c + 1) else null,
                if (r + 1 < n) id(r + 1, c) else null,
            )
            if (links.isEmpty()) null else "${id(r, c)}-${links.joinToString(",")}"
        }
    }

    // Laid out as 4-9-2 / 1-6-5 / 3-8-7, so 6 is in the middle.
    @Test
    fun part1Example() {
        assertEquals(6L, part1(example))
    }

    @Test
    fun part1FiveByFive() {
        assertEquals(id(2, 2).toLong(), part1(fiveByFive)) // id(2, 2) = 10
    }

    @Test
    fun part2Example() {
        val anchors = mapOf("1" to (11 to 20), "2" to (10 to 22), "3" to (12 to 20))
        assertEquals(12 to 22, locate(example, anchors, "7"))
    }

    // Place the 5x5 grid in the world in each of the 8 rotations/flips (written out independently of
    // Main.kt), give the solver only where lights 1, 2 and 3 went, and check it puts every light back.
    @Test
    fun part2AllEightOrientations() {
        val placements: List<(Int, Int) -> Pair<Int, Int>> = listOf(
            { r, c -> 100 + r to 200 + c },
            { r, c -> 100 - c to 200 + r },  // rotated 90
            { r, c -> 100 - r to 200 - c },  // rotated 180
            { r, c -> 100 + c to 200 - r },  // rotated 270
            { r, c -> 100 + r to 200 - c },  // mirrored
            { r, c -> 100 - r to 200 + c },
            { r, c -> 100 + c to 200 + r },
            { r, c -> 100 - c to 200 - r },
        )
        val cellOf = (0 until n).flatMap { r -> (0 until n).map { c -> id(r, c).toString() to (r to c) } }.toMap()
        for ((i, place) in placements.withIndex()) {
            val world = cellOf.mapValues { (_, rc) -> place(rc.first, rc.second) }
            val anchors = listOf("1", "2", "3").associateWith { world.getValue(it) }
            for ((light, expected) in world) {
                assertEquals(expected, locate(fiveByFive, anchors, light), "placement $i, light $light")
            }
        }
    }
}
