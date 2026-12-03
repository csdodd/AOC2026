import java.io.File

const val COLOURS = "roygbv"

// Each step goes to the *next* waypoint of the target colour, so a repeated colour is a full lap (6), never 0.
// `mod` rather than `%` because Kotlin's % can go negative.
fun part1(input: List<String>): Long {
    var cur = 0 // start on red
    var total = 0L
    for (c in input.joinToString("").filterNot { it.isWhitespace() }) {
        val target = COLOURS.indexOf(c)
        require(target >= 0) { "Unknown colour '$c'" }
        total += (target - cur - 1).mod(COLOURS.length) + 1
        cur = target
    }
    return total
}

// Greedy "always move furthest": same colour is 6, the colour one behind is 5, and so on. So the robot
// exhausts red, then steps back through v, b, g, y, o, skipping empty colours. That's a sort, not a search.
const val GREEDY_ORDER = "rvbgyo"

fun part2(input: List<String>): Long {
    val program = input.joinToString("").filterNot { it.isWhitespace() }
    // Unknown colours sort first so part1 still rejects them.
    return part1(listOf(program.toList().sortedBy { GREEDY_ORDER.indexOf(it) }.joinToString("")))
}

fun main(args: Array<String>) {
    val file = File(args.firstOrNull() ?: "input.txt")
    val input = file.readLines()
    println("Part 1: ${part1(input)}")
    println("Part 2: ${part2(input)}")
}
