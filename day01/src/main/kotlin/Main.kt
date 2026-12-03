import java.io.File

fun counts(input: List<String>): Map<Int, Int> =
    input.filter { it.isNotBlank() }
        .map { it.trim().toInt() }
        .groupingBy { it }.eachCount()

// Ties are ignored per the puzzle; Long guards against overflow.
fun productOf(entries: List<Map.Entry<Int, Int>>): Long =
    entries.take(3).fold(1L) { acc, e -> acc * e.key }

// Product of the 3 most frequent values.
fun part1(input: List<String>): Long =
    productOf(counts(input).entries.sortedByDescending { it.value })

// Product of the 3 least frequent values.
fun part2(input: List<String>): Long =
    productOf(counts(input).entries.sortedBy { it.value })

fun main(args: Array<String>) {
    val file = File(args.firstOrNull() ?: "input.txt")
    val input = file.readLines()
    println("Part 1: ${part1(input)}")
    println("Part 2: ${part2(input)}")
}
