import java.io.File
import java.math.BigInteger

typealias Point = Pair<Long, Long>

sealed interface Location {
    data class At(val p: Point) : Location
    data class Offset(val from: String, val dx: Long, val dy: Long) : Location
    data class Between(val a: String, val b: String) : Location
}

val AT = Regex("""([A-Z]+) is at (-?\d+),(-?\d+)""")
val OFFSET = Regex("""([A-Z]+) is ([+-]\d+),([+-]\d+) from ([A-Z]+)""")
val BETWEEN = Regex("""([A-Z]+) is between ([A-Z]+) and ([A-Z]+)""")

// Anything that doesn't match a known form is an error, not skipped.
fun parseLine(line: String): Pair<String, Location> {
    AT.matchEntire(line)?.destructured?.let { (n, x, y) -> return n to Location.At(x.toLong() to y.toLong()) }
    OFFSET.matchEntire(line)?.destructured?.let { (n, dx, dy, f) -> return n to Location.Offset(f, dx.toLong(), dy.toLong()) }
    BETWEEN.matchEntire(line)?.destructured?.let { (n, a, b) -> return n to Location.Between(a, b) }
    throw IllegalArgumentException("Unrecognised line: $line")
}

// Every line, in input order. Some names are defined more than once.
fun parseAll(input: List<String>): List<Pair<String, Location>> =
    input.map { it.trim() }.filter { it.isNotEmpty() }.map(::parseLine)

// One definition per name (the last wins). Fine for Part 1, where SHOVEL's chain has no repeats.
fun parseLocations(input: List<String>): Map<String, Location> = parseAll(input).toMap()

fun dependsOn(loc: Location): List<String> = when (loc) {
    is Location.At -> emptyList()
    is Location.Offset -> listOf(loc.from)
    is Location.Between -> listOf(loc.a, loc.b)
}

// The puzzle doesn't say what a half-way point between odd-summed coordinates is, so refuse it.
fun half(sum: Long): Long {
    require(sum % 2 == 0L) { "Half-way point isn't a whole number (sum $sum)" }
    return sum / 2
}

// Works out only what the target needs, each location once. Uses its own stack rather than
// recursion so a long dependency chain can't overflow the call stack. A name met again while it is
// still waiting on its own dependencies means a loop, which is an error.
fun resolve(defs: Map<String, Location>, target: String): Point {
    val known = mutableMapOf<String, Point>()
    val waiting = mutableSetOf<String>()
    val stack = ArrayDeque(listOf(target))
    while (stack.isNotEmpty()) {
        val name = stack.last()
        if (name in known) { stack.removeLast(); continue }
        val loc = defs[name] ?: throw IllegalArgumentException("$name is needed but never defined")
        val missing = dependsOn(loc).filter { it !in known }
        if (missing.isEmpty()) {
            known[name] = when (loc) {
                is Location.At -> loc.p
                is Location.Offset -> known.getValue(loc.from).let { (x, y) -> x + loc.dx to y + loc.dy }
                is Location.Between -> {
                    val (ax, ay) = known.getValue(loc.a)
                    val (bx, by) = known.getValue(loc.b)
                    half(ax + bx) to half(ay + by)
                }
            }
            waiting -= name
            stack.removeLast()
        } else {
            missing.firstOrNull { it in waiting }?.let { throw IllegalArgumentException("Loop through $it") }
            waiting += name
            stack.addAll(missing)
        }
    }
    return known.getValue(target)
}

fun part1(input: List<String>): String = resolve(parseLocations(input), "SHOVEL").let { (x, y) -> "$x,$y" }

// Exact fractions, so elimination never loses precision and a half-unit answer shows up as one.
class Rational private constructor(val num: BigInteger, val den: BigInteger) {
    companion object {
        val ZERO = of(0)
        fun of(n: Long, d: Long = 1) = of(BigInteger.valueOf(n), BigInteger.valueOf(d))
        fun of(n: BigInteger, d: BigInteger): Rational {
            require(d.signum() != 0) { "Division by zero" }
            val g = n.gcd(d).let { if (d.signum() < 0) it.negate() else it }
            return Rational(n / g, d / g)
        }
    }
    operator fun plus(o: Rational) = of(num * o.den + o.num * den, den * o.den)
    operator fun minus(o: Rational) = of(num * o.den - o.num * den, den * o.den)
    operator fun times(o: Rational) = of(num * o.num, den * o.den)
    operator fun div(o: Rational) = of(num * o.den, den * o.num)
    fun isZero() = num.signum() == 0
    fun toWholeNumber(): BigInteger {
        require(den == BigInteger.ONE) { "Not a whole number: $this" }
        return num
    }
    override fun equals(other: Any?) = other is Rational && num == other.num && den == other.den
    override fun hashCode() = 31 * num.hashCode() + den.hashCode()
    override fun toString() = if (den == BigInteger.ONE) "$num" else "$num/$den"
}

