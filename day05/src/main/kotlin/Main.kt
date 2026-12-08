import java.io.File

// Applies one button, written as in the input without brackets (e.g. "9", "*9", "1->9", "oct", "bksp").
// Digit-based buttons work on the decimal string, so "09" -> 9 and "00" -> 0 fall out of toLong().
// Overflow fails loudly (multiplyExact / toLong throw) rather than wrapping to a wrong answer.
fun press(button: String, display: Long): Long = when {
    button == "bksp" -> display.toString().dropLast(1).ifEmpty { "0" }.toLong()
    button == "oct" -> display.toString(8).toLong()
    button.startsWith("*") -> Math.multiplyExact(display, button.drop(1).toLong())
    button.startsWith("/") -> {
        val divisor = button.drop(1).toLong()
        require(divisor != 0L) { "Puzzle doesn't define [/0]" }
        display / divisor // display is never negative, so this rounds down
    }
    "->" in button -> {
        val (from, to) = button.split("->")
        display.toString().replace(from, to).toLong()
    }
    button.all { it.isDigit() } -> ((if (display == 0L) "" else display.toString()) + button).toLong()
    else -> throw IllegalArgumentException("Unknown button [$button]")
}

fun parseButtons(input: List<String>): List<String> =
    input.flatMap { line -> Regex("""\[([^\]]+)]""").findAll(line).map { it.groupValues[1] }.toList() }

// What a press does depends only on the current display, not the route there, so expand one press
// at a time from the set of displays so far; duplicates collapse at every level.
fun reachable(buttons: List<String>, maxPresses: Int): Set<Long> {
    val seen = mutableSetOf(0L)
    var level = setOf(0L)
    repeat(maxPresses) {
        level = level.flatMap { x -> buttons.map { press(it, x) } }.toSet()
        seen += level
    }
    return seen
}

fun part1(input: List<String>): Long = reachable(parseButtons(input), 3).sum()

const val MAX_DISPLAY = 9999L

// A press that would go past four digits does nothing. Overflow can only happen past four digits,
// so it means the same thing; other errors ([/0], unknown button) still propagate.
fun pressCapped(button: String, display: Long): Long {
    val next = try {
        press(button, display)
    } catch (e: ArithmeticException) {
        return display
    } catch (e: NumberFormatException) {
        return display
    }
    return if (next > MAX_DISPLAY) display else next
}

// The display has at most 10,000 states, so search until a round finds nothing new. When it stops,
// every button has been pressed from every seen value and landed on a seen value, so no sequence of
// any length can leave the set: the result is complete, with no press limit. Each value is expanded
// once, so at most 10,000 x buttons presses.
fun reachableAll(buttons: List<String>): Set<Long> {
    val seen = mutableSetOf(0L)
    var frontier = setOf(0L)
    while (frontier.isNotEmpty()) {
        frontier = frontier.flatMap { x -> buttons.map { pressCapped(it, x) } }.filterTo(mutableSetOf()) { it !in seen }
        seen += frontier
    }
    return seen
}

fun part2(input: List<String>): Long = reachableAll(parseButtons(input)).sum()

fun main(args: Array<String>) {
    val file = File(args.firstOrNull() ?: "input.txt")
    val input = file.readLines()
    println("Part 1: ${part1(input)}")
    println("Part 2: ${part2(input)}")
}
