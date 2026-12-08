import java.io.File

// True if a k-long instruction list, repeated and cut off, can print this barcode:
// every readable colour in slot i mod k must agree. '?' matches anything.
fun repeatsWith(barcode: String, k: Int): Boolean {
    val slots = CharArray(k) { '?' }
    for ((i, c) in barcode.withIndex()) {
        if (c == '?') continue
        val s = i % k
        if (slots[s] == '?') slots[s] = c else if (slots[s] != c) return false
    }
    return true
}

// Smallest working k. Must try every k in order: the answer needn't divide the length
// (8 -> 5 in the example), and a working k doesn't mean k+1 works, so no binary search.
// k = length always works, so this terminates. O(n^2) per barcode.
fun shortestInstructions(barcode: String): Int =
    (1..barcode.length).first { repeatsWith(barcode, it) }

fun part1(input: List<String>): Long =
    input.map { it.trim() }.filter { it.isNotEmpty() }.sumOf { shortestInstructions(it).toLong() }

// The whole document is one barcode; the newlines were noise.
fun joinBarcode(input: List<String>): String = input.joinToString("") { it.trim() }

// Same search as part 1 on one ~21k-char barcode. Each failing k usually hits a clash just past
// position k, so the real cost is about answer^2 / 2 rather than n^2.
fun part2(input: List<String>): Long = shortestInstructions(joinBarcode(input)).toLong()

fun main(args: Array<String>) {
    val file = File(args.firstOrNull() ?: "input.txt")
    val input = file.readLines()
    println("Part 1: ${part1(input)}")
    println("Part 2: ${part2(input)}")
}