// One linear equation: sum(coeff * position) = (rx, ry). x and y share coefficients, so both
// right-hand sides ride along together.
data class Equation(val coeffs: Map<String, Rational>, val rx: Rational, val ry: Rational)

// at:      N         = (x, y)
// offset:  N - F     = (dx, dy)
// between: 2N - A - B = (0, 0)
fun toEquation(name: String, loc: Location): Equation {
    val one = Rational.of(1)
    return when (loc) {
        is Location.At -> Equation(mapOf(name to one), Rational.of(loc.p.first), Rational.of(loc.p.second))
        is Location.Offset -> Equation(mapOf(name to one, loc.from to Rational.of(-1)), Rational.of(loc.dx), Rational.of(loc.dy))
        is Location.Between -> {
            val c = mutableMapOf(name to Rational.of(2))
            for (end in listOf(loc.a, loc.b)) c[end] = (c[end] ?: Rational.ZERO) - one
            Equation(c.filterValues { !it.isZero() }, Rational.ZERO, Rational.ZERO)
        }
    }
}

// Solves every line together, exactly (sparse Gauss-Jordan). Each pivot row stays reduced against
// every other pivot, so a location is fully determined when its row has no other unknowns left.
// Contradictory lines are an error. Returns only the fully determined locations.
fun solvePositions(input: List<String>): Map<String, Pair<Rational, Rational>> {
    val pivots = mutableMapOf<String, Equation>()
    for ((name, loc) in parseAll(input)) {
        val eq = toEquation(name, loc)
        // Substitute every pivot already found; pivot rows only mention free unknowns, so one pass is enough.
        val row = eq.coeffs.toMutableMap()
        var rx = eq.rx
        var ry = eq.ry
        for (v in eq.coeffs.keys.filter { it in pivots }) {
            val k = row.remove(v) ?: continue
            val p = pivots.getValue(v)
            for ((u, cu) in p.coeffs) if (u != v) addTo(row, u, Rational.ZERO - k * cu)
            rx -= k * p.rx
            ry -= k * p.ry
        }
        if (row.isEmpty()) {
            require(rx.isZero() && ry.isZero()) { "Contradiction at: $name $loc" }
            continue
        }
        // Pivot on the name in the fewest existing rows, to keep rows short.
        val p = row.keys.minWith(compareBy<String> { v -> pivots.values.count { v in it.coeffs } }.thenBy { it })
        val k = row.getValue(p)
        val norm = Equation(row.mapValues { it.value / k }, rx / k, ry / k)
        for ((v, other) in pivots.entries.toList()) {
            val k2 = other.coeffs[p] ?: continue
            val c = other.coeffs.toMutableMap()
            for ((u, cu) in norm.coeffs) addTo(c, u, Rational.ZERO - k2 * cu)
            pivots[v] = Equation(c, other.rx - k2 * norm.rx, other.ry - k2 * norm.ry)
        }
        pivots[p] = norm
    }
    return pivots.filterValues { it.coeffs.size == 1 }.mapValues { (_, e) -> e.rx to e.ry }
}

private fun addTo(row: MutableMap<String, Rational>, key: String, delta: Rational) {
    val next = (row[key] ?: Rational.ZERO) + delta
    if (next.isZero()) row.remove(key) else row[key] = next
}

fun locateExactly(input: List<String>, name: String): String {
    val (x, y) = solvePositions(input)[name]
        ?: throw IllegalArgumentException("$name isn't pinned down by the instructions")
    return "${x.toWholeNumber()},${y.toWholeNumber()}"
}

fun part2(input: List<String>): String = locateExactly(input, "X")

fun main(args: Array<String>) {
    val file = File(args.firstOrNull() ?: "input.txt")
    val input = file.readLines()
    println("Part 1: ${part1(input)}")
    println("Part 2: ${part2(input)}")
}
