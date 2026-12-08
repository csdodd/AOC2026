import java.io.File

// Step n needs the string to already reach letter 2n - 1. The string grows quadratically, so if
// steps 1..5 are fine every later one is too; a seed of 2+ letters passes.
fun requireLongEnough(seedLength: Long) {
    for (n in 1L..5L) {
        require(seedLength + triangle(n - 1) >= 2 * n - 1) { "Seed too short: step $n would read past the end" }
    }
}

// n(n+1)/2 without overflowing the intermediate product.
fun triangle(n: Long): Long = if (n % 2 == 0L) Math.multiplyExact(n / 2, n + 1) else Math.multiplyExact(n, (n + 1) / 2)

// The string after `steps` steps, built literally as the puzzle describes. Used to check tracing.
fun extend(seed: String, steps: Int): String {
    requireLongEnough(seed.length.toLong())
    val s = StringBuilder(seed)
    for (n in 1..steps) s.append(s.substring(n - 1, 2 * n - 1).reversed())
    return s.toString()
}

// The letter at position p (from 1), without building the string. Step n adds letters at
// seedLen + T(n-1) + 1 .. seedLen + T(n), where T is the triangle number, and the j-th of them
// (from 0) copies the letter at position 2n - 1 - j. Each jump takes p to roughly 2 * sqrt(2p),
// so even a huge p reaches the seed in a few jumps.
fun letterAt(seed: String, position: Long): Char {
    requireLongEnough(seed.length.toLong())
    require(position >= 1) { "Positions count from 1" }
    var p = position
    while (p > seed.length) {
        val n = stepAdding(seed.length.toLong(), p)
        val j = p - (seed.length + triangle(n - 1) + 1)
        p = 2 * n - 1 - j
    }
    return seed[(p - 1).toInt()]
}

// The step whose added block contains position p: the smallest n with seedLen + T(n) >= p.
fun stepAdding(seedLength: Long, p: Long): Long {
    val target = p - seedLength
    var n = maxOf(1L, Math.sqrt(2.0 * target).toLong() - 2) // close guess; fix up exactly below
    while (triangleCapped(n) < target) n++
    while (n > 1 && triangleCapped(n - 1) >= target) n--
    return n
}

// Near Long.MAX_VALUE the block containing p can end past what a Long holds. Anything that big is
// >= any target, so cap it there instead of overflowing.
fun triangleCapped(n: Long): Long = try { triangle(n) } catch (e: ArithmeticException) { Long.MAX_VALUE }

data class Puzzle(val seed: String, val start: Long, val length: Long)

fun parse(input: List<String>): Puzzle {
    val fields = input.map { it.trim() }.filter { it.isNotEmpty() }.associate {
        val (k, v) = it.split(":", limit = 2)
        k.trim() to v.trim()
    }
    fun field(name: String) = fields[name] ?: throw IllegalArgumentException("Missing \"$name\"")
    return Puzzle(field("Seed"), field("Password start").toLong(), field("Password length").toLong())
}

fun password(p: Puzzle): String = (0 until p.length).map { letterAt(p.seed, p.start + it) }.joinToString("")

fun part1(input: List<String>): String = password(parse(input))

// The new security protocol: the start moves on by 10^14. The string up to there would be about
// 100 TB, so this only works because letterAt traces positions back instead of building it.
const val START_SHIFT = 100_000_000_000_000L

fun part2(input: List<String>): String =
    parse(input).let { password(it.copy(start = Math.addExact(it.start, START_SHIFT))) }

fun main(args: Array<String>) {
    val file = File(args.firstOrNull() ?: "input.txt")
    val input = file.readLines()
    println("Part 1: ${part1(input)}")
    println("Part 2: ${part2(input)}")
}
